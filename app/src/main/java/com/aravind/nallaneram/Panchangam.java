package com.aravind.nallaneram;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Daily panchangam: thithi, nakshatram, yogam, karanam computed at
 * Chennai sunrise; nalla neram / rahu kalam / yamagandam / kuligai /
 * soolam from the standard weekday tables printed in Tamil calendars;
 * gowri nalla neram computed as eighths of the Chennai day.
 * Everything is approximate reference, like a printed calendar.
 */
public final class Panchangam {
    private Panchangam() {}

    // Weekday index: 0 = Sunday .. 6 = Saturday (Calendar.DAY_OF_WEEK - 1)

    public static final String[] WEEKDAYS = {
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    };
    public static final String[] WEEKDAYS_TAMIL = {
        "ஞாயிறு", "திங்கள்", "செவ்வாய்", "புதன்", "வியாழன்", "வெள்ளி", "சனி"
    };

    /** Fixed wall-calendar nalla neram {morningStart, morningEnd, eveningStart, eveningEnd} minutes. */
    static final int[][] NALLA_NERAM = {
        {7*60+45, 8*60+45, 15*60+15, 16*60+15},   // Sun
        {6*60+15, 7*60+15, 16*60+45, 17*60+45},   // Mon
        {7*60+45, 8*60+45, 16*60+45, 17*60+45},   // Tue
        {9*60+15, 10*60+15, 16*60+45, 17*60+45},  // Wed
        {10*60+45, 11*60+45, 12*60+15, 13*60+15}, // Thu
        {9*60+15, 10*60+15, 16*60+45, 17*60+45},  // Fri
        {7*60+45, 8*60+45, 16*60+45, 17*60+45},   // Sat
    };

    /** Fixed {start,end} minutes. */
    static final int[][] RAHU_KALAM = {
        {16*60+30, 18*60}, {7*60+30, 9*60}, {15*60, 16*60+30}, {12*60, 13*60+30},
        {13*60+30, 15*60}, {10*60+30, 12*60}, {9*60, 10*60+30}
    };
    static final int[][] YAMAGANDAM = {
        {12*60, 13*60+30}, {10*60+30, 12*60}, {9*60, 10*60+30}, {7*60+30, 9*60},
        {6*60, 7*60+30}, {15*60, 16*60+30}, {13*60+30, 15*60}
    };
    static final int[][] KULIGAI = {
        {15*60, 16*60+30}, {13*60+30, 15*60}, {12*60, 13*60+30}, {10*60+30, 12*60},
        {9*60, 10*60+30}, {7*60+30, 9*60}, {6*60, 7*60+30}
    };

    /** Soolam (direction to avoid for travel), by weekday. */
    public static final String[] SOOLAM = {
        "West", "East", "North", "North", "South", "West", "East"
    };

    public static String opposite(String dir) {
        switch (dir) {
            case "East": return "West";
            case "West": return "East";
            case "North": return "South";
            default: return "North";
        }
    }

    // Gowri sequences (daytime), good = Amirtham/Uthi/Laabam/Dhanam/Sugam.
    static final String[][] GOWRI_DAY = {
        {"Uthi","Amirtham","Rogam","Laabam","Dhanam","Sugam","Soram","Visham"},
        {"Amirtham","Visham","Rogam","Laabam","Dhanam","Sugam","Soram","Uthi"},
        {"Rogam","Laabam","Dhanam","Sugam","Soram","Uthi","Visham","Amirtham"},
        {"Laabam","Dhanam","Sugam","Soram","Visham","Uthi","Amirtham","Rogam"},
        {"Dhanam","Sugam","Soram","Uthi","Amirtham","Visham","Rogam","Laabam"},
        {"Sugam","Soram","Uthi","Visham","Amirtham","Rogam","Laabam","Dhanam"},
        {"Soram","Uthi","Visham","Amirtham","Rogam","Laabam","Dhanam","Sugam"},
    };

    public static boolean gowriGood(String name) {
        return name.equals("Amirtham") || name.equals("Uthi") || name.equals("Laabam")
                || name.equals("Dhanam") || name.equals("Sugam");
    }

    public static final String[] THITHI = {
        "Prathamai", "Dvitiyai", "Tritiyai", "Chaturthi", "Panchami", "Shashti",
        "Saptami", "Ashtami", "Navami", "Dasami", "Ekadasi", "Dvadasi",
        "Trayodasi", "Chaturdasi", "Pournami"
    };
    public static final String[] NAKSHATRA = {
        "Ashwini", "Bharani", "Karthigai", "Rohini", "Mrigasheersham", "Thiruvathirai",
        "Punarpoosam", "Poosam", "Aayilyam", "Magam", "Pooram", "Uthiram",
        "Hastham", "Chithirai", "Swathi", "Visakam", "Anusham", "Kettai",
        "Moolam", "Pooradam", "Uthiradam", "Thiruvonam", "Avittam", "Sadayam",
        "Poorattathi", "Uthirattathi", "Revathi"
    };
    public static final String[] YOGAM = {
        "Vishkambham", "Preethi", "Aayushman", "Saubhagyam", "Sobhanam", "Athigandam",
        "Sukarman", "Dhruthi", "Soolam", "Gandam", "Vriddhi", "Dhruvam",
        "Vyagatham", "Harshanam", "Vajram", "Siddhi", "Vyathipatham", "Variyan",
        "Parigham", "Sivam", "Siddham", "Sathyam", "Subham", "Suklam",
        "Brahman", "Indran", "Vaidhriti"
    };

    public static final class Day {
        public int year, month1, dayOfMonth, weekday; // weekday 0=Sun
        public TamilCalendar.TamilDate tamil;
        public int sunriseMin, sunsetMin;
        public int thithiIndex;      // 1..30 (16..30 = Krishna paksha)
        public int nakshatraIndex;   // 1..27
        public int thithiNoon, nakshatraNoon; // at local noon (subamuhurtham)
        public int nakshatraPada;    // 1..4
        public int yogamIndex;       // 0..26 into YOGAM
        public int karanamIndex;     // 0..6 movable, 7..10 fixed (Strings.KARANAM)
        public int karanaHalf;       // 0..59, half-thithi index at sunrise
        /** Festival/observance codes (see Strings.FESTIVAL_CODES), not display text. */
        public List<String> festivals = new ArrayList<>();
    }

    private static final java.util.Map<Integer, Day> DAY_CACHE = new java.util.HashMap<>();

    /** Day panchangam, memoised: the calendar asks for the same dates
     *  many times per screen (grid, corner boxes, Important days). */
    public static synchronized Day compute(int year, int month1, int dayOfMonth) {
        int key = year * 10000 + month1 * 100 + dayOfMonth;
        Day hit = DAY_CACHE.get(key);
        if (hit != null) return hit;
        if (DAY_CACHE.size() > 1500) DAY_CACHE.clear();
        Day d = computeUncached(year, month1, dayOfMonth);
        DAY_CACHE.put(key, d);
        return d;
    }

    private static Day computeUncached(int year, int month1, int dayOfMonth) {
        Day d = new Day();
        d.year = year; d.month1 = month1; d.dayOfMonth = dayOfMonth;
        Calendar cal = Calendar.getInstance(Astro.IST);
        cal.set(year, month1 - 1, dayOfMonth, 12, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        d.weekday = cal.get(Calendar.DAY_OF_WEEK) - 1;
        d.tamil = TamilCalendar.convert(year, month1, dayOfMonth);
        int[] ss = Astro.sunriseSunset(year, month1, dayOfMonth);
        d.sunriseMin = ss[0]; d.sunsetMin = ss[1];

        long atSunrise = Astro.istMillis(year, month1, dayOfMonth, d.sunriseMin);
        double sun = Astro.sunSidereal(atSunrise);
        double moon = Astro.moonSidereal(atSunrise);
        double diff = Astro.norm360(moon - sun);

        d.thithiIndex = (int) (diff / 12.0) + 1;
        long atNoon = Astro.istMillis(year, month1, dayOfMonth, (d.sunriseMin + d.sunsetMin) / 2);
        double noonDiff = Astro.norm360(Astro.moonSidereal(atNoon) - Astro.sunSidereal(atNoon));
        d.thithiNoon = (int) (noonDiff / 12.0) + 1;
        d.nakshatraNoon = (int) (Astro.moonSidereal(atNoon) / (360.0 / 27.0)) + 1;
        double nakSpan = 360.0 / 27.0;
        d.nakshatraIndex = (int) (moon / nakSpan) + 1;
        d.nakshatraPada = (int) ((moon % nakSpan) / (nakSpan / 4.0)) + 1;
        d.yogamIndex = (int) (Astro.norm360(sun + moon) / nakSpan) % 27;
        int karanaHalf = (int) (diff / 6.0); // 0..59
        d.karanaHalf = karanaHalf;
        if (karanaHalf == 0) d.karanamIndex = 7;
        else if (karanaHalf >= 57) d.karanamIndex = 8 + (karanaHalf - 57);
        else d.karanamIndex = (karanaHalf - 1) % 7;

        d.festivals = festivals(d);
        return d;
    }

    /** Thithi index at Chennai sunrise for a date, without festivals
     *  (for relative rules like Navaratri + 8 days). */
    static int thithiAt(int year, int month1, int dayOfMonth) {
        int[] ss = Astro.sunriseSunset(year, month1, dayOfMonth);
        long at = Astro.istMillis(year, month1, dayOfMonth, ss[0]);
        double diff = Astro.norm360(Astro.moonSidereal(at) - Astro.sunSidereal(at));
        return (int) (diff / 12.0) + 1;
    }

    /** Observance day for a thithi, once per lunar month: the first
     *  sunrise with that thithi, or — when the thithi is kshaya
     *  (skipped between two sunrises, e.g. Chathurthi Apr/Jul 2026,
     *  Vinayagar Chaturthi Sep 2029) — the day it passes. Without
     *  this, some months showed no Chathurthi and repeat (vriddhi)
     *  thithis showed it twice. */
    static boolean isThithiObservance(Day d, int target) {
        int[] prev = offsetDate(d, -1);
        int prevTh = thithiAt(prev[0], prev[1], prev[2]);
        if (d.thithiIndex == target) return prevTh != target;
        int step = (d.thithiIndex - prevTh + 30) % 30;
        int toTarget = (target - prevTh + 30) % 30;
        return toTarget > 0 && toTarget < step;
    }

    static int[] offsetDate(Day d, int deltaDays) {
        Calendar c = Calendar.getInstance(Astro.IST);
        c.set(d.year, d.month1 - 1, d.dayOfMonth, 12, 0, 0);
        c.add(Calendar.DAY_OF_MONTH, deltaDays);
        return new int[]{c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1,
                c.get(Calendar.DAY_OF_MONTH)};
    }

    /** Festival / special-day detection from Tamil date + thithi (approximate).
     *  Returns codes; display names per language live in Strings. */
    static List<String> festivals(Day d) {
        List<String> out = new ArrayList<>();
        int tm = d.tamil.monthIndex, td = d.tamil.day, th = d.thithiIndex;
        int gm = d.month1, gd = d.dayOfMonth;
        // Fixed Gregorian days printed on Tamil wall calendars.
        if (gm == 12 && gd == 25) out.add("CHRISTMAS");
        if (gm == 1 && gd == 1) out.add("NEW_YEAR");
        if (gm == 1 && gd == 26) out.add("REPUBLIC_DAY");
        if (gm == 5 && gd == 1) out.add("MAY_DAY");
        if (gm == 8 && gd == 15) out.add("INDEPENDENCE_DAY");
        if (gm == 9 && gd == 5) out.add("TEACHERS_DAY");
        if (gm == 10 && gd == 2) out.add("GANDHI_JAYANTI");
        if (gm == 11 && gd == 14) out.add("CHILDRENS_DAY");
        // Easter / Good Friday by the Gregorian computus (exact rule).
        int[] easter = easterSunday(d.year);
        if (gm == easter[0] && gd == easter[1]) out.add("EASTER");
        Calendar gf = Calendar.getInstance(Astro.IST);
        gf.set(d.year, easter[0] - 1, easter[1], 12, 0, 0);
        gf.add(Calendar.DAY_OF_MONTH, -2);
        if (gm == gf.get(Calendar.MONTH) + 1 && gd == gf.get(Calendar.DAY_OF_MONTH))
            out.add("GOOD_FRIDAY");
        // Islamic days by the tabular calendar, which gives the Tamil
        // Nadu government holiday dates of 2025 and 2027 as is. Ramzan
        // 2024 and 2026 and Bakrid 2026 were a day later. Moon
        // sighting can still shift these by a day: "(approx)".
        int[] hijri = hijriDate(d.year, gm, gd);
        int[] y1 = offsetDate(d, -1);
        int[] hijriEid = d.year == 2026 || (d.year == 2024 && gm == 4)
                ? hijriDate(y1[0], y1[1], y1[2]) : hijri;
        if (hijriEid[1] == 10 && hijriEid[2] == 1) out.add("RAMZAN");
        if (hijriEid[1] == 12 && hijriEid[2] == 10) out.add("BAKRID");
        if (hijri[1] == 3 && hijri[2] == 12) out.add("MILAD_UN_NABI");
        if (hijri[1] == 1 && hijri[2] == 10) out.add("MUHARRAM");
        if (hijri[1] == 1 && hijri[2] == 1) out.add("ISLAMIC_NEW_YEAR");
        // Tamil festivals. Lunar ones go by the lunar month (inLunarMonth),
        // nakshatram ones by the Tamil month (nakshatraFestival);
        // both checked against published dates (docs/DATA_SOURCES.md).
        if (tm == 0 && td == 1) out.add("TAMIL_NEW_YEAR");
        if (isBhogi(d)) out.add("BHOGI");
        if (tm == 9 && td == 1) out.add("PONGAL");
        if (tm == 9 && td == 2) out.add("MAATTU_PONGAL");
        if (tm == 9 && td == 3) out.add("KAANUM_PONGAL");
        if (nakshatraFestival(d, 9, 330, 8, true)) out.add("THAI_POOSAM");
        if (tm == 3 && td == 18) out.add("AADI_PERUKKU");
        if (lunarFestival(d, 3, 15)) out.add("GURU_POURNAMI");
        if (tm == 3 && th == 30) out.add("AADI_AMAVASAI");
        if (tm == 8 && th == 11) out.add("VAIKUNTA_EKADASI");
        if (tm == 8 && d.nakshatraIndex == 6) out.add("THIRUVATHIRAI");
        if (tm == 8 && isThithiObservance(d, 30)) out.add("HANUMAN_JAYANTHI");
        if (nakshatraFestival(d, 7, AT_LAMP_LIGHTING, 3, true)) out.add("KARTHIGAI_DEEPAM");
        if (lunarFestival(d, 7, 6)) out.add("KANDA_SASHTI");
        if (nakshatraFestival(d, 11, 60, 12, true)) out.add("PANGUNI_UTHIRAM");
        if (nakshatraFestival(d, 10, 60, 10, true)) out.add("MAASI_MAGAM");
        // Maha Shivaratri: Masi chaturdashi at midnight (nishita), e.g.
        // 15 Feb 2026, 6 Mar 2027 (sunrise thithi was a day late).
        if (tm == 10 && thithiObsAt(d, true, 360, 29)) out.add("MAHA_SHIVARATRI");
        // Rama Navami: shukla navami at midday in Chaitra, the lunar
        // month that holds Mesha sankranti (26 Mar 2026, 15 Apr 2027,
        // not the Vaisakha navami a month later).
        if (thithiObsAt(d, false, 390, 9) && inLunarMonth(d, 0, 9)) out.add("RAMA_NAVAMI");
        if (lunarFestival(d, 1, 15)) out.add("BUDDHA_POURNAMI");
        if (lunarFestival(d, 4, 15)) out.add("AVANI_AVITTAM");
        if (nakshatraFestival(d, 4, AT_SUNSET, 22, false)) out.add("ONAM");
        // Vinayagar Chaturthi: chaturthi at midday (madhyahna), 14 Sep
        // 2026 (sunrise thithi gave 15).
        if (tm == 4 && thithiObsAt(d, false, 330, 4))
            out.add("VINAYAGAR_CHATURTHI_FEST");
        if (lunarFestival(d, 4, 23)) out.add("KRISHNA_JAYANTHI");
        // Navaratri: first day of lunar Ashvina, the day before when
        // Prathamai falls between two sunrises (30 Sep 2027).
        // Vijayadasami: Dasami in the afternoon, 8 h after sunrise;
        // Saraswati/Ayudha Pooja the day before it.
        if (isNavaratriStart(d)) out.add("NAVARATRI");
        if (isVijayadasami(dayAfter(d))) {
            out.add("SARASWATI_POOJA");
            out.add("AYUDHA_POOJA");
        }
        if (lunarFestival(d, 6, 29)) {
            out.add("DEEPAVALI");
            out.add("JAIN_DIWALI");
        }
        // Printed-sheet observances (v2.2.0), computable rules, approx.
        if (isThithiObservance(d, 1)) out.add("CHANDRA_DARISANAM"); // day after Amavasai
        int[] vasthuDay = {10, 21, 0, 11, 6, 0, 11, 8, 0, 12, 22, 0};
        if (vasthuDay[tm] == td) out.add("VASTHU_NAAL");
        if (gm == 5 && gd == 4) out.add("AGNI_START");
        if (gm == 5 && gd == 28) out.add("AGNI_END");
        if (nakshatraFestival(d, 3, 0, 11, false)) out.add("AADI_POORAM");
        if (isVaralakshmi(d)) out.add("VARALAKSHMI");
        if (tm == 0 && th == 15) out.add("CHITHRA_POURNAMI");
        if (tm == 1 && d.nakshatraIndex == 16) out.add("VAIKASI_VISAKAM");
        if (nakshatraFestival(d, 2, 0, 12, false)) out.add("AANI_THIRUMANJANAM");
        if (isVijayadasami(d)) out.add("VIJAYADASAMI");
        // Jain festivals (lunar; sangh calendars can differ by a day,
        // hence "(approx)"). Mahavir Jayanti = Chaitra Shukla Trayodashi
        // (31 Mar 2026, 19 Apr 2027). Paryushana (Shvetambara) runs 8 days ending
        // Samvatsari = Bhadrapada Shukla Chaturthi (8-15 Sep 2026,
        // 28 Aug-4 Sep 2027). Jain Diwali (Mahavir Nirvana) falls on
        // Deepavali itself.
        if (lunarFestival(d, 0, 13)) out.add("MAHAVIR_JAYANTI");
        if (th == 27 && inWindow(gm, gd, 8, 15, 9, 14)) out.add("PARYUSHANA");
        if (lunarFestival(d, 5, 4)) out.add("SAMVATSARI");
        if (lunarFestival(d, 1, 3)) out.add("AKSHAYA_TRITIYA");
        // Observance days follow the printed Tamil wall calendar
        // (checked against the Oct-Dec 2026 sheets), which assign each
        // observance by the thithi at a time of day, not at sunrise:
        //   Ekadasi          thithi 3 h after sunrise
        //   Sashti/Chathurthi/Ashtami/Navami  thithi 5.5 h after sunrise
        //   Amavasai/Pournami/Sankatahara     thithi at sunset
        //   Pradosham        thithi 1.5 h after sunset (pradosha kalam)
        //   Kiruthigai/Thiruvonam             nakshatram at sunset
        // The first day it holds is the observance day (a thithi
        // skipped between two such moments, kshaya, is shown on the
        // day it passes).
        if (thithiObsAt(d, false, 180, 11, 26)) out.add("EKADASI");
        if (thithiObsAt(d, true, 90, 13, 28)) out.add("PRADOSHAM");
        if (thithiObsAt(d, true, 0, 15)) out.add("POURNAMI");
        if (thithiObsAt(d, true, 0, 30)) out.add("AMAVASAI");
        if (thithiObsAt(d, false, 330, 6, 21)) out.add("SASHTI");
        // Monthly valarpirai Chathurthi (every month). The annual
        // Vinayagar Chaturthi is the Avani one above (_FEST) only.
        if (tm != 4 && thithiObsAt(d, false, 330, 4)) out.add("CHATHURTHI");
        if (thithiObsAt(d, true, 0, 19)) out.add("SANKATAHARA_CHATURTHI");
        if (thithiObsAt(d, false, 330, 8, 23)) out.add("ASHTAMI");
        if (thithiObsAt(d, false, 330, 9, 24)) out.add("NAVAMI");
        if (nakshatraObsAt(d, 0, AT_SUNSET, 3)) out.add("KIRUTHIGAI");
        if (nakshatraObs(d, 16)) out.add("VISAKAM");
        if (nakshatraObs(d, 8)) out.add("POOSAM");
        if (nakshatraObsAt(d, 0, AT_SUNSET, 22)) out.add("THIRUVONAM");
        return out;
    }

    /** Thithi index at a reference moment: minutes after sunrise or
     *  after sunset on the given IST date. */
    static int thithiRef(int year, int month1, int day, boolean fromSunset, int offMin) {
        int[] ss = Astro.sunriseSunset(year, month1, day);
        long at = Astro.istMillis(year, month1, day, (fromSunset ? ss[1] : ss[0]) + offMin);
        double diff = Astro.norm360(Astro.moonSidereal(at) - Astro.sunSidereal(at));
        return (int) (diff / 12.0) + 1;
    }

    /** Observance day for a thithi, judged at a reference moment of the
     *  day (see festivals()): the first day the thithi holds at that
     *  moment, or the day it passes when skipped between two days. */
    static boolean thithiObsAt(Day d, boolean fromSunset, int offMin, int... targets) {
        int cur = thithiRef(d.year, d.month1, d.dayOfMonth, fromSunset, offMin);
        int[] p = offsetDate(d, -1);
        int prev = thithiRef(p[0], p[1], p[2], fromSunset, offMin);
        for (int t : targets) {
            if (cur == t) {
                if (prev != t) return true;
                continue;
            }
            int step = (cur - prev + 30) % 30;
            int toTarget = (t - prev + 30) % 30;
            if (toTarget > 0 && toTarget < step) return true;
        }
        return false;
    }

    /** True when this date, holding the given thithi (1..30), lies in
     *  the lunar (amanta) month n, 0 = Chaitra .. 11 = Phalguna: the
     *  month in which the Sun enters sidereal sign n. A leap (adhika)
     *  month has no such entry, so festivals skip it. */
    static boolean inLunarMonth(Day d, int n, int thithi) {
        long[] first = prathamaiNear(Astro.istMillis(d.year, d.month1, d.dayOfMonth, 0)
                - (thithi - 1) * 86400000L);
        if (first == null) return false;
        long[] next = prathamaiNear(first[0] + (long) (29.53 * 86400000L));
        return next != null
                && (int) (Astro.sunSidereal(first[0]) / 30.0) == (n + 11) % 12
                && (int) (Astro.sunSidereal(next[0]) / 30.0) == n;
    }

    private static long[] prathamaiNear(long dayStart) {
        return spanNear(SPAN_THITHI, 1, dayStart, dayStart + 86400000L);
    }

    /** Festival on a thithi of a lunar month, once a year. */
    static boolean lunarFestival(Day d, int lunarMonth, int thithi) {
        return isThithiObservance(d, thithi) && inLunarMonth(d, lunarMonth, thithi);
    }

    static boolean isNavaratriStart(Day d) {
        if (d.thithiIndex != 1 && d.thithiIndex != 30) return false;
        Day next = dayAfter(d);
        boolean first = d.thithiIndex == 1
                ? isThithiObservance(d, 1)
                : thithiAt(next.year, next.month1, next.dayOfMonth) == 2;
        return first && inLunarMonth(d, 6, 1);
    }

    static boolean isVijayadasami(Day d) {
        return thithiObsAt(d, false, 480, 10) && inLunarMonth(d, 6, 10);
    }

    /** Varalakshmi Vratham: the last Friday before Avani Avittam. */
    static boolean isVaralakshmi(Day d) {
        if (d.weekday != 5) return false;
        for (int i = 1; i <= 7; i++) {
            if (lunarFestival(dayAt(d, i), 4, 15)) return true;
        }
        return false;
    }

    private static Day dayAfter(Day d) { return dayAt(d, 1); }

    /** Date and sunrise thithi only, for rules that look ahead. */
    private static Day dayAt(Day d, int deltaDays) {
        int[] o = offsetDate(d, deltaDays);
        Day r = new Day();
        r.year = o[0]; r.month1 = o[1]; r.dayOfMonth = o[2];
        r.thithiIndex = thithiAt(o[0], o[1], o[2]);
        return r;
    }

    // Reference moments for nakshatraRef, besides minutes after sunrise.
    static final int AT_SUNSET = -1, AT_LAMP_LIGHTING = -2;

    static int nakshatraRef(int[] date, int moment) {
        int[] ss = Astro.sunriseSunset(date[0], date[1], date[2]);
        int minutes = moment == AT_SUNSET ? ss[1]
                : moment == AT_LAMP_LIGHTING ? ss[1] + 30 : ss[0] + moment;
        long at = Astro.istMillis(date[0], date[1], date[2], minutes);
        return (int) (Astro.moonSidereal(at) / (360.0 / 27.0)) + 1;
    }

    /** Nakshatra observance judged at a moment of the day: the first
     *  day it holds then, or the day it is skipped over. */
    static boolean nakshatraObsAt(Day d, int deltaDays, int moment, int target) {
        int cur = nakshatraRef(offsetDate(d, deltaDays), moment);
        int prev = nakshatraRef(offsetDate(d, deltaDays - 1), moment);
        if (cur == target) return prev != target;
        int step = (cur - prev + 27) % 27;
        int toTarget = (target - prev + 27) % 27;
        return toTarget > 0 && toTarget < step;
    }

    /** Festival on a nakshatram of a Tamil month. When the month holds
     *  it twice, the later one is the festival (Onam 15 Sep 2024), but
     *  a full-moon festival keeps the earlier one if the moon is not
     *  yet waning then (Karthigai Deepam 17 Nov 2032, but Thai Poosam
     *  11 Feb 2025, not 14 Jan). */
    static boolean nakshatraFestival(Day d, int tamilMonth, int moment,
                                     int target, boolean fullMoon) {
        if (d.tamil.monthIndex != tamilMonth
                || !nakshatraObsAt(d, 0, moment, target)) return false;
        for (int i = 26; i <= 29; i++) {
            if (inTamilMonth(d, i, tamilMonth) && nakshatraObsAt(d, i, moment, target))
                return fullMoon && d.thithiIndex <= 15;
            if (fullMoon && inTamilMonth(d, -i, tamilMonth)
                    && nakshatraObsAt(d, -i, moment, target)
                    && dayAt(d, -i).thithiIndex <= 15) return false;
        }
        return true;
    }

    private static boolean inTamilMonth(Day d, int deltaDays, int tamilMonth) {
        int[] o = offsetDate(d, deltaDays);
        return TamilCalendar.convert(o[0], o[1], o[2]).monthIndex == tamilMonth;
    }

    static int nakshatraAt(int year, int month1, int dayOfMonth) {
        int[] ss = Astro.sunriseSunset(year, month1, dayOfMonth);
        long at = Astro.istMillis(year, month1, dayOfMonth, ss[0]);
        return (int) (Astro.moonSidereal(at) / (360.0 / 27.0)) + 1;
    }

    /** Nakshatra observance: at sunrise (both days when it spans two
     *  sunrises) or the day it passes when skipped between sunrises. */
    static boolean nakshatraObs(Day d, int target) {
        if (d.nakshatraIndex == target) return true;
        int[] prev = offsetDate(d, -1);
        int prevNak = nakshatraAt(prev[0], prev[1], prev[2]);
        int step = (d.nakshatraIndex - prevNak + 27) % 27;
        int toTarget = (target - prevNak + 27) % 27;
        return toTarget > 0 && toTarget < step;
    }

    /** Monthly observances listed first in Important days, in this
     *  exact order (v2.4.1, Aravind: Kiruthigai/Pournami must be
     *  visible at the top of the table below, not below the fold):
     *  Amavasai, Pournami, Kiruthigai, Ekadasi, Pradosham, Sashti,
     *  Chathurthi, Sankatahara, then the other observances, then
     *  the month's other festivals. */
    public static final String[] OBSERVANCE_CODES = {
        "AMAVASAI", "POURNAMI", "KIRUTHIGAI", "EKADASI", "PRADOSHAM",
        "SASHTI", "CHATHURTHI", "SANKATAHARA_CHATURTHI", "ASHTAMI",
        "NAVAMI", "VISAKAM", "POOSAM", "THIRUVONAM", "CHANDRA_DARISANAM"
    };

    /** Observances that must never be hidden in a date cell just
     *  because another festival/observance won the big picture that
     *  day (v2.4.1: Kiruthigai on 22 Dec 2026 was hidden behind
     *  Pradosham and Pournami on 24 Dec behind Thiruvathirai). */
    public static final String[] CELL_ALWAYS_SHOW_CODES = {
        "AMAVASAI", "POURNAMI", "KIRUTHIGAI", "EKADASI", "PRADOSHAM",
        "SASHTI", "CHATHURTHI", "SANKATAHARA_CHATURTHI"
    };

    /** Secondary observances for a date cell: every observance on
     *  the day other than the primary picture code, in Important
     *  days order (always-show codes first). The cell draws these
     *  as a small symbol + label line under the primary picture,
     *  so a day can show two (or more) observances like the
     *  printed sheet instead of hiding all but one. */
    public static List<String> cellSecondaryCodes(Day d, String primaryCode) {
        List<String> out = new ArrayList<>();
        for (String code : OBSERVANCE_CODES) {
            if (!code.equals(primaryCode) && d.festivals.contains(code)) {
                out.add(code);
            }
        }
        return out;
    }

    /** Approx start/end (epoch millis, IST) of the thithi or
     *  nakshatra behind an observance code on this date, computed
     *  from the same Chennai approximation as the panchangam.
     *  Null for fixed-date festivals with no thithi/nakshatra span.
     *  When the span crosses midnight both dates are highlighted in
     *  the grid and the summary/detail show start and end (v2.3.1). */
    public static long[] observanceSpan(String code, Day d) {
        int[] thithis = null;
        int nakshatra = 0;
        switch (code) {
            case "AMAVASAI": case "AADI_AMAVASAI": thithis = new int[]{30}; break;
            case "POURNAMI": case "GURU_POURNAMI": case "BUDDHA_POURNAMI":
            case "CHITHRA_POURNAMI": case "AVANI_AVITTAM":
                thithis = new int[]{15}; break;
            case "EKADASI": case "VAIKUNTA_EKADASI":
                thithis = new int[]{11, 26}; break;
            case "PRADOSHAM": thithis = new int[]{13, 28}; break;
            case "SASHTI": case "KANDA_SASHTI":
                thithis = new int[]{6, 21}; break;
            case "CHATHURTHI": case "VINAYAGAR_CHATURTHI_FEST":
                thithis = new int[]{4}; break;
            case "SANKATAHARA_CHATURTHI": thithis = new int[]{19}; break;
            case "ASHTAMI": case "KRISHNA_JAYANTHI":
                thithis = new int[]{8, 23}; break;
            case "NAVAMI": case "RAMA_NAVAMI":
                thithis = new int[]{9, 24}; break;
            case "CHANDRA_DARISANAM": thithis = new int[]{1}; break;
            case "KIRUTHIGAI": case "KARTHIGAI_DEEPAM": nakshatra = 3; break;
            case "VISAKAM": case "VAIKASI_VISAKAM": nakshatra = 16; break;
            case "POOSAM": case "THAI_POOSAM": nakshatra = 8; break;
            case "MAASI_MAGAM": nakshatra = 10; break;
            case "PANGUNI_UTHIRAM": case "AANI_THIRUMANJANAM":
                nakshatra = 12; break;
            case "THIRUVONAM": case "ONAM": nakshatra = 22; break;
            case "THIRUVATHIRAI": nakshatra = 6; break;
            default: return null;
        }
        long dayStart = Astro.istMillis(d.year, d.month1, d.dayOfMonth, 0);
        long dayEnd = dayStart + 86400000L;
        long[] best = null;
        if (nakshatra > 0) {
            best = spanNear(SPAN_NAKSHATRA, nakshatra, dayStart, dayEnd);
        } else {
            for (int t : thithis) {
                long[] span = spanNear(SPAN_THITHI, t, dayStart, dayEnd);
                if (span == null) continue;
                // Prefer the span that intersects this calendar day
                // (the kshaya/vriddhi occurrence), else the closest.
                if (best == null || spanDistance(span, dayStart, dayEnd)
                        < spanDistance(best, dayStart, dayEnd)) best = span;
            }
        }
        return best;
    }

    private static long spanDistance(long[] span, long from, long to) {
        if (span[1] < from) return from - span[1];
        if (span[0] > to) return span[0] - to;
        return 0;
    }

    // Span kinds for spanNear (v2.4.0 day detail page).
    static final int SPAN_THITHI = 0;    // Moon-Sun elongation, 12 deg, index 1..30
    static final int SPAN_NAKSHATRA = 1; // Moon longitude, 360/27 deg, index 1..27
    static final int SPAN_YOGAM = 2;     // Sun+Moon longitude, 360/27 deg, index 0..26
    static final int SPAN_KARANAM = 3;   // elongation half-thithi, 6 deg, index 0..59

    /** Approx start/end of the thithi at sunrise on this date. */
    public static long[] thithiSpan(Day d) {
        return daySpan(d, SPAN_THITHI, d.thithiIndex);
    }

    /** Approx start/end of the nakshatram at sunrise on this date. */
    public static long[] nakshatraSpan(Day d) {
        return daySpan(d, SPAN_NAKSHATRA, d.nakshatraIndex);
    }

    /** Approx start/end of the yogam at sunrise on this date. */
    public static long[] yogamSpan(Day d) {
        return daySpan(d, SPAN_YOGAM, d.yogamIndex);
    }

    /** Approx start/end of the karanam at sunrise on this date. */
    public static long[] karanamSpan(Day d) {
        return daySpan(d, SPAN_KARANAM, d.karanaHalf);
    }

    private static long[] daySpan(Day d, int kind, int index) {
        long dayStart = Astro.istMillis(d.year, d.month1, d.dayOfMonth, 0);
        return spanNear(kind, index, dayStart, dayStart + 86400000L);
    }

    /** Interval where the thithi / nakshatra / yogam / karanam is
     *  active, nearest the given IST day. Boundaries refined by
     *  bisection on the elongation / longitudes; approximate like
     *  the rest of the panchangam. */
    static long[] spanNear(int kind, int index, long dayStart, long dayEnd) {
        double width = kind == SPAN_THITHI ? 12.0
                : kind == SPAN_KARANAM ? 6.0 : 360.0 / 27.0;
        double startBoundary = kind == SPAN_YOGAM || kind == SPAN_KARANAM
                ? index * width : (index - 1) * width;
        long step = 30L * 60 * 1000;
        long from = dayStart - 3L * 86400000L;
        long to = dayEnd + 3L * 86400000L;
        long[] best = null;
        boolean started = false; // a sentinel fails: millis are negative before 1970
        long activeStart = 0;
        boolean prevActive = spanActive(kind, startBoundary, width, from);
        if (prevActive) { activeStart = from; started = true; }
        for (long t = from + step; t <= to; t += step) {
            boolean active = spanActive(kind, startBoundary, width, t);
            if (active && !prevActive) {
                activeStart = refineBoundary(kind, startBoundary, width,
                        t - step, t, true);
                started = true;
            } else if (!active && started) {
                long end = refineBoundary(kind, startBoundary, width,
                        t - step, t, false);
                long[] span = {activeStart, end};
                if (best == null || spanDistance(span, dayStart, dayEnd)
                        < spanDistance(best, dayStart, dayEnd)) best = span;
                started = false;
            }
            prevActive = active;
        }
        return best;
    }

    private static boolean spanActive(int kind, double startBoundary,
                                      double width, long t) {
        double value;
        if (kind == SPAN_NAKSHATRA) {
            value = Astro.moonSidereal(t);
        } else if (kind == SPAN_YOGAM) {
            value = Astro.norm360(Astro.sunSidereal(t) + Astro.moonSidereal(t));
        } else {
            value = Astro.norm360(Astro.moonSidereal(t) - Astro.sunSidereal(t));
        }
        return Astro.norm360(value - startBoundary) < width;
    }

    private static long refineBoundary(int kind, double startBoundary,
                                       double width, long lo, long hi,
                                       boolean entering) {
        for (int i = 0; i < 24; i++) {
            long mid = (lo + hi) / 2;
            boolean active = spanActive(kind, startBoundary, width, mid);
            if (active == entering) hi = mid; else lo = mid;
        }
        return entering ? hi : lo;
    }

    /** Gregorian date inside an inclusive month/day window (same year). */
    static boolean inWindow(int month1, int day, int fromM, int fromD, int toM, int toD) {
        int v = month1 * 100 + day;
        return v >= fromM * 100 + fromD && v <= toM * 100 + toD;
    }

    /** Bhogi is the day before Thai Pongal (Thai 1). */
    static boolean isBhogi(Day d) {
        Calendar next = Calendar.getInstance(Astro.IST);
        next.set(d.year, d.month1 - 1, d.dayOfMonth, 12, 0, 0);
        next.add(Calendar.DAY_OF_MONTH, 1);
        TamilCalendar.TamilDate t = TamilCalendar.convert(
                next.get(Calendar.YEAR), next.get(Calendar.MONTH) + 1,
                next.get(Calendar.DAY_OF_MONTH));
        return t.monthIndex == 9 && t.day == 1;
    }

    /** Western Easter Sunday {month, day} by the Gregorian computus. */
    static int[] easterSunday(int year) {
        int a = year % 19, b = year / 100, c = year % 100;
        int d = b / 4, e = b % 4, f = (b + 8) / 25, g = (b - f + 1) / 3;
        int h = (19 * a + b - d - g + 15) % 30;
        int i = c / 4, k = c % 4;
        int l = (32 + 2 * e + 2 * i - h - k) % 7;
        int m = (a + 11 * h + 22 * l) / 451;
        int month = (h + l - 7 * m + 114) / 31;
        int day = (h + l - 7 * m + 114) % 31 + 1;
        return new int[]{month, day};
    }

    /** Tabular (civil) Islamic date {year, month, day} for a Gregorian
     *  date. Arithmetic calendar: Eid observance by moon sighting may
     *  differ by a day, hence "(approx)" in the display names. */
    static int[] hijriDate(int year, int month1, int dayOfMonth) {
        int a = (14 - month1) / 12;
        int y = year + 4800 - a;
        int m = month1 + 12 * a - 3;
        int jdn = dayOfMonth + (153 * m + 2) / 5 + 365 * y + y / 4
                - y / 100 + y / 400 - 32045;
        int jd = jdn - 1948440 + 10632;
        int n = (jd - 1) / 10631;
        jd = jd - 10631 * n + 354;
        int j = ((10985 - jd) / 5316) * ((50 * jd) / 17719)
                + (jd / 5670) * ((43 * jd) / 15238);
        jd = jd - ((30 - j) / 15) * ((17719 * j) / 50)
                - (j / 16) * ((15238 * j) / 43) + 29;
        int hMonth = (24 * jd) / 709;
        int hDay = jd - (709 * hMonth) / 24;
        int hYear = 30 * n + j - 30;
        return new int[]{hYear, hMonth, hDay};
    }

    /** Karinaal: fixed Tamil-month days printed in wall calendars as
     *  unsuitable for new beginnings (commonly printed list, 35 days;
     *  some calendars differ by a day or two). Index = Tamil month.
     *  Karthigai 7 added and Margazhi 11 dropped to match the Oct-Dec
     *  2026 printed sheets (karinaal 23 Nov, none on 26 Dec). */
    static final int[][] KARINAAL = {
        {6, 15}, {7, 16, 17, 24}, {1, 6}, {2, 10, 20}, {2, 9, 28}, {16, 29},
        {6, 20}, {1, 7, 10, 17}, {6, 9}, {1, 2, 3, 11, 17}, {15, 16, 17}, {6, 15, 19}
    };

    public static boolean isKarinaal(TamilCalendar.TamilDate td) {
        for (int d : KARINAAL[td.monthIndex]) if (d == td.day) return true;
        return false;
    }

    /** Subamuhurtham day (approximate, calibrated on the Oct-Dec 2026
     *  printed sheets): not in Aadi, Purattasi or Margazhi; not Tue/Sat;
     *  a marriage nakshatram at sunrise or noon; thithi at noon not
     *  Pratamai, Navami, Dasami, Dvadasi or Pournami; and not a
     *  karinaal. Printed calendars apply further rules (lagna, tara
     *  bala), so this is a reference marker only. */
    public static boolean isSubamuhurtham(Day d) {
        int tm = d.tamil.monthIndex;
        if (tm == 3 || tm == 5 || tm == 8) return false;
        if (d.weekday == 2 || d.weekday == 6) return false;
        int th = d.thithiNoon > 15 ? d.thithiNoon - 15 : d.thithiNoon;
        if (th == 1 || th == 9 || th == 10 || th == 12 || th == 15) return false;
        int[] nak = {4, 5, 8, 10, 12, 13, 15, 17, 19, 21, 22, 26, 27};
        boolean nakOk = false;
        for (int n : nak) if (n == d.nakshatraIndex || n == d.nakshatraNoon) nakOk = true;
        if (!nakOk) return false;
        return !isKarinaal(d.tamil);
    }

    /** Gowri good periods for the day: list of {startMin, endMin} + names parallel. */
    public static List<int[]> gowriGoodPeriods(Day d, List<String> namesOut) {
        List<int[]> out = new ArrayList<>();
        double span = (d.sunsetMin - d.sunriseMin) / 8.0;
        for (int i = 0; i < 8; i++) {
            String name = GOWRI_DAY[d.weekday][i];
            if (!gowriGood(name)) continue;
            int start = (int) Math.round(d.sunriseMin + i * span);
            int end = (int) Math.round(d.sunriseMin + (i + 1) * span);
            // Skip periods fully inside rahu/yama/kuligai fixed windows.
            if (inside(start, end, RAHU_KALAM[d.weekday])
                    || inside(start, end, YAMAGANDAM[d.weekday])
                    || inside(start, end, KULIGAI[d.weekday])) continue;
            out.add(new int[]{start, end});
            namesOut.add(name);
        }
        return out;
    }

    private static boolean inside(int s, int e, int[] w) {
        return s >= w[0] - 5 && e <= w[1] + 5;
    }

    /** Time in the chosen language: AM/PM, மு.ப./பி.ப., Kaalai/Maalai. */
    public static String fmtTime(int lang, int minutes) {
        int h = minutes / 60, m = minutes % 60;
        String ap = Strings.AM_PM[lang][h >= 12 ? 1 : 0];
        int h12 = h % 12;
        if (h12 == 0) h12 = 12;
        return String.format(java.util.Locale.ENGLISH, "%d:%02d %s", h12, m, ap);
    }

    public static String fmtRange(int lang, int[] r) {
        return fmtTime(lang, r[0]) + " – " + fmtTime(lang, r[1]);
    }
}

/**
 * Language tables: English, Tamil (தமிழ் script) and Tanglish
 * (Tamil written in English letters, e.g. "Nalla Neram", "Rahu Kalam").
 * Kept in this file so the CI unit-test compile list stays valid.
 * Every table is indexed [language][item]; completeness is unit-tested.
 */
final class Strings {
    private Strings() {}

    static final int EN = 0, TA = 1, TANGLISH = 2;

    static String code(int lang) {
        return lang == TA ? "ta" : lang == TANGLISH ? "tanglish" : "en";
    }

    static int fromCode(String code) {
        if ("ta".equals(code)) return TA;
        if ("tanglish".equals(code)) return TANGLISH;
        return EN;
    }

    // ---- Gregorian months / weekdays ----
    static final String[][] GREG_MONTHS = {
        {"January", "February", "March", "April", "May", "June",
         "July", "August", "September", "October", "November", "December"},
        {"ஜனவரி", "பிப்ரவரி", "மார்ச்", "ஏப்ரல்", "மே", "ஜூன்",
         "ஜூலை", "ஆகஸ்ட்", "செப்டம்பர்", "அக்டோபர்", "நவம்பர்", "டிசம்பர்"},
        {"Janavari", "Pebruvari", "Maarch", "Epral", "Me", "Joon",
         "Joolai", "Aagast", "Septambar", "Aktobar", "Navambar", "Disambar"},
    };
    static final String[][] GREG_MONTHS_SHORT = {
        {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
         "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"},
        {"ஜன", "பிப்", "மார்", "ஏப்", "மே", "ஜூன்",
         "ஜூலை", "ஆக", "செப்", "அக்", "நவ", "டிச"},
        {"Jana", "Peb", "Maar", "Epr", "Me", "Joon",
         "Joolai", "Aag", "Sept", "Akt", "Nav", "Dis"},
    };
    static final String[][] WEEKDAYS = {
        Panchangam.WEEKDAYS,
        Panchangam.WEEKDAYS_TAMIL,
        {"Gnayiru", "Thingal", "Sevvai", "Budhan", "Vyazhan", "Velli", "Sani"},
    };
    static final String[][] WEEKDAYS_SHORT = {
        {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"},
        {"ஞாயி", "திங்", "செவ்", "புத", "வியா", "வெள்", "சனி"},
        {"Gna", "Thi", "Sev", "Bud", "Vya", "Vel", "Sani"},
    };

    // ---- Tamil months / years ----
    static final String[][] TAMIL_MONTHS = {
        TamilCalendar.MONTHS, TamilCalendar.MONTHS_TAMIL, TamilCalendar.MONTHS,
    };
    static final String[][] TAMIL_MONTHS_SHORT = {
        TamilCalendar.MONTHS_SHORT,
        {"சித்", "வை", "ஆனி", "ஆடி", "ஆவ", "புர",
         "ஐப்", "கார்", "மார்", "தை", "மாசி", "பங்"},
        {"Chith", "Vaig", "Aani", "Aadi", "Aava", "Pura",
         "Aipp", "Kaar", "Maarg", "Thai", "Maasi", "Pang"},
    };
    /** 60-year cycle names in Tamil script, same order as TamilCalendar.YEAR_NAMES. */
    static final String[] YEAR_NAMES_TA = {
        "பிரபவ", "விபவ", "சுக்ல", "பிரமோதூத", "பிரஜோற்பத்தி", "ஆங்கிரச",
        "ஸ்ரீமுக", "பவ", "யுவ", "தாது", "ஈஸ்வர", "வெகுதான்ய",
        "பிரமாதி", "விக்கிரம", "விஷு", "சித்திரபானு", "சுபானு", "தாரண",
        "பார்த்திப", "விய", "சர்வஜித்", "சர்வதாரி", "விரோதி", "விக்கிருதி",
        "கர", "நந்தன", "விஜய", "ஜெய", "மன்மத", "துன்முகி",
        "ஏவிளம்பி", "விளம்பி", "விகாரி", "சார்வரி", "பிளவ", "சுபகிருது",
        "சோபகிருது", "குரோதி", "விசுவாவசு", "பராபவ", "பிலவங்க", "கீலக",
        "சௌம்ய", "சாதாரண", "விரோதிகிருது", "பரிதாபி", "பிரமாதீச", "ஆனந்த",
        "ராட்சச", "நள", "பிங்கள", "காளயுக்தி", "சித்தார்த்தி", "ரௌத்திரி",
        "துன்மதி", "துந்துபி", "ருத்ரோத்காரி", "ரக்தாட்சி", "குரோதன", "அட்சய",
    };

    /** 60-year cycle names in Tanglish, same order as YEAR_NAMES_TA. */
    static final String[] YEAR_NAMES_TANGLISH = {
        "Pirapava", "Vibava", "Sukla", "Piramodhootha", "Pirajorpatti", "Aangirasa",
        "Sreemuga", "Pava", "Yuva", "Thaadhu", "Eesvara", "Vegudhaanya",
        "Piramaadhi", "Vikkirama", "Vishu", "Sithirabaanu", "Subaanu", "Thaarana",
        "Paarthiba", "Viya", "Sarvajith", "Sarvadhaari", "Virodhi", "Vikkirudhi",
        "Kara", "Nandhana", "Vijaya", "Jeya", "Manmadha", "Thunmugi",
        "Evilambi", "Vilambi", "Vikaari", "Saarvari", "Pilava", "Subakirudhu",
        "Sobakirudhu", "Kurodhi", "Visuvaavasu", "Paraabava", "Pilavanga", "Keelaga",
        "Sowmya", "Saadhaarana", "Virodhikirudhu", "Paridhaabi", "Piramaadheesa", "Aanandha",
        "Raatchasa", "Nala", "Pingala", "Kaalayukthi", "Siththaarthi", "Rowththiri",
        "Thunmadhi", "Thundhubi", "Rudhrodgaari", "Rakthaatchi", "Kurodhana", "Atchaya",
    };

    static String yearName(int lang, TamilCalendar.TamilDate td) {
        if (lang == EN) return td.yearName();
        int idx = ((td.tamilYearStartGregorian - 1987) % 60 + 60) % 60;
        return lang == TA ? YEAR_NAMES_TA[idx] : YEAR_NAMES_TANGLISH[idx];
    }

    // ---- Panchangam names ----
    static final String[][] THITHI = {
        Panchangam.THITHI,
        {"பிரதமை", "துவிதியை", "திருதியை", "சதுர்த்தி", "பஞ்சமி", "சஷ்டி",
         "சப்தமி", "அஷ்டமி", "நவமி", "தசமி", "ஏகாதசி", "துவாதசி",
         "திரயோதசி", "சதுர்த்தசி", "பௌர்ணமி"},
        {"Prathamai", "Duvithiyai", "Thiruthiyai", "Chaturthi", "Panchami", "Sashti",
         "Saptami", "Ashtami", "Navami", "Dasami", "Ekadasi", "Duvadasi",
         "Thirayodasi", "Chaturdasi", "Pournami"},
    };
    static final String[] AMAVASAI = {"Amavasai", "அமாவாசை", "Amavasai"};
    static final String[][] PAKSHA = {
        {"Waxing moon", "Waning moon"},
        {"வளர்பிறை", "தேய்பிறை"},
        {"Valarpirai", "Theipirai"},
    };

    static String thithiName(int lang, int thithiIndex) { // 1..30
        if (thithiIndex == 30) return AMAVASAI[lang];
        return THITHI[lang][thithiIndex <= 15 ? thithiIndex - 1 : thithiIndex - 16];
    }

    static String paksha(int lang, int thithiIndex) {
        return PAKSHA[lang][thithiIndex <= 15 ? 0 : 1];
    }

    static final String[][] NAKSHATRA = {
        Panchangam.NAKSHATRA,
        {"அசுவினி", "பரணி", "கார்த்திகை", "ரோகிணி", "மிருகசீரிடம்", "திருவாதிரை",
         "புனர்பூசம்", "பூசம்", "ஆயில்யம்", "மகம்", "பூரம்", "உத்திரம்",
         "அஸ்தம்", "சித்திரை", "சுவாதி", "விசாகம்", "அனுஷம்", "கேட்டை",
         "மூலம்", "பூராடம்", "உத்திராடம்", "திருவோணம்", "அவிட்டம்", "சதயம்",
         "பூரட்டாதி", "உத்திரட்டாதி", "ரேவதி"},
        {"Asuvini", "Barani", "Kaarthigai", "Rogini", "Mirugaseeridam", "Thiruvaadhirai",
         "Punarpoosam", "Poosam", "Aayilyam", "Magam", "Pooram", "Uthiram",
         "Astham", "Chithirai", "Suvaathi", "Visaakam", "Anusham", "Kettai",
         "Moolam", "Pooraadam", "Uthiraadam", "Thiruvonam", "Avittam", "Sadhayam",
         "Poorattaathi", "Uthirattaathi", "Revathi"},
    };
    static final String[][] YOGAM = {
        Panchangam.YOGAM,
        {"விஷ்கம்பம்", "பிரீதி", "ஆயுஷ்மான்", "சௌபாக்கியம்", "சோபனம்", "அதிகண்டம்",
         "சுகர்மன்", "திருதி", "சூலம்", "கண்டம்", "விருத்தி", "துருவம்",
         "வியாகாதம்", "ஹர்ஷணம்", "வஜ்ரம்", "சித்தி", "வியதிபாதம்", "வரியான்",
         "பரிகம்", "சிவம்", "சித்தம்", "சாத்தியம்", "சுபம்", "சுக்லம்",
         "பிரம்மம்", "இந்திரன்", "வைதிருதி"},
        {"Vishkambam", "Preethi", "Aayushmaan", "Sowbaakkiyam", "Sobanam", "Adhigandam",
         "Sukarman", "Dhiruthi", "Soolam", "Gandam", "Viruthi", "Dhruvam",
         "Viyaagaatham", "Harshanam", "Vajram", "Sithi", "Viyadhibaatham", "Variyaan",
         "Parigam", "Sivam", "Sitham", "Saathiyam", "Subam", "Suklam",
         "Brahmmam", "Indhiran", "Vaithiruthi"},
    };
    /** 0..6 movable, 7 Kimstughna, 8 Shakuni, 9 Chatushpada, 10 Naga. */
    static final String[][] KARANAM = {
        {"Bava", "Balava", "Kaulava", "Taitula", "Garaja", "Vanija", "Vishti",
         "Kimstughna", "Shakuni", "Chatushpada", "Naga"},
        {"பவம்", "பாலவம்", "கௌலவம்", "தைதுலம்", "கரஜம்", "வணிஜம்", "விஷ்டி",
         "கிம்ஸ்துக்னம்", "சகுனி", "சதுஷ்பாதம்", "நாகம்"},
        {"Bavam", "Balavam", "Kaulavam", "Thaitulam", "Karajam", "Vanijam", "Vishti",
         "Kimstughnam", "Sakuni", "Sathushpadam", "Naagam"},
    };
    /** Gowri period names by canonical English name. */
    static final String[] GOWRI_CANON = {
        "Amirtham", "Uthi", "Laabam", "Dhanam", "Sugam", "Soram", "Rogam", "Visham"};
    static final String[][] GOWRI = {
        GOWRI_CANON,
        {"அமிர்தம்", "உத்தி", "லாபம்", "தனம்", "சுகம்", "சோரம்", "ரோகம்", "விஷம்"},
        GOWRI_CANON,
    };

    static String gowriName(int lang, String canonical) {
        for (int i = 0; i < GOWRI_CANON.length; i++) {
            if (GOWRI_CANON[i].equals(canonical)) return GOWRI[lang][i];
        }
        return canonical;
    }

    // ---- Directions (order: N, NE, E, SE, S, SW, W, NW) ----
    static final String[][] DIRECTIONS = {
        {"North", "North-East", "East", "South-East",
         "South", "South-West", "West", "North-West"},
        {"வடக்கு", "வடகிழக்கு", "கிழக்கு", "தென்கிழக்கு",
         "தெற்கு", "தென்மேற்கு", "மேற்கு", "வடமேற்கு"},
        {"Vadakku", "Vadakizhakku", "Kizhakku", "Thenkizhakku",
         "Therku", "Thenmerku", "Merku", "Vadamerku"},
    };
    static final String[][] DIRECTIONS_SHORT = {
        {"N", "NE", "E", "SE", "S", "SW", "W", "NW"},
        {"வ", "வகி", "கி", "தெகி", "தெ", "தெமே", "மே", "வமே"},
        {"Va", "VaKi", "Ki", "TheKi", "The", "TheMe", "Me", "VaMe"},
    };

    static int directionIndex(String english) {
        for (int i = 0; i < DIRECTIONS[EN].length; i++) {
            if (DIRECTIONS[EN][i].equals(english)) return i;
        }
        return 0;
    }

    static String direction(int lang, String english) {
        return DIRECTIONS[lang][directionIndex(english)];
    }

    /** Parigaram items: 0 jaggery, 1 curd, 2 milk, 3 sesame oil. */
    static final String[][] PARIGARAM = {
        {"Jaggery", "Curd", "Milk", "Sesame oil"},
        {"வெல்லம்", "தயிர்", "பால்", "எள் எண்ணெய்"},
        {"Vellam", "Thayir", "Paal", "Ellu Ennai"},
    };
    /** By weekday 0=Sun..6=Sat, index into PARIGARAM. */
    static final int[] PARIGARAM_BY_WEEKDAY = {0, 1, 2, 2, 3, 0, 1};

    // ---- Festivals / observances ----
    static final String[] FESTIVAL_CODES = {
        "CHRISTMAS", "NEW_YEAR", "REPUBLIC_DAY", "MAY_DAY", "INDEPENDENCE_DAY",
        "TEACHERS_DAY", "GANDHI_JAYANTI", "CHILDRENS_DAY", "EASTER", "GOOD_FRIDAY",
        "RAMZAN", "BAKRID", "MUHARRAM", "ISLAMIC_NEW_YEAR", "MILAD_UN_NABI",
        "TAMIL_NEW_YEAR", "BHOGI", "PONGAL", "MAATTU_PONGAL", "KAANUM_PONGAL",
        "THAI_POOSAM", "AADI_PERUKKU", "GURU_POURNAMI", "AADI_AMAVASAI",
        "VAIKUNTA_EKADASI", "THIRUVATHIRAI", "HANUMAN_JAYANTHI",
        "KARTHIGAI_DEEPAM", "KANDA_SASHTI", "PANGUNI_UTHIRAM", "MAASI_MAGAM",
        "MAHA_SHIVARATRI", "RAMA_NAVAMI", "BUDDHA_POURNAMI", "AVANI_AVITTAM",
        "ONAM", "VINAYAGAR_CHATURTHI_FEST", "KRISHNA_JAYANTHI", "NAVARATRI",
        "SARASWATI_POOJA", "AYUDHA_POOJA", "DEEPAVALI", "MAHAVIR_JAYANTI",
        "PARYUSHANA", "SAMVATSARI", "JAIN_DIWALI", "AKSHAYA_TRITIYA",
        "EKADASI", "PRADOSHAM",
        "POURNAMI", "AMAVASAI", "SASHTI", "CHATHURTHI",
        "SANKATAHARA_CHATURTHI", "ASHTAMI", "NAVAMI", "KIRUTHIGAI", "VISAKAM",
        "POOSAM", "THIRUVONAM",
        "CHANDRA_DARISANAM", "VASTHU_NAAL", "AGNI_START", "AGNI_END",
        "AADI_POORAM", "VARALAKSHMI", "CHITHRA_POURNAMI", "VAIKASI_VISAKAM",
        "AANI_THIRUMANJANAM", "VIJAYADASAMI",
    };
    /** Small picture for chips/detail, like the printed sheet's
     *  festival image. NO animal emoji standing in for a god and no
     *  Christian bride/groom for Hindu marriage (Aravind, v2.3.0):
     *  Vinayagar, monthly Chathurthi (modakam), Murugan days (Vel),
     *  Hanuman, Pradhosham (Nandi+lingam), Panguni Uthiram and
     *  subamuhurtham (Hindu couple) and Maattu Pongal (decorated cow,
     *  the cattle honoured by the festival itself) are hand-drawn in
     *  the cell; these text icons are respectful symbols only.
     *  Parallel to FESTIVAL_CODES. */
    static final String[] FESTIVAL_ICONS = {
        "\uD83C\uDF84", "\uD83C\uDF89", "\uD83C\uDDEE\uD83C\uDDF3",
        "\u270A", "\uD83C\uDDEE\uD83C\uDDF3", "\uD83D\uDCDA",
        "\uD83D\uDE4F", "\uD83E\uDDD2", "\u271D\uFE0F", "\u271D\uFE0F",
        "\u262A\uFE0F", "\u262A\uFE0F", "\u262A\uFE0F", "\u262A\uFE0F", "\u262A\uFE0F",
        "\uD83C\uDF3F", "\uD83D\uDD25", "\uD83C\uDF3E", "\uD83C\uDF3E",
        "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67",
        "\uD83C\uDFFA", "\uD83C\uDF0A", "\uD83D\uDE4F", "\uD83C\uDF11",
        "\uD83D\uDEAA", "\uD83D\uDD31", "\uD83D\uDE4F",
        "\uD83E\uDE94", "\uD83D\uDD31", "\uD83E\uDE94", "\uD83C\uDF15",
        "\uD83D\uDD31", "\uD83C\uDFF9", "\u2638\uFE0F", "\uD83E\uDDF5",
        "\uD83C\uDF3A", "\uD83D\uDD49\uFE0F", "\uD83E\uDE88", "\uD83D\uDD31",
        "\uD83D\uDCDA", "\uD83C\uDFFA", "\uD83C\uDF86",
        "\uD83E\uDEB7", "\uD83D\uDE4F", "\uD83E\uDD32", "\uD83E\uDE94",
        "\uD83E\uDE99", "\uD83D\uDD49\uFE0F",
        "\uD83D\uDD31", "\uD83C\uDF15", "\uD83C\uDF11", "\uD83D\uDD31",
        "\uD83E\uDE94", "\uD83E\uDE94", "\u25A0", "\u25B2", "\u2B50",
        "\uD83D\uDD31", "\uD83C\uDF15", "\u2B50",
        "\uD83C\uDF19", "\uD83C\uDFE0", "\u2600\uFE0F", "\u2600\uFE0F",
        "\uD83C\uDF3A", "\uD83E\uDEB7", "\uD83C\uDF15", "\uD83D\uDD31",
        "\uD83D\uDD31", "\uD83C\uDFF9",
    };
    /** [code index][language] */
    static final String[][] FESTIVALS = {
        {"Christmas", "\u0B95\u0BBF\u0BB1\u0BBF\u0BB8\u0BCD\u0BA4\u0BC1\u0BAE\u0BB8\u0BCD", "Kiristhumas"},
        {"New Year", "\u0B86\u0B99\u0BCD\u0B95\u0BBF\u0BB2\u0BAA\u0BCD \u0BAA\u0BC1\u0BA4\u0BCD\u0BA4\u0BBE\u0BA3\u0BCD\u0B9F\u0BC1", "Aangila Puthandu"},
        {"Republic Day", "\u0B95\u0BC1\u0B9F\u0BBF\u0BAF\u0BB0\u0B9A\u0BC1 \u0BA8\u0BBE\u0BB3\u0BCD", "Kudiyarasu Naal"},
        {"May Day", "\u0BAE\u0BC7 \u0BA8\u0BBE\u0BB3\u0BCD", "May Naal"},
        {"Independence Day", "\u0B9A\u0BC1\u0BA4\u0BA8\u0BCD\u0BA4\u0BBF\u0BB0 \u0BA8\u0BBE\u0BB3\u0BCD", "Suthanthira Naal"},
        {"Teachers Day", "\u0B86\u0B9A\u0BBF\u0BB0\u0BBF\u0BAF\u0BB0\u0BCD \u0BA8\u0BBE\u0BB3\u0BCD", "Aasiriyar Naal"},
        {"Gandhi Jayanti", "\u0B95\u0BBE\u0BA8\u0BCD\u0BA4\u0BBF \u0B9C\u0BC6\u0BAF\u0BA8\u0BCD\u0BA4\u0BBF", "Gandhi Jayanthi"},
        {"Children's Day", "\u0B95\u0BC1\u0BB4\u0BA8\u0BCD\u0BA4\u0BC8\u0B95\u0BB3\u0BCD \u0BA8\u0BBE\u0BB3\u0BCD", "Kuzhanthaigal Naal"},
        {"Easter", "\u0B88\u0BB8\u0BCD\u0B9F\u0BB0\u0BCD", "Easter"},
        {"Good Friday", "\u0BAA\u0BC1\u0BA9\u0BBF\u0BA4 \u0BB5\u0BC6\u0BB3\u0BCD\u0BB3\u0BBF", "Punitha Velli"},
        {"Ramzan (approx)", "\u0BB0\u0BAE\u0BCD\u0B9C\u0BBE\u0BA9\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Ramzan (thoraayam)"},
        {"Bakrid (approx)", "\u0BAA\u0B95\u0BCD\u0BB0\u0BC0\u0BA4\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Bakrid (thoraayam)"},
        {"Muharram (approx)", "\u0BAE\u0BC1\u0B95\u0BB0\u0BAE\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Muharram (thoraayam)"},
        {"Islamic New Year (approx)", "\u0B87\u0BB8\u0BCD\u0BB2\u0BBE\u0BAE\u0BBF\u0BAF\u0BAA\u0BCD \u0BAA\u0BC1\u0BA4\u0BCD\u0BA4\u0BBE\u0BA3\u0BCD\u0B9F\u0BC1 (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Islamiya Puthandu (thoraayam)"},
        {"Milad-un-Nabi (approx)", "\u0BAE\u0BC0\u0BB2\u0BBE\u0BA4\u0BC1 \u0BA8\u0BAA\u0BBF (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Meeladhu Nabi (thoraayam)"},
        {"Tamil New Year", "\u0BA4\u0BAE\u0BBF\u0BB4\u0BCD\u0BAA\u0BCD \u0BAA\u0BC1\u0BA4\u0BCD\u0BA4\u0BBE\u0BA3\u0BCD\u0B9F\u0BC1 (\u0B9A\u0BBF\u0BA4\u0BCD\u0BA4\u0BBF\u0BB0\u0BC8 1)", "Tamil Puthandu"},
        {"Bhogi", "\u0BAA\u0BCB\u0B95\u0BBF", "Bhogi"},
        {"Pongal", "\u0BAA\u0BCA\u0B99\u0BCD\u0B95\u0BB2\u0BCD (\u0BA4\u0BC8 1)", "Pongal"},
        {"Maattu Pongal", "\u0BAE\u0BBE\u0B9F\u0BCD\u0B9F\u0BC1\u0BAA\u0BCD \u0BAA\u0BCA\u0B99\u0BCD\u0B95\u0BB2\u0BCD", "Maattu Pongal"},
        {"Kaanum Pongal", "\u0B95\u0BBE\u0BA3\u0BC1\u0BAE\u0BCD \u0BAA\u0BCA\u0B99\u0BCD\u0B95\u0BB2\u0BCD", "Kaanum Pongal"},
        {"Thai Poosam (approx)", "\u0BA4\u0BC8\u0BAA\u0BCD\u0BAA\u0BC2\u0B9A\u0BAE\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Thai Poosam (thoraayam)"},
        {"Aadi Perukku", "\u0B86\u0B9F\u0BBF\u0BAA\u0BCD \u0BAA\u0BC6\u0BB0\u0BC1\u0B95\u0BCD\u0B95\u0BC1", "Aadi Perukku"},
        {"Guru Pournami (approx)", "\u0B95\u0BC1\u0BB0\u0BC1 \u0BAA\u0BCC\u0BB0\u0BCD\u0BA3\u0BAE\u0BBF (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Guru Pournami (thoraayam)"},
        {"Aadi Amavasai", "\u0B86\u0B9F\u0BBF \u0B85\u0BAE\u0BBE\u0BB5\u0BBE\u0B9A\u0BC8", "Aadi Amavasai"},
        {"Vaikunta Ekadasi", "\u0BB5\u0BC8\u0B95\u0BC1\u0BA3\u0BCD\u0B9F \u0B8F\u0B95\u0BBE\u0BA4\u0B9A\u0BBF", "Vaikunta Ekadasi"},
        {"Thiruvathirai (approx)", "\u0BA4\u0BBF\u0BB0\u0BC1\u0BB5\u0BBE\u0BA4\u0BBF\u0BB0\u0BC8 (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Thiruvathirai (thoraayam)"},
        {"Hanuman Jayanthi (approx)", "\u0B85\u0BA9\u0BC1\u0BAE\u0BA9\u0BCD \u0B9C\u0BC6\u0BAF\u0BA8\u0BCD\u0BA4\u0BBF (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Hanuman Jayanthi (thoraayam)"},
        {"Karthigai Deepam (approx)", "\u0B95\u0BBE\u0BB0\u0BCD\u0BA4\u0BCD\u0BA4\u0BBF\u0B95\u0BC8 \u0BA4\u0BC0\u0BAA\u0BAE\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Karthigai Deepam (thoraayam)"},
        {"Kanda Sashti (approx)", "\u0B95\u0BA8\u0BCD\u0BA4 \u0B9A\u0BB7\u0BCD\u0B9F\u0BBF (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Kanda Sashti (thoraayam)"},
        {"Panguni Uthiram (approx)", "\u0BAA\u0B99\u0BCD\u0B95\u0BC1\u0BA9\u0BBF \u0B89\u0BA4\u0BCD\u0BA4\u0BBF\u0BB0\u0BAE\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Panguni Uthiram (thoraayam)"},
        {"Maasi Magam (approx)", "\u0BAE\u0BBE\u0B9A\u0BBF \u0BAE\u0B95\u0BAE\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Maasi Magam (thoraayam)"},
        {"Maha Shivaratri (approx)", "\u0BAE\u0B95\u0BBE \u0B9A\u0BBF\u0BB5\u0BB0\u0BBE\u0BA4\u0BCD\u0BA4\u0BBF\u0BB0\u0BBF (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Maha Shivaratri (thoraayam)"},
        {"Rama Navami (approx)", "\u0BB0\u0BBE\u0BAE \u0BA8\u0BB5\u0BAE\u0BBF (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Rama Navami (thoraayam)"},
        {"Buddha Pournami (approx)", "\u0BAA\u0BC1\u0BA4\u0BCD\u0BA4 \u0BAA\u0BCC\u0BB0\u0BCD\u0BA3\u0BAE\u0BBF (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Buddha Pournami (thoraayam)"},
        {"Avani Avittam (approx)", "\u0B86\u0BB5\u0BA3\u0BBF \u0B85\u0BB5\u0BBF\u0B9F\u0BCD\u0B9F\u0BAE\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Avani Avittam (thoraayam)"},
        {"Onam (approx)", "\u0B93\u0BA3\u0BAE\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Onam (thoraayam)"},
        {"Vinayagar Chaturthi (approx)", "\u0BB5\u0BBF\u0BA8\u0BBE\u0BAF\u0B95\u0BB0\u0BCD \u0B9A\u0BA4\u0BC1\u0BB0\u0BCD\u0BA4\u0BCD\u0BA4\u0BBF (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Vinayagar Chaturthi (thoraayam)"},
        {"Krishna Jayanthi (approx)", "\u0B95\u0BBF\u0BB0\u0BC1\u0BB7\u0BCD\u0BA3 \u0B9C\u0BC6\u0BAF\u0BA8\u0BCD\u0BA4\u0BBF (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Krishna Jayanthi (thoraayam)"},
        {"Navaratri begins (approx)", "\u0BA8\u0BB5\u0BB0\u0BBE\u0BA4\u0BCD\u0BA4\u0BBF\u0BB0\u0BBF \u0BA4\u0BCA\u0B9F\u0B95\u0BCD\u0B95\u0BAE\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Navaratri thodakkam (thoraayam)"},
        {"Saraswati Pooja (approx)", "\u0B9A\u0BB0\u0BB8\u0BCD\u0BB5\u0BA4\u0BBF \u0BAA\u0BC2\u0B9C\u0BC8 (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Saraswati Poojai (thoraayam)"},
        {"Ayudha Pooja / Vijayadasami (approx)", "\u0B86\u0BAF\u0BC1\u0BA4 \u0BAA\u0BC2\u0B9C\u0BC8 / \u0BB5\u0BBF\u0B9C\u0BAF\u0BA4\u0B9A\u0BAE\u0BBF (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Ayudha Poojai / Vijayadasami (thoraayam)"},
        {"Deepavali (approx)", "\u0BA4\u0BC0\u0BAA\u0BBE\u0BB5\u0BB3\u0BBF (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Deepavali (thoraayam)"},
        {"Mahavir Jayanti (approx)", "\u0BAE\u0B95\u0BBE\u0BB5\u0BC0\u0BB0\u0BB0\u0BCD \u0B9C\u0BC6\u0BAF\u0BA8\u0BCD\u0BA4\u0BBF (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Mahavirar Jayanthi (thoraayam)"},
        {"Paryushana begins (approx)", "\u0BAA\u0BB0\u0BCD\u0BAF\u0BC2\u0B37\u0BA3\u0BAE\u0BCD \u0BA4\u0BCA\u0B9F\u0B95\u0BCD\u0B95\u0BAE\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Paryushanam thodakkam (thoraayam)"},
        {"Samvatsari (approx)", "\u0B9A\u0BAE\u0BCD\u0BB5\u0BA4\u0BCD\u0B9A\u0BB0\u0BBF (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Samvatsari (thoraayam)"},
        {"Jain Diwali / Mahavir Nirvana (approx)", "\u0B9C\u0BC8\u0BA9\u0BCD \u0BA4\u0BC0\u0BAA\u0BBE\u0BB5\u0BB3\u0BBF (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Jain Deepavali (thoraayam)"},
        {"Akshaya Tritiya (approx)", "\u0B85\u0B9F\u0BCD\u0B9A\u0BAF \u0BA4\u0BBF\u0BB0\u0BC1\u0BA4\u0BBF\u0BAF\u0BC8 (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Atchaya Thiruthiyai (thoraayam)"},
        {"Ekadasi", "\u0B8F\u0B95\u0BBE\u0BA4\u0B9A\u0BBF", "Ekadasi"},
        {"Pradosham", "\u0BAA\u0BBF\u0BB0\u0BA4\u0BCB\u0B83\u0BB7\u0BAE\u0BCD", "Pradosham"},
        {"\uD83C\uDF15 Pournami (full moon)", "\uD83C\uDF15 \u0BAA\u0BCC\u0BB0\u0BCD\u0BA3\u0BAE\u0BBF", "\uD83C\uDF15 Pournami"},
        {"\uD83C\uDF11 Amavasai (new moon)", "\uD83C\uDF11 \u0B85\u0BAE\u0BBE\u0BB5\u0BBE\u0B9A\u0BC8", "\uD83C\uDF11 Amavasai"},
        {"Sashti", "\u0B9A\u0BB7\u0BCD\u0B9F\u0BBF", "Sashti"},
        {"Chathurthi", "\u0B9A\u0BA4\u0BC1\u0BB0\u0BCD\u0BA4\u0BCD\u0BA4\u0BBF", "Chathurthi"},
        {"Sankatahara Chaturthi", "\u0B9A\u0B99\u0BCD\u0B95\u0B9F\u0BB9\u0BB0 \u0B9A\u0BA4\u0BC1\u0BB0\u0BCD\u0BA4\u0BCD\u0BA4\u0BBF", "Sangatahara Chaturthi"},
        {"Ashtami", "\u0B85\u0BB7\u0BCD\u0B9F\u0BAE\u0BBF", "Ashtami"},
        {"Navami", "\u0BA8\u0BB5\u0BAE\u0BBF", "Navami"},
        {"Kiruthigai", "\u0B95\u0BBF\u0BB0\u0BC1\u0BA4\u0BCD\u0BA4\u0BBF\u0B95\u0BC8", "Kiruthigai"},
        {"Visakam", "\u0BB5\u0BBF\u0B9A\u0BBE\u0B95\u0BAE\u0BCD", "Visakam"},
        {"Poosam", "\u0BAA\u0BC2\u0B9A\u0BAE\u0BCD", "Poosam"},
        {"Thiruvonam", "\u0BA4\u0BBF\u0BB0\u0BC1\u0BB5\u0BCB\u0BA3\u0BAE\u0BCD", "Thiruvonam"},
        {"Chandra Darisanam (approx)", "\u0B9A\u0BA8\u0BCD\u0BA4\u0BBF\u0BB0 \u0BA4\u0BB0\u0BBF\u0B9A\u0BA9\u0BAE\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Chandra Darisanam (thoraayam)"},
        {"Vasthu Naal (approx)", "\u0BB5\u0BBE\u0BB8\u0BCD\u0BA4\u0BC1 \u0BA8\u0BBE\u0BB3\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Vasthu Naal (thoraayam)"},
        {"Agni Nakshatram begins (approx)", "\u0B85\u0B95\u0BCD\u0BA9\u0BBF \u0BA8\u0B9F\u0BCD\u0B9A\u0BA4\u0BCD\u0BA4\u0BBF\u0BB0\u0BAE\u0BCD \u0BA4\u0BC1\u0BB5\u0B95\u0BCD\u0B95\u0BAE\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Agni Nakshatram thodakkam (thoraayam)"},
        {"Agni Nakshatram ends (approx)", "\u0B85\u0B95\u0BCD\u0BA9\u0BBF \u0BA8\u0B9F\u0BCD\u0B9A\u0BA4\u0BCD\u0BA4\u0BBF\u0BB0\u0BAE\u0BCD \u0BAE\u0BC1\u0B9F\u0BBF\u0BB5\u0BC1 (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Agni Nakshatram mudivu (thoraayam)"},
        {"Aadi Pooram (approx)", "\u0B86\u0B9F\u0BBF\u0BAA\u0BCD \u0BAA\u0BC2\u0BB0\u0BAE\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Aadi Pooram (thoraayam)"},
        {"Varalakshmi Vratham (approx)", "\u0BB5\u0BB0\u0BB2\u0B9F\u0BCD\u0B9A\u0BC1\u0BAE\u0BBF \u0BB5\u0BBF\u0BB0\u0BA4\u0BAE\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Varalakshmi Viratham (thoraayam)"},
        {"Chithra Pournami (approx)", "\u0B9A\u0BBF\u0BA4\u0BCD\u0BA4\u0BBF\u0BB0\u0BC8 \u0BAA\u0BCC\u0BB0\u0BCD\u0BA3\u0BAE\u0BBF (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Chithirai Pournami (thoraayam)"},
        {"Vaikasi Visakam (approx)", "\u0BB5\u0BC8\u0B95\u0BBE\u0B9A\u0BBF \u0BB5\u0BBF\u0B9A\u0BBE\u0B95\u0BAE\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Vaikasi Visakam (thoraayam)"},
        {"Aani Thirumanjanam (approx)", "\u0B86\u0BA9\u0BBF \u0BA4\u0BBF\u0BB0\u0BC1\u0BAE\u0B9E\u0BCD\u0B9A\u0BA9\u0BAE\u0BCD (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Aani Thirumanjanam (thoraayam)"},
        {"Vijayadasami (approx)", "\u0BB5\u0BBF\u0B9C\u0BAF\u0BA4\u0B9A\u0BAE\u0BBF (\u0BA4\u0BCB\u0BB0\u0BBE\u0BAF\u0BAE\u0BBE\u0B95)", "Vijayadasami (thoraayam)"},
    };

    static String festival(int lang, String code) {
        for (int i = 0; i < FESTIVAL_CODES.length; i++) {
            if (FESTIVAL_CODES[i].equals(code)) return FESTIVALS[i][lang];
        }
        return code;
    }

    static String festivalIcon(String code) {
        for (int i = 0; i < FESTIVAL_CODES.length; i++) {
            if (FESTIVAL_CODES[i].equals(code)) return FESTIVAL_ICONS[i];
        }
        return "\u2B50";
    }

    // ---- UI labels, indexed [language] ----
    static final String[] TITLE = {
        "Nalla Neram", "நல்ல நேரம்", "Nalla Neram"};
    /** Morning / afternoon markers for clock times, by language. */
    static final String[][] AM_PM = {
        {"AM", "PM"}, {"மு.ப.", "பி.ப."}, {"Kaalai", "Maalai"}};
    static final String[] LANGUAGE = {"Language", "மொழி", "Mozhi"};
    static final String[] TODAY = {"Today", "இன்று", "Indru"};
    static final String[] IMPORTANT_DAYS = {
        "Important days", "முக்கிய நாட்கள்", "Mukkiya Naatkal"};
    static final String[] PANCHANGAM = {
        "Daily almanac (at Chennai sunrise)",
        "பஞ்சாங்கம் (சென்னை சூரிய உதயத்தில்)",
        "Panchangam (Chennai sooriya udhayathil)"};
    static final String[] THITHI_L = {"Thithi", "திதி", "Thithi"};
    static final String[] NAKSHATRA_L = {"Nakshatram", "நட்சத்திரம்", "Nakshatram"};
    static final String[] YOGAM_L = {"Yogam", "யோகம்", "Yogam"};
    static final String[] KARANAM_L = {"Karanam", "கரணம்", "Karanam"};
    static final String[] PADAM = {"quarter", "பாதம்", "paadham"};
    static final String[] SUNRISE_SUNSET = {
        "Sunrise / Sunset (Chennai)",
        "சூரிய உதயம் / அஸ்தமனம் (சென்னை)",
        "Sooriya Udhayam / Asthamanam (Chennai)"};
    static final String[] NALLA_NERAM_L = {
        "Auspicious times", "நல்ல நேரம்", "Nalla Neram"};
    static final String[] MORNING = {"Morning", "காலை", "Kaalai"};
    static final String[] EVENING = {"Evening", "மாலை", "Maalai"};
    static final String[] GOWRI_L = {
        "Gowri auspicious times (day)", "கௌரி நல்ல நேரம் (பகல்)", "Gowri Nalla Neram (pagal)"};
    static final String[] ABHIJIT = {
        "Abhijit (midday auspicious time)", "அபிஜித் முகூர்த்தம்", "Abhijit Muhurtham"};
    static final String[] NOT_WED = {
        "(traditionally not Wed)", "(புதன்கிழமை தவிர்க்கவும்)", "(Budhan kizhamai thavirkkavum)"};
    static final String[] AVOID = {
        "Avoid for new beginnings",
        "புதிய தொடக்கங்களைத் தவிர்க்கவும்",
        "Pudhiya thodakkangalai thavirkkavum"};
    static final String[] RAHU = {"Rahu kalam", "ராகு காலம்", "Rahu Kalam"};
    static final String[] YAMA = {"Yamagandam", "எமகண்டம்", "Yamagandam"};
    static final String[] KULIGAI = {"Kuligai", "குளிகை", "Kuligai"};
    static final String[] VASTHU = {
        "Vasthu direction for the day", "இன்றைய வாஸ்து திசை", "Indraiya Vasthu Thisai"};
    static final String[] FAVOURABLE = {
        "Favourable direction", "சாதகமான திசை", "Saadhagamaana thisai"};
    static final String[] SOOLAM_L = {
        "Soolam (avoid travel)", "சூலம் (பயணம் தவிர்க்கவும்)", "Soolam (payanam thavirkkavum)"};
    /** %s = soolam direction name. */
    static final String[] PARIGARAM_L = {
        "Parigaram if you must go %s",
        "%s செல்ல வேண்டுமானால் பரிகாரம்",
        "%s sella vendumaanal parigaram"};
    /** %s = parigaram item. */
    static final String[] PARIGARAM_NOTE = {
        "Take a little %s before leaving",
        "புறப்படும் முன் சிறிது %s எடுத்துக் கொள்ளவும்",
        "Purappadum mun siridhu %s eduthu kollavum"};
    static final String[] VASTHU_NOTE = {
        "Traditional soolam reference by weekday. "
                + "East & north are generally kept open/light in vasthu; "
                + "south-west is the heavy/stable corner.",
        "கிழமை அடிப்படையிலான பாரம்பரிய சூலம் குறிப்பு. "
                + "வாஸ்துவில் கிழக்கு, வடக்கு திறந்து இலகுவாகவும், "
                + "தென்மேற்கு கனமான நிலையான மூலையாகவும் கருதப்படுகிறது.",
        "Kizhamai adippadaiyilaana paarambariya soolam kurippu. "
                + "Vasthuvil kizhakku, vadakku thirandhu ilaguvaagavum, "
                + "thenmerku ganamaana nilaiyaana moolaiyaagavum karudhappadugiradhu."};
    static final String[] SUBAMUHURTHAM = {
        "Subamuhurtham (approx)", "சுபமுகூர்த்தம் (தோராயமாக)", "Subamuhurtham (thoraayam)"};
    /** Hindu marriage (kalyanam) for subamuhurtham: the calendar cell
     *  shows a hand-drawn Hindu couple (bride in red/gold saree with
     *  thali, groom in veshti/angavastram, garlands, kalasam) — never
     *  a Christian bride/groom emoji or a heart (Aravind, v2.3.0).
     *  Text boxes/chips use a lamp beside the label. */
    static final String SUBAMUHURTHAM_ICON = "\uD83E\uDE94";
    static final String SUBAMUHURTHAM_CELL_ICON = "\uD83E\uDE94";
    static final String[] KARINAAL_L = {
        "Karinaal", "கரிநாள்", "Karinaal"};
    static final String[] VIRATHA_DAYS = {
        "Fasting days", "விரத நாட்கள்", "Viratha Naatkal"};
    /** Observance span labels (v2.3.1): thithi/nakshatra start and
     *  end when it spans two dates, approximate for Chennai. */
    static final String[] STARTS = {"starts", "தொடக்கம்", "thodakkam"};
    static final String[] ENDS = {"ends", "முடிவு", "mudivu"};
    static final String[] APPROX_CHENNAI = {
        "approx, Chennai", "தோராயமாக, சென்னை", "thoraayam, Chennai"};
    static final String[] SRI = {"Sri", "ஸ்ரீ", "Sri"};
    static final String[] YEAR_WORD = {"year", "வருடம்", "varudam"};
    static final String[] FOOTER = {
        "Daily almanac computed approximately for Chennai sunrise • "
                + "printed calendars may differ by minutes • traditional reference only",
        "பஞ்சாங்கம் சென்னை சூரிய உதயத்திற்கு தோராயமாக கணக்கிடப்பட்டது • "
                + "அச்சிட்ட நாட்காட்டிகளில் சில நிமிடங்கள் வேறுபடலாம் • பாரம்பரிய குறிப்பு மட்டுமே",
        "Panchangam Chennai sooriya udhayathirku thoraayamaaga kanakkidappattadhu • "
                + "achitta naatkaattigalil sila nimidangal verupadalaam • paarambariya kurippu mattume"};


    // ---- Full-screen day detail page (v2.4.0) ----
    static final String[] DAY_DETAILS = {
        "Day details", "நாள் விவரம்", "Naal Vivaram"};
    static final String[] PREV_DAY = {
        "Previous day", "முந்தைய நாள்", "Mundhaiya Naal"};
    static final String[] NEXT_DAY = {
        "Next day", "அடுத்த நாள்", "Adutha Naal"};
    static final String[] OPEN_DAY_DETAILS = {
        "Open full day details", "முழு நாள் விவரம் திறக்கவும்",
        "Muzhu Naal Vivaram Thirakkavum"};
    static final String[] FESTIVALS_L = {
        "Festivals and observances", "பண்டிகைகள் மற்றும் விரதங்கள்",
        "Pandigaigal Mattrum Virathangal"};
    static final String[] VIRATHAM_L = {
        "Fasting (viratham)", "விரதம்", "Viratham"};
    static final String[] NO_SPECIAL = {
        "No special festival or observance this day",
        "இன்று சிறப்பு பண்டிகை அல்லது விரதம் இல்லை",
        "Indru sirappu pandigai alladhu viratham illai"};
    static final String[] SUNRISE_L = {
        "Sunrise (Chennai, approx)", "சூரிய உதயம் (சென்னை, தோராயமாக)",
        "Sooriya Udhayam (Chennai, thoraayam)"};
    static final String[] SUNSET_L = {
        "Sunset (Chennai, approx)", "சூரிய அஸ்தமனம் (சென்னை, தோராயமாக)",
        "Sooriya Asthamanam (Chennai, thoraayam)"};
    static final String[] SPECIAL_MARKERS_L = {
        "Special markers", "சிறப்பு குறிப்புகள்", "Sirappu Kurippugal"};

    /** Traditional fasting note for an observance code, or null when
     *  the day is not traditionally a fasting day. Wording is a
     *  reference note, not an instruction. */
    static String virathamNote(int lang, String code) {
        String[] note = null;
        switch (code) {
            case "EKADASI": case "VAIKUNTA_EKADASI":
                note = new String[]{
                    "Ekadasi fasting day (traditionally observed for Vishnu)",
                    "ஏகாதசி விரத நாள் (பெருமாளுக்காக கடைப்பிடிக்கப்படுவது)",
                    "Ekadasi viratha naal (Perumaalukkaaga kadaippidikkappaduvadhu)"};
                break;
            case "PRADOSHAM":
                note = new String[]{
                    "Pradosham fasting day (traditionally observed for Shiva, evening)",
                    "பிரதோஷ விரத நாள் (சிவனுக்காக, மாலை நேரம்)",
                    "Pradosha viratha naal (Sivanukkaaga, maalai neram)"};
                break;
            case "SASHTI": case "KANDA_SASHTI":
                note = new String[]{
                    "Sashti fasting day (traditionally observed for Murugan)",
                    "சஷ்டி விரத நாள் (முருகனுக்காக கடைப்பிடிக்கப்படுவது)",
                    "Sashti viratha naal (Muruganukkaaga kadaippidikkappaduvadhu)"};
                break;
            case "CHATHURTHI": case "SANKATAHARA_CHATURTHI":
            case "VINAYAGAR_CHATURTHI_FEST":
                note = new String[]{
                    "Chathurthi fasting day (traditionally observed for Vinayagar)",
                    "சதுர்த்தி விரத நாள் (விநாயகருக்காக கடைப்பிடிக்கப்படுவது)",
                    "Chathurthi viratha naal (Vinayagarukkaaga kadaippidikkappaduvadhu)"};
                break;
            case "KIRUTHIGAI":
                note = new String[]{
                    "Kiruthigai fasting day (traditionally observed for Murugan)",
                    "கிருத்திகை விரத நாள் (முருகனுக்காக கடைப்பிடிக்கப்படுவது)",
                    "Kiruthigai viratha naal (Muruganukkaaga kadaippidikkappaduvadhu)"};
                break;
            case "POURNAMI": case "GURU_POURNAMI": case "BUDDHA_POURNAMI":
            case "CHITHRA_POURNAMI": case "KARTHIGAI_DEEPAM":
                note = new String[]{
                    "Pournami fasting day (full moon, traditionally observed)",
                    "பௌர்ணமி விரத நாள் (முழு நிலா நாள்)",
                    "Pournami viratha naal (muzhu nilaa naal)"};
                break;
            case "AMAVASAI": case "AADI_AMAVASAI":
                note = new String[]{
                    "Amavasai day (new moon; traditionally for ancestors)",
                    "அமாவாசை நாள் (முன்னோர்களுக்கான நாள்)",
                    "Amavasai naal (munnorgalukkaana naal)"};
                break;
            case "VISAKAM": case "VAIKASI_VISAKAM":
                note = new String[]{
                    "Visakam fasting day (traditionally observed for Murugan)",
                    "விசாக விரத நாள் (முருகனுக்காக கடைப்பிடிக்கப்படுவது)",
                    "Visaka viratha naal (Muruganukkaaga kadaippidikkappaduvadhu)"};
                break;
            case "POOSAM": case "THAI_POOSAM":
                note = new String[]{
                    "Poosam fasting day (traditionally observed for Murugan)",
                    "பூச விரத நாள் (முருகனுக்காக கடைப்பிடிக்கப்படுவது)",
                    "Poosa viratha naal (Muruganukkaaga kadaippidikkappaduvadhu)"};
                break;
            case "THIRUVONAM": case "ONAM":
                note = new String[]{
                    "Thiruvonam day (traditionally observed for Vishnu)",
                    "திருவோண நாள் (பெருமாளுக்காக கடைப்பிடிக்கப்படுவது)",
                    "Thiruvona naal (Perumaalukkaaga kadaippidikkappaduvadhu)"};
                break;
            case "MAHA_SHIVARATRI":
                note = new String[]{
                    "Maha Shivaratri fasting day (traditionally observed for Shiva, night)",
                    "மகா சிவராத்திரி விரத நாள் (சிவனுக்காக, இரவு நேரம்)",
                    "Maha Shivaratri viratha naal (Sivanukkaaga, iravu neram)"};
                break;
            case "KRISHNA_JAYANTHI": case "RAMA_NAVAMI":
                note = new String[]{
                    "Fasting day (traditionally observed until the festival pooja)",
                    "விரத நாள் (பண்டிகை பூஜை வரை கடைப்பிடிக்கப்படுவது)",
                    "Viratha naal (pandigai poojai varai kadaippidikkappaduvadhu)"};
                break;
            case "VARALAKSHMI":
                note = new String[]{
                    "Varalakshmi vratham day (traditionally observed for Lakshmi)",
                    "வரலட்சுமி விரத நாள் (லட்சுமிக்காக கடைப்பிடிக்கப்படுவது)",
                    "Varalakshmi viratha naal (Lakshmikku kadaippidikkappaduvadhu)"};
                break;
            case "PARYUSHANA": case "SAMVATSARI":
                note = new String[]{
                    "Jain fasting period (Paryushana, traditionally observed)",
                    "சமண விரத காலம் (பர்யூஷணம்)",
                    "Samana viratha kaalam (Paryushanam)"};
                break;
            case "HANUMAN_JAYANTHI":
                note = new String[]{
                    "Hanuman Jayanthi day (traditionally observed for Hanuman)",
                    "அனுமன் ஜெயந்தி நாள் (அனுமனுக்காக கடைப்பிடிக்கப்படுவது)",
                    "Hanuman Jayanthi naal (Hanumanukkaaga kadaippidikkappaduvadhu)"};
                break;
            default:
                return null;
        }
        return note[lang];
    }

    // ---- Settings screen (shown Tamil + English together) ----
    static final String[] SETTINGS = {"Settings", "அமைப்புகள்", "Amaippugal"};
    static final String[] APPEARANCE = {"Appearance", "தோற்றம்", "Thotram"};
    static final String[] THEME_MODE_L = {"Theme", "தீம்", "Theme"};
    static final String[][] THEME_MODES = {
        {"Auto", "தானியங்கி"}, {"Light", "வெளிச்சம்"}, {"Dark", "இருள்"}};
    static final String[] COLOUR_THEME_L = {"Colour theme", "வண்ண தீம்", "Vanna theme"};
    static final String[] TEXT_SIZE_L = {"Text size", "எழுத்து அளவு", "Ezhuthu alavu"};
    static final String[][] TEXT_SIZES = {
        {"Small", "சிறியது"}, {"Medium", "நடுத்தரம்"}, {"Large", "பெரியது"}};
    static final String[] ABOUT = {"About", "பற்றி", "Patri"};
    static final String[] VERSION_L = {"App version", "செயலி பதிப்பு", "Seyali pathippu"};
}
