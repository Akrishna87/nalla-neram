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
        public int yogamIndex;       // 0..26 into YOGAM
        public int karanamIndex;     // 0..6 movable, 7..10 fixed (Strings.KARANAM)
        public String yogamName, karanamName;
        /** Festival/observance codes (see Strings.FESTIVAL_CODES), not display text. */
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
        d.yogamIndex = (int) (Astro.norm360(sun + moon) / nakSpan) % 27;
        d.yogamName = YOGAM[d.yogamIndex];
        int karanaHalf = (int) (diff / 6.0); // 0..59
        if (karanaHalf == 0) { d.karanamIndex = 7; d.karanamName = "Kimstughna"; }
        else if (karanaHalf >= 57) {
            d.karanamIndex = 8 + (karanaHalf - 57);
            d.karanamName = new String[]{"Shakuni", "Chatushpada", "Naga"}[karanaHalf - 57];
        } else {
            d.karanamIndex = (karanaHalf - 1) % 7;
            d.karanamName = KARANAM_MOVABLE[d.karanamIndex];
        }

        d.festivals = festivals(d);
        return d;
    }

    /** Festival / special-day detection from Tamil date + thithi (approximate).
     *  Returns codes; display names per language live in Strings. */
    static List<String> festivals(Day d) {
        List<String> out = new ArrayList<>();
        int tm = d.tamil.monthIndex, td = d.tamil.day, th = d.thithiIndex;
        if (tm == 0 && td == 1) out.add("TAMIL_NEW_YEAR");
        if (tm == 9 && td == 1) out.add("PONGAL");
        if (tm == 9 && td == 2) out.add("MAATTU_PONGAL");
        if (tm == 9 && td == 3) out.add("KAANUM_PONGAL");
        if (tm == 3 && td == 18) out.add("AADI_PERUKKU");
        if (tm == 8 && th == 11) out.add("VAIKUNTA_EKADASI");
        if (tm == 7 && th == 15) out.add("KARTHIGAI_DEEPAM");
        if (tm == 11 && th == 15) out.add("PANGUNI_UTHIRAM");
        if (tm == 10 && th == 29) out.add("MAHA_SHIVARATRI");
        if (tm == 4 && th == 4) out.add("VINAYAGAR_CHATURTHI_FEST");
        if (tm == 4 && th == 23) out.add("KRISHNA_JAYANTHI");
        if (tm == 5 && th == 1) out.add("NAVARATRI");
        if (tm == 5 && th == 9) out.add("SARASWATI_POOJA");
        if (tm == 5 && th == 10) out.add("AYUDHA_POOJA");
        if (tm == 6 && th == 29) out.add("DEEPAVALI");
        if (th == 11 || th == 26) out.add("EKADASI");
        if (th == 13 || th == 28) out.add("PRADOSHAM");
        if (th == 15) out.add("POURNAMI");
        if (th == 30) out.add("AMAVASAI");
        if (th == 6 || th == 21) out.add("SASHTI");
        if (th == 4 && tm != 4) out.add("VINAYAGAR_CHATURTHI");
        if (th == 19) out.add("SANKATAHARA_CHATURTHI");
        if (th == 8 || th == 23) out.add("ASHTAMI");
        if (th == 9 || th == 24) out.add("NAVAMI");
        if (d.nakshatraIndex == 3) out.add("KIRUTHIGAI");
        if (d.nakshatraIndex == 16) out.add("VISAKAM");
        if (d.nakshatraIndex == 8) out.add("POOSAM");
        if (d.nakshatraIndex == 22) out.add("THIRUVONAM");
        return out;
    }

    /** Karinaal: fixed Tamil-month days printed in wall calendars as
     *  unsuitable for new beginnings (commonly printed list, 35 days;
     *  some calendars differ by a day or two). Index = Tamil month. */
    static final int[][] KARINAAL = {
        {6, 15}, {7, 16, 17, 24}, {1, 6}, {2, 10, 20}, {2, 9, 28}, {16, 29},
        {6, 20}, {1, 10, 17}, {6, 9, 11}, {1, 2, 3, 11, 17}, {15, 16, 17}, {6, 15, 19}
    };

    public static boolean isKarinaal(TamilCalendar.TamilDate td) {
        for (int d : KARINAAL[td.monthIndex]) if (d == td.day) return true;
        return false;
    }

    /** Subamuhurtham day (approximate): the five-element screen printed
     *  calendars use in simplified form — favourable weekday (not Tue/Sat),
     *  favourable thithi, one of the 11 marriage nakshatrams, no avoided
     *  yogam, no Vishti karanam, and not a karinaal. Printed calendars
     *  apply further rules, so this is a reference marker only. */
    public static boolean isSubamuhurtham(Day d) {
        if (d.weekday == 2 || d.weekday == 6) return false;
        int th = d.thithiIndex > 15 ? d.thithiIndex - 15 : d.thithiIndex;
        if (!(th == 2 || th == 3 || th == 5 || th == 7 || th == 10 || th == 11 || th == 13))
            return false;
        int[] nak = {4, 5, 10, 12, 13, 15, 17, 19, 21, 22, 27};
        boolean nakOk = false;
        for (int n : nak) if (n == d.nakshatraIndex) nakOk = true;
        if (!nakOk) return false;
        int[] badYogam = {0, 5, 8, 9, 12, 14, 16, 18, 26};
        for (int y : badYogam) if (y == d.yogamIndex) return false;
        if (d.karanamIndex == 6) return false; // Vishti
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
        return String.format("%d:%02d %s", h12, m, ap);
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
        "TAMIL_NEW_YEAR", "PONGAL", "MAATTU_PONGAL", "KAANUM_PONGAL", "AADI_PERUKKU",
        "VAIKUNTA_EKADASI", "KARTHIGAI_DEEPAM", "PANGUNI_UTHIRAM", "MAHA_SHIVARATRI",
        "VINAYAGAR_CHATURTHI_FEST", "KRISHNA_JAYANTHI", "NAVARATRI", "SARASWATI_POOJA",
        "AYUDHA_POOJA", "DEEPAVALI", "EKADASI", "PRADOSHAM", "POURNAMI", "AMAVASAI",
        "SASHTI", "VINAYAGAR_CHATURTHI", "SANKATAHARA_CHATURTHI", "ASHTAMI", "NAVAMI",
        "KIRUTHIGAI", "VISAKAM", "POOSAM", "THIRUVONAM",
    };
    /** [code index][language] */
    static final String[][] FESTIVALS = {
        {"Tamil New Year", "தமிழ்ப் புத்தாண்டு (சித்திரை 1)", "Tamil Puthandu"},
        {"Pongal", "பொங்கல் (தை 1)", "Pongal"},
        {"Maattu Pongal", "மாட்டுப் பொங்கல்", "Maattu Pongal"},
        {"Kaanum Pongal", "காணும் பொங்கல்", "Kaanum Pongal"},
        {"Aadi Perukku", "ஆடிப் பெருக்கு", "Aadi Perukku"},
        {"Vaikunta Ekadasi", "வைகுண்ட ஏகாதசி", "Vaikunta Ekadasi"},
        {"Karthigai Deepam (approx)", "கார்த்திகை தீபம் (தோராயமாக)", "Karthigai Deepam (thoraayam)"},
        {"Panguni Uthiram (approx)", "பங்குனி உத்திரம் (தோராயமாக)", "Panguni Uthiram (thoraayam)"},
        {"Maha Shivaratri (approx)", "மகா சிவராத்திரி (தோராயமாக)", "Maha Shivaratri (thoraayam)"},
        {"Vinayagar Chaturthi (approx)", "விநாயகர் சதுர்த்தி (தோராயமாக)", "Vinayagar Chaturthi (thoraayam)"},
        {"Krishna Jayanthi (approx)", "கிருஷ்ண ஜெயந்தி (தோராயமாக)", "Krishna Jayanthi (thoraayam)"},
        {"Navaratri begins (approx)", "நவராத்திரி தொடக்கம் (தோராயமாக)", "Navaratri thodakkam (thoraayam)"},
        {"Saraswati Pooja (approx)", "சரஸ்வதி பூஜை (தோராயமாக)", "Saraswati Poojai (thoraayam)"},
        {"Ayudha Pooja / Vijayadasami (approx)", "ஆயுத பூஜை / விஜயதசமி (தோராயமாக)", "Ayudha Poojai / Vijayadasami (thoraayam)"},
        {"Deepavali (approx)", "தீபாவளி (தோராயமாக)", "Deepavali (thoraayam)"},
        {"Ekadasi", "ஏகாதசி", "Ekadasi"},
        {"Pradosham", "பிரதோஷம்", "Pradosham"},
        {"🌕 Pournami (full moon)", "🌕 பௌர்ணமி", "🌕 Pournami"},
        {"🌑 Amavasai (new moon)", "🌑 அமாவாசை", "🌑 Amavasai"},
        {"Sashti", "சஷ்டி", "Sashti"},
        {"Vinayagar Chaturthi", "விநாயகர் சதுர்த்தி", "Vinayagar Chaturthi"},
        {"Sankatahara Chaturthi", "சங்கடஹர சதுர்த்தி", "Sangatahara Chaturthi"},
        {"Ashtami", "அஷ்டமி", "Ashtami"},
        {"Navami", "நவமி", "Navami"},
        {"Kiruthigai", "கிருத்திகை", "Kiruthigai"},
        {"Visakam", "விசாகம்", "Visakam"},
        {"Poosam", "பூசம்", "Poosam"},
        {"Thiruvonam", "திருவோணம்", "Thiruvonam"},
    };

    static String festival(int lang, String code) {
        for (int i = 0; i < FESTIVAL_CODES.length; i++) {
            if (FESTIVAL_CODES[i].equals(code)) return FESTIVALS[i][lang];
        }
        return code;
    }

    // ---- UI labels, indexed [language] ----
    static final String[] TITLE = {
        "Nalla Neram", "நல்ல நேரம்", "Nalla Neram"};
    static final String[] SUBTITLE = {
        "English calendar • Tamil dates • daily almanac • vasthu direction",
        "ஆங்கில நாட்காட்டி • தமிழ் தேதி • பஞ்சாங்கம் • வாஸ்து திசை",
        "Aangila naatkaatti • Tamil thedhi • panchangam • vasthu thisai"};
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
    static final String[] KARINAAL_L = {
        "Karinaal", "கரிநாள்", "Karinaal"};
    static final String[] VIRATHA_DAYS = {
        "Fasting days", "விரத நாட்கள்", "Viratha Naatkal"};
    static final String[] SRI = {"Sri", "ஸ்ரீ", "Sri"};
    static final String[] YEAR_WORD = {"year", "வருடம்", "varudam"};
    static final String[] FOOTER = {
        "Daily almanac computed approximately for Chennai sunrise • "
                + "printed calendars may differ by minutes • traditional reference only",
        "பஞ்சாங்கம் சென்னை சூரிய உதயத்திற்கு தோராயமாக கணக்கிடப்பட்டது • "
                + "அச்சிட்ட நாட்காட்டிகளில் சில நிமிடங்கள் வேறுபடலாம் • பாரம்பரிய குறிப்பு மட்டுமே",
        "Panchangam Chennai sooriya udhayathirku thoraayamaaga kanakkidappattadhu • "
                + "achitta naatkaattigalil sila nimidangal verupadalaam • paarambariya kurippu mattume"};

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
