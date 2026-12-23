package com.aravind.nallaneram;

import java.util.ArrayList;
import java.util.List;

/** Plain-java unit tests. Run via docs in README. */
public class CalendarTest {
    static int failures = 0;

    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS " : "FAIL ") + name);
        if (!ok) failures++;
    }


    static boolean hasTamil(String v) {
        for (char c : v.toCharArray()) if (c >= '\u0B80' && c <= '\u0BFF') return true;
        return false;
    }

    static boolean hasLatin(String v) {
        for (char c : v.replace("%s", "").toCharArray()) {
            if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')) return true;
        }
        return false;
    }

    public static void main(String[] args) {
        // Tamil date conversion known dates
        TamilCalendar.TamilDate d1 = TamilCalendar.convert(2026, 4, 14);
        check("14 Apr 2026 = Chithirai 1", d1.monthIndex == 0 && d1.day == 1);
        check("2026-27 year = Parabhava", d1.yearName().equals("Parabhava"));
        TamilCalendar.TamilDate d2 = TamilCalendar.convert(2026, 12, 20);
        check("20 Dec 2026 = Margazhi 5", d2.monthIndex == 8 && d2.day == 5);
        TamilCalendar.TamilDate d3 = TamilCalendar.convert(2026, 1, 14);
        check("14 Jan 2026 = Thai 1 (Pongal)", d3.monthIndex == 9 && d3.day == 1);
        TamilCalendar.TamilDate d4 = TamilCalendar.convert(2027, 4, 14);
        check("14 Apr 2027 = Chithirai 1 Plavanga",
                d4.monthIndex == 0 && d4.day == 1 && d4.yearName().equals("Plavanga"));

        // Panchangam 20 Dec 2026: Ekadasi, Ashwini (published Chennai)
        Panchangam.Day p = Panchangam.compute(2026, 12, 20);
        check("20 Dec 2026 weekday Sunday", p.weekday == 0);
        check("20 Dec 2026 thithi Ekadasi", p.thithiIndex == 11);
        check("20 Dec 2026 nakshatram Ashwini", p.nakshatraIndex == 1);
        check("20 Dec 2026 Vaikunta Ekadasi festival",
                p.festivals.contains("VAIKUNTA_EKADASI"));
        check("Chennai sunrise ~6:25 Dec", Math.abs(p.sunriseMin - (6 * 60 + 25)) <= 6);

        // Weekday tables
        check("Sunday rahu 4:30-6 PM",
                Panchangam.RAHU_KALAM[0][0] == 16 * 60 + 30 && Panchangam.RAHU_KALAM[0][1] == 18 * 60);
        check("Monday rahu 7:30-9 AM", Panchangam.RAHU_KALAM[1][0] == 7 * 60 + 30);
        check("Soolam Sun=West Mon=East Tue=North Thu=South",
                Panchangam.SOOLAM[0].equals("West") && Panchangam.SOOLAM[1].equals("East")
                        && Panchangam.SOOLAM[2].equals("North") && Panchangam.SOOLAM[4].equals("South"));
        check("Opposite of West is East", Panchangam.opposite("West").equals("East"));

        // Gowri good periods exist and are ordered
        List<String> names = new ArrayList<>();
        List<int[]> g = Panchangam.gowriGoodPeriods(p, names);
        boolean ordered = g.size() >= 2;
        for (int i = 1; i < g.size(); i++) if (g.get(i)[0] < g.get(i - 1)[1]) ordered = false;
        check("Gowri good periods >=2 ordered", ordered);

        // Month continuity: Tamil day increments or rolls to 1
        boolean cont = true;
        TamilCalendar.TamilDate prev = TamilCalendar.convert(2026, 12, 1);
        for (int day = 2; day <= 31; day++) {
            TamilCalendar.TamilDate cur = TamilCalendar.convert(2026, 12, day);
            boolean ok = (cur.monthIndex == prev.monthIndex && cur.day == prev.day + 1)
                    || (cur.day == 1 && cur.monthIndex == prev.monthIndex + 1);
            if (!ok) cont = false;
            prev = cur;
        }
        check("December Tamil dates continuous", cont);

        // Language tables completeness (English / Tamil / Tanglish)
        check("3 languages, codes round-trip",
                Strings.fromCode(Strings.code(Strings.EN)) == Strings.EN
                        && Strings.fromCode(Strings.code(Strings.TA)) == Strings.TA
                        && Strings.fromCode(Strings.code(Strings.TANGLISH)) == Strings.TANGLISH
                        && Strings.fromCode(null) == Strings.EN
                        && Strings.fromCode("xx") == Strings.EN);
        boolean complete = true;
        for (int lang = 0; lang < 3; lang++) {
            complete &= Strings.GREG_MONTHS[lang].length == 12
                    && Strings.GREG_MONTHS_SHORT[lang].length == 12
                    && Strings.WEEKDAYS[lang].length == 7
                    && Strings.WEEKDAYS_SHORT[lang].length == 7
                    && Strings.TAMIL_MONTHS[lang].length == 12
                    && Strings.TAMIL_MONTHS_SHORT[lang].length == 12
                    && Strings.THITHI[lang].length == 15
                    && Strings.NAKSHATRA[lang].length == 27
                    && Strings.YOGAM[lang].length == 27
                    && Strings.KARANAM[lang].length == 11
                    && Strings.GOWRI[lang].length == 8
                    && Strings.DIRECTIONS[lang].length == 8
                    && Strings.DIRECTIONS_SHORT[lang].length == 8
                    && Strings.PARIGARAM[lang].length == 4
                    && Strings.PAKSHA[lang].length == 2;
            String[][] tables = {Strings.GREG_MONTHS[lang], Strings.WEEKDAYS[lang],
                    Strings.TAMIL_MONTHS[lang], Strings.THITHI[lang],
                    Strings.NAKSHATRA[lang], Strings.YOGAM[lang], Strings.KARANAM[lang],
                    Strings.DIRECTIONS[lang]};
            for (String[] table : tables) {
                for (String v : table) if (v == null || v.isEmpty()) complete = false;
            }
            for (String code : Strings.FESTIVAL_CODES) {
                String name = Strings.festival(lang, code);
                if (name == null || name.isEmpty() || name.equals(code)) complete = false;
            }
        }
        complete &= Strings.YEAR_NAMES_TA.length == 60
                && Strings.FESTIVALS.length == Strings.FESTIVAL_CODES.length
                && Strings.PARIGARAM_BY_WEEKDAY.length == 7;
        for (String v : Strings.YEAR_NAMES_TA) if (v == null || v.isEmpty()) complete = false;
        check("Language tables complete in 3 languages", complete);
        check("Tamil Margazhi + Parabhava",
                Strings.TAMIL_MONTHS[Strings.TA][8].equals("மார்கழி")
                        && Strings.yearName(Strings.TA, d2).equals("பராபவ"));
        check("Tanglish Amavasai/Rahu/Vadakku",
                Strings.thithiName(Strings.TANGLISH, 30).equals("Amavasai")
                        && Strings.RAHU[Strings.TANGLISH].equals("Rahu Kalam")
                        && Strings.direction(Strings.TANGLISH, "North").equals("Vadakku")
                        && Strings.direction(Strings.TA, "East").equals("கிழக்கு"));
        check("Thithi names all languages",
                Strings.thithiName(Strings.EN, 11).equals("Ekadasi")
                        && Strings.thithiName(Strings.TA, 15).equals("பௌர்ணமி")
                        && Strings.thithiName(Strings.TA, 30).equals("அமாவாசை")
                        && Strings.paksha(Strings.TANGLISH, 20).equals("Theipirai"));


        // Script purity: Tamil mode = Tamil script only (no Latin letters,
        // %s placeholders excepted); English/Tanglish = no Tamil script.
        // Guards against bilingual/mixed labels creeping back (1.1.1 fix).
        boolean pure = true;
        String[][][] allTables = {
            Strings.GREG_MONTHS, Strings.GREG_MONTHS_SHORT, Strings.WEEKDAYS,
            Strings.WEEKDAYS_SHORT, Strings.TAMIL_MONTHS, Strings.TAMIL_MONTHS_SHORT,
            Strings.THITHI, Strings.NAKSHATRA, Strings.YOGAM, Strings.KARANAM,
            Strings.GOWRI, Strings.DIRECTIONS, Strings.DIRECTIONS_SHORT,
            Strings.PARIGARAM, Strings.PAKSHA, Strings.AM_PM};
        String[][] labels = {Strings.TITLE, Strings.SUBTITLE, Strings.LANGUAGE,
            Strings.TODAY, Strings.IMPORTANT_DAYS, Strings.PANCHANGAM, Strings.THITHI_L,
            Strings.NAKSHATRA_L, Strings.YOGAM_L, Strings.KARANAM_L, Strings.PADAM,
            Strings.SUNRISE_SUNSET, Strings.NALLA_NERAM_L, Strings.MORNING,
            Strings.EVENING, Strings.GOWRI_L, Strings.ABHIJIT, Strings.NOT_WED,
            Strings.AVOID, Strings.RAHU, Strings.YAMA, Strings.KULIGAI, Strings.VASTHU,
            Strings.FAVOURABLE, Strings.SOOLAM_L, Strings.PARIGARAM_L,
            Strings.PARIGARAM_NOTE, Strings.VASTHU_NOTE, Strings.YEAR_WORD,
            Strings.FOOTER, Strings.AMAVASAI};
        for (int lang = 0; lang < 3; lang++) {
            for (String[][] table : allTables) {
                for (String v : table[lang]) {
                    if (lang == Strings.TA ? hasLatin(v) : hasTamil(v)) pure = false;
                }
            }
            for (String[] label : labels) {
                String v = label[lang];
                if (lang == Strings.TA ? hasLatin(v) : hasTamil(v)) pure = false;
            }
            for (String[] fest : Strings.FESTIVALS) {
                String v = fest[lang];
                if (lang == Strings.TA ? hasLatin(v) : hasTamil(v)) pure = false;
            }
        }
        for (String v : Strings.YEAR_NAMES_TA) if (hasLatin(v)) pure = false;
        for (String v : Strings.YEAR_NAMES_TANGLISH) if (hasTamil(v)) pure = false;
        check("Script purity: no mixed Tamil/English labels", pure);
        check("Tanglish year + nakshatra spellings",
                Strings.yearName(Strings.TANGLISH, d2).equals("Paraabava")
                        && Strings.NAKSHATRA[Strings.TANGLISH][0].equals("Asuvini")
                        && Strings.YEAR_NAMES_TANGLISH.length == 60);
        check("Localised clock markers",
                Panchangam.fmtTime(Strings.EN, 7 * 60 + 45).equals("7:45 AM")
                        && Panchangam.fmtTime(Strings.TA, 16 * 60 + 30).equals("4:30 \u0baa\u0bbf.\u0baa.")
                        && Panchangam.fmtTime(Strings.TANGLISH, 16 * 60 + 30).equals("4:30 Maalai")
                        && Panchangam.fmtRange(Strings.TA, Panchangam.RAHU_KALAM[0])
                                .indexOf("PM") < 0);
        check("No bilingual title/section in English mode",
                !hasTamil(Strings.TITLE[Strings.EN])
                        && !hasTamil(Strings.NALLA_NERAM_L[Strings.EN])
                        && Strings.paksha(Strings.EN, 11).equals("Waxing moon"));

        // Wall-calendar markers (v2.0)
        check("Karinaal Margazhi 6/9/11, not 5",
                Panchangam.isKarinaal(TamilCalendar.convert(2026, 12, 21))
                        && !Panchangam.isKarinaal(d2));
        check("Karinaal list has 35 days", Panchangam.KARINAAL.length == 12
                && java.util.Arrays.stream(Panchangam.KARINAAL)
                        .mapToInt(a -> a.length).sum() == 35);
        boolean subaSane = true;
        int subaCount = 0;
        for (int day = 1; day <= 31; day++) {
            Panchangam.Day pd = Panchangam.compute(2026, 12, day);
            if (Panchangam.isSubamuhurtham(pd)) {
                subaCount++;
                if (pd.weekday == 2 || pd.weekday == 6
                        || Panchangam.isKarinaal(pd.tamil)) subaSane = false;
            }
        }
        check("Subamuhurtham Dec 2026 sane count", subaSane && subaCount >= 1 && subaCount <= 10);
        check("Subamuhurtham/Karinaal labels pure",
                Strings.SUBAMUHURTHAM[Strings.TA].contains("சுபமுகூர்த்தம்")
                        && !hasTamil(Strings.SUBAMUHURTHAM[Strings.EN])
                        && !hasLatin(Strings.KARINAAL_L[Strings.TA]));


        // Header fit for every month/language (v2.0.2): enumerate the
        // exact two centred header lines MainActivity builds, 2024-2035.
        // Longest seen: "SEPTEMBER 2024" (14) and Tanglish
        // "Sri Virodhikirudhu \u2022 Karthigai - Margazhi" (41); bounds
        // below are what the fixed 24sp/14sp + manual shrink fit in the
        // full-width band. Weekday Tamil names max 8 chars at fixed 9sp.
        boolean headerFit = true;
        for (int lang = 0; lang < 3; lang++) {
            for (int y = 2024; y <= 2035; y++) {
                for (int m = 1; m <= 12; m++) {
                    java.util.Calendar c = java.util.Calendar.getInstance();
                    c.set(y, m - 1, 1);
                    int dim = c.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
                    TamilCalendar.TamilDate f = TamilCalendar.convert(y, m, 1);
                    TamilCalendar.TamilDate l = TamilCalendar.convert(y, m, dim);
                    String greg = Strings.GREG_MONTHS[lang][m - 1];
                    if (lang != Strings.TA) {
                        greg = greg.toUpperCase(java.util.Locale.ENGLISH);
                    }
                    String line1 = greg + " " + y;
                    String mm1 = Strings.TAMIL_MONTHS[lang][f.monthIndex];
                    String mm2 = Strings.TAMIL_MONTHS[lang][l.monthIndex];
                    String line2 = Strings.SRI[lang] + " "
                            + Strings.yearName(lang, l) + " \u2022 "
                            + (mm1.equals(mm2) ? mm1 : mm1 + " - " + mm2);
                    if (line1.length() > 16 || line2.length() > 44) {
                        headerFit = false;
                        System.out.println("HEADER TOO LONG: " + line1
                                + " | " + line2);
                    }
                }
            }
        }
        check("Header lines fit all months/languages 2024-2035", headerFit);
        boolean weekdayFit = true;
        for (String w : Panchangam.WEEKDAYS_TAMIL) {
            if (w.length() > 8) weekdayFit = false;
        }
        check("Weekday Tamil names fit cell at 9sp", weekdayFit);

        // Festival coverage + cell icons (v2.1.0)
        check("Christmas 25 Dec 2026", Panchangam.compute(2026, 12, 25)
                .festivals.contains("CHRISTMAS"));
        check("Christmas icon is tree", Strings.festivalIcon("CHRISTMAS")
                .equals("\uD83C\uDF84"));
        check("New Year / Republic / Independence / Gandhi / Children",
                Panchangam.compute(2027, 1, 1).festivals.contains("NEW_YEAR")
                && Panchangam.compute(2027, 1, 26).festivals.contains("REPUBLIC_DAY")
                && Panchangam.compute(2026, 8, 15).festivals.contains("INDEPENDENCE_DAY")
                && Panchangam.compute(2026, 10, 2).festivals.contains("GANDHI_JAYANTI")
                && Panchangam.compute(2026, 11, 14).festivals.contains("CHILDRENS_DAY"));
        check("Bhogi day before Pongal 2026 (13 Jan)",
                Panchangam.compute(2026, 1, 13).festivals.contains("BHOGI")
                && Panchangam.compute(2026, 1, 14).festivals.contains("PONGAL"));
        check("Easter 5 Apr 2026, Good Friday 3 Apr 2026",
                Panchangam.compute(2026, 4, 5).festivals.contains("EASTER")
                && Panchangam.compute(2026, 4, 3).festivals.contains("GOOD_FRIDAY"));
        // India approx Islamic dates 2026 (tabular + 1 day):
        // Ramzan 21 Mar, Bakrid 28 May, Muharram 26 Jun.
        check("Ramzan/Bakrid/Muharram 2026 India approx",
                Panchangam.compute(2026, 3, 21).festivals.contains("RAMZAN")
                && Panchangam.compute(2026, 5, 28).festivals.contains("BAKRID")
                && Panchangam.compute(2026, 6, 26).festivals.contains("MUHARRAM"));
        check("Mahavir Jayanti 31 Mar 2026, Paryushana 8 Sep, Samvatsari 15 Sep",
                Panchangam.compute(2026, 3, 31).festivals.contains("MAHAVIR_JAYANTI")
                && Panchangam.compute(2026, 9, 8).festivals.contains("PARYUSHANA")
                && Panchangam.compute(2026, 9, 15).festivals.contains("SAMVATSARI"));
        boolean iconsOk = Strings.FESTIVAL_ICONS.length == Strings.FESTIVAL_CODES.length;
        for (String code : Strings.FESTIVAL_CODES) {
            String icon = Strings.festivalIcon(code);
            if (icon == null || icon.isEmpty()) iconsOk = false;
        }
        check("Every festival code has a cell icon", iconsOk);
        // Exactly one Christmas / Mahavir / Samvatsari per year 2024-2030
        boolean onceOk = true;
        for (int y = 2024; y <= 2030; y++) {
            int xmas = 0, mahavir = 0, samvatsari = 0, ramzan = 0;
            for (int m = 1; m <= 12; m++) {
                java.util.Calendar c = java.util.Calendar.getInstance();
                c.set(y, m - 1, 1);
                int dim = c.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
                for (int dd = 1; dd <= dim; dd++) {
                    Panchangam.Day pd = Panchangam.compute(y, m, dd);
                    if (pd.festivals.contains("CHRISTMAS")) xmas++;
                    if (pd.festivals.contains("MAHAVIR_JAYANTI")) mahavir++;
                    if (pd.festivals.contains("SAMVATSARI")) samvatsari++;
                    if (pd.festivals.contains("RAMZAN")) ramzan++;
                }
            }
            if (xmas != 1 || mahavir > 1 || samvatsari > 1 || ramzan < 1 || ramzan > 2)
                onceOk = false;
        }
        check("Christmas once/yr, Jain days at most once 2024-2030", onceOk);

        System.out.println(failures == 0 ? "ALL TESTS PASSED" : failures + " FAILURES");
        if (failures > 0) System.exit(1);
    }
}
