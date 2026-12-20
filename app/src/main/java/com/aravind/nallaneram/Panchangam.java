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

    /** Soolam (direction to avoid for travel) and parigaram, by weekday. */
    public static final String[] SOOLAM = {
        "West", "East", "North", "North", "South", "West", "East"
    };
    public static final String[] PARIGARAM = {
        "Jaggery (vellam)", "Curd (thayir)", "Milk (paal)", "Milk (paal)",
        "Sesame oil (thailam)", "Jaggery (vellam)", "Curd (thayir)"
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
    static final String[] KARANAM_MOVABLE = {
        "Bava", "Balava", "Kaulava", "Taitula", "Garaja", "Vanija", "Vishti"
    };

    public static final class Day {
        public int year, month1, dayOfMonth, weekday; // weekday 0=Sun
        public TamilCalendar.TamilDate tamil;
        public int sunriseMin, sunsetMin;
        public int thithiIndex;      // 1..30 (16..30 = Krishna paksha)
        public String thithiName, paksha;
        public int nakshatraIndex;   // 1..27
        public int nakshatraPada;    // 1..4
        public String yogamName, karanamName;
        public List<String> festivals = new ArrayList<>();
    }

    public static Day compute(int year, int month1, int dayOfMonth) {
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
        if (d.thithiIndex <= 15) {
            d.paksha = "Shukla paksham (valarpirai)";
            d.thithiName = THITHI[d.thithiIndex - 1];
        } else {
            d.paksha = "Krishna paksham (theipirai)";
            d.thithiName = d.thithiIndex == 30 ? "Amavasai" : THITHI[d.thithiIndex - 16];
        }
        double nakSpan = 360.0 / 27.0;
        d.nakshatraIndex = (int) (moon / nakSpan) + 1;
        d.nakshatraPada = (int) ((moon % nakSpan) / (nakSpan / 4.0)) + 1;
        d.yogamName = YOGAM[(int) (Astro.norm360(sun + moon) / nakSpan) % 27];
        int karanaHalf = (int) (diff / 6.0); // 0..59
        if (karanaHalf == 0) d.karanamName = "Kimstughna";
        else if (karanaHalf >= 57) d.karanamName = new String[]{"Shakuni", "Chatushpada", "Naga"}[karanaHalf - 57];
        else d.karanamName = KARANAM_MOVABLE[(karanaHalf - 1) % 7];

        d.festivals = festivals(d);
        return d;
    }

    /** Festival / special-day detection from Tamil date + thithi (approximate). */
    static List<String> festivals(Day d) {
        List<String> out = new ArrayList<>();
        int tm = d.tamil.monthIndex, td = d.tamil.day, th = d.thithiIndex;
        if (tm == 0 && td == 1) out.add("Tamil New Year (Chithirai 1)");
        if (tm == 9 && td == 1) out.add("Pongal (Thai 1)");
        if (tm == 9 && td == 2) out.add("Maattu Pongal");
        if (tm == 9 && td == 3) out.add("Kaanum Pongal");
        if (tm == 3 && td == 18) out.add("Aadi Perukku");
        if (tm == 8 && th == 11) out.add("Vaikunta Ekadasi");
        if (tm == 7 && th == 15) out.add("Karthigai Deepam (approx)");
        if (tm == 11 && th == 15) out.add("Panguni Uthiram (approx)");
        if (tm == 10 && th == 29) out.add("Maha Shivaratri (approx)");
        if (tm == 4 && th == 4) out.add("Vinayagar Chaturthi (approx)");
        if (tm == 4 && th == 23) out.add("Krishna Jayanthi (approx)");
        if (tm == 5 && th == 1) out.add("Navaratri begins (approx)");
        if (tm == 5 && th == 9) out.add("Saraswati Pooja (approx)");
        if (tm == 5 && th == 10) out.add("Ayudha Pooja / Vijayadasami (approx)");
        if (tm == 6 && th == 29) out.add("Deepavali (approx)");
        if (th == 11 || th == 26) out.add("Ekadasi");
        if (th == 13 || th == 28) out.add("Pradosham");
        if (th == 15) out.add("🌕 Pournami (full moon)");
        if (th == 30) out.add("🌑 Amavasai (new moon)");
        if (th == 6 || th == 21) out.add("Sashti");
        if (th == 4) out.add("Vinayagar Chaturthi");
        if (th == 19) out.add("Sankatahara Chaturthi");
        if (th == 8 || th == 23) out.add("Ashtami");
        if (th == 9 || th == 24) out.add("Navami");
        if (d.nakshatraIndex == 3) out.add("Kiruthigai");
        if (d.nakshatraIndex == 16) out.add("Visakam");
        if (d.nakshatraIndex == 8) out.add("Poosam");
        if (d.nakshatraIndex == 22) out.add("Thiruvonam");
        return out;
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

    public static String fmtTime(int minutes) {
        int h = minutes / 60, m = minutes % 60;
        String ap = h >= 12 ? "PM" : "AM";
        int h12 = h % 12;
        if (h12 == 0) h12 = 12;
        return String.format("%d:%02d %s", h12, m, ap);
    }

    public static String fmtRange(int[] r) {
        return fmtTime(r[0]) + " – " + fmtTime(r[1]);
    }
}
