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


    static void checkPublished(String code, String dates) {
        String wrong = "";
        for (String date : dates.split(" ")) {
            java.time.LocalDate day = java.time.LocalDate.parse(date);
            String got = "";
            for (java.time.LocalDate d = day.withDayOfYear(1);
                    d.getYear() == day.getYear(); d = d.plusDays(1)) {
                if (Panchangam.compute(d.getYear(), d.getMonthValue(), d.getDayOfMonth())
                        .festivals.contains(code)) got += d;
            }
            if (!got.equals(date)) wrong += " want " + date + " got [" + got + "]";
        }
        check(code + " matches published dates" + wrong, wrong.isEmpty());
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
        String[][] labels = {Strings.TITLE, Strings.LANGUAGE,
            Strings.TODAY, Strings.IMPORTANT_DAYS, Strings.PANCHANGAM, Strings.THITHI_L,
            Strings.NAKSHATRA_L, Strings.YOGAM_L, Strings.KARANAM_L, Strings.PADAM,
            Strings.SUNRISE_SUNSET, Strings.NALLA_NERAM_L, Strings.MORNING,
            Strings.EVENING, Strings.GOWRI_L, Strings.ABHIJIT, Strings.NOT_WED,
            Strings.AVOID, Strings.RAHU, Strings.YAMA, Strings.KULIGAI, Strings.VASTHU,
            Strings.FAVOURABLE, Strings.SOOLAM_L, Strings.PARIGARAM_L,
            Strings.PARIGARAM_NOTE, Strings.VASTHU_NOTE, Strings.YEAR_WORD,
            Strings.FOOTER, Strings.AMAVASAI, Strings.STARTS,
            Strings.ENDS, Strings.APPROX_CHENNAI, Strings.DAY_DETAILS,
            Strings.PREV_DAY, Strings.NEXT_DAY, Strings.OPEN_DAY_DETAILS,
            Strings.FESTIVALS_L, Strings.VIRATHAM_L, Strings.NO_SPECIAL,
            Strings.SUNRISE_L, Strings.SUNSET_L, Strings.SPECIAL_MARKERS_L};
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

        // Printed wall-calendar sheets, Oct-Dec 2026 (mahacalendar):
        // observance days, karinaal days and Tamil month starts.
        int[][][] printed = {
            // {month, day...} per observance, Oct/Nov/Dec
            {{10, 6, 22}, {11, 5, 20}, {12, 4, 20}},   // Ekadasi
            {{10, 8, 23}, {11, 6, 22}, {12, 6, 21}},   // Pradosham
            {{10, 10}, {11, 8}, {12, 8}},              // Amavasai
            {{10, 25}, {11, 24}, {12, 23}},            // Pournami
            {{10, 29}, {11, 27}, {12, 27}},            // Sankatahara Chaturthi
            {{10, 27}, {11, 24}, {12, 21}},            // Kiruthigai
            {{10, 19}, {11, 16}, {12, 13}},            // Thiruvonam
            {{10, 3, 18}, {11, 2, 17}, {12, 1, 17, 31}}, // Ashtami
            {{10, 4, 19}, {11, 3, 18}, {12, 2, 18}},   // Navami
            {{10, 14}, {11, 13}, {12, 13}},            // Chathurthi
        };
        String[] printedCodes = {"EKADASI", "PRADOSHAM", "AMAVASAI", "POURNAMI",
                "SANKATAHARA_CHATURTHI", "KIRUTHIGAI", "THIRUVONAM", "ASHTAMI",
                "NAVAMI", "CHATHURTHI"};
        boolean printedOk = true;
        String printedWhy = "";
        for (int c = 0; c < printedCodes.length; c++) {
            for (int[] row : printed[c]) {
                int m = row[0];
                int dim = new int[]{0, 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31}[m];
                java.util.List<Integer> got = new ArrayList<>();
                for (int dd = 1; dd <= dim; dd++) {
                    if (Panchangam.compute(2026, m, dd).festivals.contains(printedCodes[c])) got.add(dd);
                }
                java.util.List<Integer> want = new ArrayList<>();
                for (int i = 1; i < row.length; i++) want.add(row[i]);
                if (!got.equals(want)) {
                    printedOk = false;
                    printedWhy += " " + printedCodes[c] + " m" + m + " got " + got + " want " + want;
                }
            }
        }
        if (!printedWhy.isEmpty()) System.out.println("printed-sheet diff:" + printedWhy);
        check("Observance days match the printed Oct-Dec 2026 sheets", printedOk);
        int[][] printedKarinaal = {{10, 3, 16, 23}, {11, 6, 17, 23, 26}, {12, 3, 21, 24}};
        boolean kariOk = true;
        for (int[] row : printedKarinaal) {
            int dim = row[0] == 11 ? 30 : 31;
            java.util.List<Integer> got = new ArrayList<>();
            for (int dd = 1; dd <= dim; dd++) {
                if (Panchangam.isKarinaal(TamilCalendar.convert(2026, row[0], dd))) got.add(dd);
            }
            java.util.List<Integer> want = new ArrayList<>();
            for (int i = 1; i < row.length; i++) want.add(row[i]);
            if (!got.equals(want)) kariOk = false;
        }
        check("Karinaal days match the printed Oct-Dec 2026 sheets", kariOk);
        TamilCalendar.TamilDate oct1 = TamilCalendar.convert(2026, 10, 1);
        TamilCalendar.TamilDate oct18 = TamilCalendar.convert(2026, 10, 18);
        check("1 Oct 2026 = Purattasi 14, 18 Oct = Aippasi 1 (printed sheet)",
                oct1.monthIndex == 5 && oct1.day == 14
                && oct18.monthIndex == 6 && oct18.day == 1);
        int[][] printedSuba = {{10, 25, 30}, {11, 1, 11, 13, 15, 16, 20, 29}, {12, 4, 6, 10, 13, 14}};
        boolean subaAll = true;
        int subaExtra = 0;
        for (int[] row : printedSuba) {
            int dim = row[0] == 11 ? 30 : 31;
            java.util.Set<Integer> want = new java.util.HashSet<>();
            for (int i = 1; i < row.length; i++) want.add(row[i]);
            for (int dd = 1; dd <= dim; dd++) {
                boolean got = Panchangam.isSubamuhurtham(Panchangam.compute(2026, row[0], dd));
                if (want.contains(dd) && !got) subaAll = false;
                if (!want.contains(dd) && got) subaExtra++;
            }
        }
        check("Subamuhurtham marks every printed Oct-Dec 2026 day (<= 3 extra)",
                subaAll && subaExtra <= 3);

        // Festival dates checked against an independent ephemeris
        // (v2.4.3): Rama Navami (Chaitra), Shivaratri (midnight),
        // Vinayagar Chaturthi (midday), Onam (one day).
        check("Rama Navami 6 Apr 2025, 26 Mar 2026, 15 Apr 2027, 3 Apr 2028 only",
                Panchangam.compute(2025, 4, 6).festivals.contains("RAMA_NAVAMI")
                && Panchangam.compute(2026, 3, 26).festivals.contains("RAMA_NAVAMI")
                && Panchangam.compute(2027, 4, 15).festivals.contains("RAMA_NAVAMI")
                && Panchangam.compute(2028, 4, 3).festivals.contains("RAMA_NAVAMI")
                && !Panchangam.compute(2026, 4, 25).festivals.contains("RAMA_NAVAMI")
                && !Panchangam.compute(2027, 5, 14).festivals.contains("RAMA_NAVAMI"));
        check("Maha Shivaratri 26 Feb 2025, 15 Feb 2026, 6 Mar 2027",
                Panchangam.compute(2025, 2, 26).festivals.contains("MAHA_SHIVARATRI")
                && Panchangam.compute(2026, 2, 15).festivals.contains("MAHA_SHIVARATRI")
                && Panchangam.compute(2027, 3, 6).festivals.contains("MAHA_SHIVARATRI"));
        check("Vinayagar Chaturthi 14 Sep 2026, Onam once in 2027",
                Panchangam.compute(2026, 9, 14).festivals.contains("VINAYAGAR_CHATURTHI_FEST")
                && !Panchangam.compute(2026, 9, 15).festivals.contains("VINAYAGAR_CHATURTHI_FEST")
                && Panchangam.compute(2027, 9, 12).festivals.contains("ONAM")
                && !Panchangam.compute(2027, 9, 13).festivals.contains("ONAM"));

        // Tamil Pournami must use the real au-vowel sign (U+0BCC), never
        // U+0B8C which is not a Tamil letter (v2.4.8).
        boolean pournamiOk = true;
        for (String code : Strings.FESTIVAL_CODES) {
            for (int L = 0; L < 3; L++) {
                if (Strings.festival(L, code).indexOf('\u0B8C') >= 0) pournamiOk = false;
            }
        }
        check("No stray U+0B8C in any festival name; Tamil Pournami is correct",
                pournamiOk && Strings.festival(Strings.TA, "POURNAMI").contains("\u0BAA\u0BCC\u0BB0\u0BCD\u0BA3\u0BAE\u0BBF"));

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


        // Header fit (v2.2.0): printed-sheet bilingual header in every
        // language mode, enumerated 2024-2035:
        //   DECEMBER \u0b9f\u0bbf\u0b9a\u0bae\u0bcd\u0baa\u0bb0\u0bcd 2026
        //   \u0bb8\u0bcd\u0bb0\u0bc0 \u0baa\u0bb0\u0bbe\u0baa\u0bb5 \u2022 \u0b95\u0bbe\u0bb0\u0bcd\u0ba4\u0bcd\u0ba4\u0bbf\u0b95\u0bc8 - \u0bae\u0bbe\u0bb0\u0bcd\u0b95\u0bb4\u0bbf
        // Longest line 1 is SEPTEMBER + Tamil (25 chars) at fixed 22sp
        // with measured shrink to 12sp; line 2 max ~34 chars at 14sp
        // shrink to 9sp. Bounds below guard both.
        boolean headerFit = true;
        for (int y = 2024; y <= 2035; y++) {
            for (int m = 1; m <= 12; m++) {
                java.util.Calendar c = java.util.Calendar.getInstance();
                c.set(y, m - 1, 1);
                int dim = c.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
                TamilCalendar.TamilDate f = TamilCalendar.convert(y, m, 1);
                TamilCalendar.TamilDate l = TamilCalendar.convert(y, m, dim);
                String line1 = Strings.GREG_MONTHS[Strings.EN][m - 1]
                        .toUpperCase(java.util.Locale.ENGLISH) + " "
                        + Strings.GREG_MONTHS[Strings.TA][m - 1] + " " + y;
                String mm1 = Strings.TAMIL_MONTHS[Strings.TA][f.monthIndex];
                String mm2 = Strings.TAMIL_MONTHS[Strings.TA][l.monthIndex];
                String line2 = Strings.SRI[Strings.TA] + " "
                        + Strings.yearName(Strings.TA, l) + " \u2022 "
                        + (mm1.equals(mm2) ? mm1 : mm1 + " - " + mm2);
                if (line1.length() > 26 || line2.length() > 44) {
                    headerFit = false;
                    System.out.println("HEADER TOO LONG: " + line1 + " | " + line2);
                }
            }
        }
        check("Bilingual header fits all months 2024-2035", headerFit);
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

        // Printed-sheet observances (v2.2.0), 2026 sheet dates
        check("Chandra Darisanam 10 Dec 2026", Panchangam.compute(2026, 12, 10)
                .festivals.contains("CHANDRA_DARISANAM"));
        check("Vasthu Naal 23 Apr / 24 Nov 2026, none in Margazhi",
                Panchangam.compute(2026, 4, 23).festivals.contains("VASTHU_NAAL")
                && Panchangam.compute(2026, 11, 24).festivals.contains("VASTHU_NAAL")
                && !Panchangam.compute(2026, 12, 20).festivals.contains("VASTHU_NAAL"));
        check("Agni Nakshatram 4-28 May 2026 approx",
                Panchangam.compute(2026, 5, 4).festivals.contains("AGNI_START")
                && Panchangam.compute(2026, 5, 28).festivals.contains("AGNI_END"));
        check("Aadi Pooram 14 Aug, Varalakshmi 21 Aug 2026",
                Panchangam.compute(2026, 8, 14).festivals.contains("AADI_POORAM")
                && Panchangam.compute(2026, 8, 21).festivals.contains("VARALAKSHMI"));
        check("Chithra Pournami 1 May, Vaikasi Visakam 30 May 2026",
                Panchangam.compute(2026, 5, 1).festivals.contains("CHITHRA_POURNAMI")
                && Panchangam.compute(2026, 5, 30).festivals.contains("VAIKASI_VISAKAM"));
        check("Navaratri 11 Oct, Saraswati/Ayudha 19 Oct, Vijayadasami 20 Oct 2026",
                Panchangam.compute(2026, 10, 11).festivals.contains("NAVARATRI")
                && Panchangam.compute(2026, 10, 19).festivals.contains("SARASWATI_POOJA")
                && Panchangam.compute(2026, 10, 19).festivals.contains("AYUDHA_POOJA")
                && Panchangam.compute(2026, 10, 20).festivals.contains("VIJAYADASAMI"));
        check("Deepavali 8 Nov, Karthigai Deepam 24 Nov 2026",
                Panchangam.compute(2026, 11, 8).festivals.contains("DEEPAVALI")
                && Panchangam.compute(2026, 11, 24).festivals.contains("KARTHIGAI_DEEPAM"));


        // Monthly Chathurthi vs annual Vinayagar Chaturthi (v2.2.1):
        // Chathurthi every month, Vinayagar Chaturthi once a year.
        boolean chathurthiOk = true;
        for (int y = 2024; y <= 2030; y++) {
            int monthly = 0, annual = 0, sankatahara = 0;
            for (int m = 1; m <= 12; m++) {
                java.util.Calendar c = java.util.Calendar.getInstance();
                c.set(y, m - 1, 1);
                int dim = c.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
                for (int dd = 1; dd <= dim; dd++) {
                    Panchangam.Day pd = Panchangam.compute(y, m, dd);
                    if (pd.festivals.contains("CHATHURTHI")) monthly++;
                    if (pd.festivals.contains("VINAYAGAR_CHATURTHI_FEST")) annual++;
                    if (pd.festivals.contains("SANKATAHARA_CHATURTHI")) sankatahara++;
                    if (pd.festivals.contains("CHATHURTHI")
                            && pd.festivals.contains("VINAYAGAR_CHATURTHI_FEST"))
                        chathurthiOk = false;
                }
            }
            System.out.println("Chathurthi " + y + ": monthly=" + monthly
                    + " annual Vinayagar=" + annual + " sankatahara=" + sankatahara);
            if (monthly < 10 || monthly > 13 || annual != 1
                    || sankatahara < 10 || sankatahara > 13) chathurthiOk = false;
        }
        check("Chathurthi monthly ~12/yr, Vinayagar Chaturthi once/yr 2024-2030",
                chathurthiOk);
        check("Monthly label is Chathurthi, annual is Vinayagar Chaturthi",
                Strings.festival(Strings.EN, "CHATHURTHI").equals("Chathurthi")
                && Strings.festival(Strings.TA, "CHATHURTHI")
                        .equals("\u0B9A\u0BA4\u0BC1\u0BB0\u0BCD\u0BA4\u0BCD\u0BA4\u0BBF")
                && Strings.festival(Strings.EN, "VINAYAGAR_CHATURTHI_FEST")
                        .startsWith("Vinayagar Chaturthi"));
        // Respectful pictures (v2.3.0, Aravind): no animal emoji
        // standing in for a god, Hindu marriage not Christian bride.
        check("Vinayagar/Chathurthi/Visakam chips are symbols, not animals",
                Strings.festivalIcon("VINAYAGAR_CHATURTHI_FEST")
                        .equals("\uD83D\uDD49\uFE0F")
                && Strings.festivalIcon("CHATHURTHI")
                        .equals("\uD83E\uDE94")
                && Strings.festivalIcon("SANKATAHARA_CHATURTHI")
                        .equals("\uD83E\uDE94")
                && Strings.festivalIcon("VISAKAM").equals("\uD83D\uDD31")
                && Strings.festivalIcon("VAIKASI_VISAKAM")
                        .equals("\uD83D\uDD31")
                && Strings.festivalIcon("PRADOSHAM").equals("\uD83D\uDD31")
                && Strings.festivalIcon("MAATTU_PONGAL")
                        .equals("\uD83C\uDF3E")
                && Strings.festivalIcon("KRISHNA_JAYANTHI")
                        .equals("\uD83E\uDE88"));
        int[] banned = {0x1F418, 0x1F42D, 0x1F402, 0x1F99A, 0x1F412,
                0x1F54A, 0x1F9AA, 0x1F95A, 0x1F470, 0x1F935, 0x2665,
                0x1F48D, 0x1F57A};
        boolean respectful = true;
        java.util.List<String> allIcons = new java.util.ArrayList<>(
                java.util.Arrays.asList(Strings.FESTIVAL_ICONS));
        allIcons.add(Strings.SUBAMUHURTHAM_ICON);
        allIcons.add(Strings.SUBAMUHURTHAM_CELL_ICON);
        for (String icon : allIcons) {
            for (int i = 0; i < icon.length();) {
                int cp = icon.codePointAt(i);
                i += Character.charCount(cp);
                for (int b : banned) if (cp == b) respectful = false;
                // Animal emoji blocks must not appear at all.
                if ((cp >= 0x1F400 && cp <= 0x1F43F)
                        || (cp >= 0x1F980 && cp <= 0x1F9AE)) respectful = false;
            }
        }
        check("No animal/bride/groom/heart icon anywhere", respectful);
        check("Subamuhurtham text icon is lamp, cell is drawn Hindu couple",
                Strings.SUBAMUHURTHAM_ICON.equals("\uD83E\uDE94")
                && Strings.SUBAMUHURTHAM_CELL_ICON.equals("\uD83E\uDE94"));

        // Observance labels + spans (v2.3.1, Aravind voice notes):
        // Kiruthigai/Pournami labelled below like Amavasai, and a
        // thithi spanning two dates shows start/end on both dates.
        java.util.List<String> obsCodes = java.util.Arrays.asList(
                Panchangam.OBSERVANCE_CODES);
        check("Important days list includes Kiruthigai/Pournami/all observances",
                obsCodes.containsAll(java.util.Arrays.asList(
                        "AMAVASAI", "POURNAMI", "KIRUTHIGAI", "EKADASI",
                        "PRADOSHAM", "SASHTI", "CHATHURTHI",
                        "SANKATAHARA_CHATURTHI", "ASHTAMI", "NAVAMI",
                        "VISAKAM", "POOSAM", "THIRUVONAM",
                        "CHANDRA_DARISANAM")));
        boolean decObs = true;
        for (String code : Panchangam.OBSERVANCE_CODES) {
            boolean seen = false;
            for (int dd = 1; dd <= 31; dd++) {
                Panchangam.Day pd = Panchangam.compute(2026, 12, dd);
                if (pd.festivals.contains(code)) {
                    seen = true;
                    if (Panchangam.observanceSpan(code, pd) == null) decObs = false;
                }
            }
            if (!seen) decObs = false;
        }
        check("Every observance appears in Dec 2026 with a span", decObs);
        Panchangam.Day ama8 = Panchangam.compute(2026, 12, 8);
        Panchangam.Day ama9 = Panchangam.compute(2026, 12, 9);
        long[] amaSpan8 = Panchangam.observanceSpan("AMAVASAI", ama8);
        long[] amaSpan9 = Panchangam.observanceSpan("AMAVASAI", ama9);
        java.util.Calendar amaStart = java.util.Calendar.getInstance(Astro.IST);
        amaStart.setTimeInMillis(amaSpan8[0]);
        java.util.Calendar amaEnd = java.util.Calendar.getInstance(Astro.IST);
        amaEnd.setTimeInMillis(amaSpan8[1]);
        check("Amavasai on 8 Dec 2026 only (printed sheet), span covers 8-9",
                ama8.festivals.contains("AMAVASAI")
                && !ama9.festivals.contains("AMAVASAI")
                && amaSpan8[0] == amaSpan9[0] && amaSpan8[1] == amaSpan9[1]);
        check("Amavasai span starts 8 Dec, ends 9 Dec 2026 (approx)",
                amaStart.get(java.util.Calendar.DAY_OF_MONTH) == 8
                && amaStart.get(java.util.Calendar.MONTH) == 11
                && amaEnd.get(java.util.Calendar.DAY_OF_MONTH) == 9
                && amaEnd.get(java.util.Calendar.MONTH) == 11
                && amaSpan8[1] > amaSpan8[0]
                && (amaSpan8[1] - amaSpan8[0]) > 18L * 3600000L
                && (amaSpan8[1] - amaSpan8[0]) < 32L * 3600000L);
        Panchangam.Day pournami = Panchangam.compute(2026, 12, 23);
        long[] pourSpan = Panchangam.observanceSpan("POURNAMI", pournami);
        java.util.Calendar pourStart = java.util.Calendar.getInstance(Astro.IST);
        pourStart.setTimeInMillis(pourSpan[0]);
        java.util.Calendar pourEnd = java.util.Calendar.getInstance(Astro.IST);
        pourEnd.setTimeInMillis(pourSpan[1]);
        check("Pournami 23 Dec 2026 labelled (printed sheet), span 23-24 Dec approx",
                pournami.festivals.contains("POURNAMI")
                && pourStart.get(java.util.Calendar.DAY_OF_MONTH) == 23
                && pourEnd.get(java.util.Calendar.DAY_OF_MONTH) == 24);
        Panchangam.Day kiruthigai = Panchangam.compute(2026, 12, 21);
        check("Kiruthigai 21 Dec 2026 labelled with span (printed sheet)",
                kiruthigai.festivals.contains("KIRUTHIGAI")
                && Panchangam.observanceSpan("KIRUTHIGAI", kiruthigai) != null
                && Strings.festival(Strings.EN, "KIRUTHIGAI").equals("Kiruthigai"));
        long[] thiru13 = Panchangam.observanceSpan("THIRUVONAM",
                Panchangam.compute(2026, 12, 13));
        long[] thiru14 = Panchangam.observanceSpan("THIRUVONAM",
                Panchangam.compute(2026, 12, 14));
        check("Thiruvonam 13 Dec 2026 only (printed sheet), one span",
                Panchangam.compute(2026, 12, 13).festivals.contains("THIRUVONAM")
                && !Panchangam.compute(2026, 12, 14).festivals.contains("THIRUVONAM")
                && thiru13[0] == thiru14[0] && thiru13[1] == thiru14[1]);
        check("Poosam 26 Dec 2026 labelled with span",
                Panchangam.compute(2026, 12, 26).festivals.contains("POOSAM")
                && Panchangam.observanceSpan("POOSAM",
                        Panchangam.compute(2026, 12, 26)) != null);
        check("Span labels in 3 languages",
                Strings.STARTS[Strings.EN].equals("starts")
                && Strings.ENDS[Strings.TANGLISH].equals("mudivu")
                && !hasLatin(Strings.APPROX_CHENNAI[Strings.TA]));

        // Two observances in one cell + table order (v2.4.1,
        // Aravind: "cannot see Krithigai and Powrnami details in
        // the date shell. And in the below table"). Dec 2026:
        // Kiruthigai 22 Dec shares the cell with Pradosham and
        // Pournami 24 Dec with Thiruvathirai; both must appear as
        // the cell's secondary line, and the Important days table
        // must start Amavasai, Pournami, Kiruthigai, Ekadasi,
        // Pradosham, Sashti, Chathurthi, Sankatahara.
        check("Important days table order: Amavasai/Pournami/Kiruthigai first",
                java.util.Arrays.equals(
                        java.util.Arrays.copyOf(Panchangam.OBSERVANCE_CODES, 8),
                        new String[]{"AMAVASAI", "POURNAMI", "KIRUTHIGAI",
                                "EKADASI", "PRADOSHAM", "SASHTI",
                                "CHATHURTHI", "SANKATAHARA_CHATURTHI"}));
        Panchangam.Day dec21 = Panchangam.compute(2026, 12, 21);
        Panchangam.Day dec23 = Panchangam.compute(2026, 12, 23);
        Panchangam.Day dec20 = Panchangam.compute(2026, 12, 20);
        Panchangam.Day dec13 = Panchangam.compute(2026, 12, 13);
        check("Kiruthigai 21 Dec 2026 in cell data behind Pradosham",
                dec21.festivals.contains("PRADOSHAM")
                && dec21.festivals.contains("KIRUTHIGAI")
                && Panchangam.cellSecondaryCodes(dec21, "PRADOSHAM")
                        .contains("KIRUTHIGAI"));
        check("Pournami 23 Dec 2026 in cell data",
                dec23.festivals.contains("POURNAMI"));
        check("Ekadasi 20 Dec 2026 secondary behind Vaikunta Ekadasi",
                Panchangam.cellSecondaryCodes(dec20, "VAIKUNTA_EKADASI")
                        .contains("EKADASI"));
        check("Thiruvonam 13 Dec 2026 secondary behind Chathurthi",
                Panchangam.cellSecondaryCodes(dec13, "CHATHURTHI")
                        .contains("THIRUVONAM"));
        // No always-show observance is ever the hidden one: for
        // every day of 2024-2030, each always-show code present is
        // either the primary or in the secondary list.
        boolean neverHidden = true;
        for (int y = 2024; y <= 2030 && neverHidden; y++) {
            for (int m = 1; m <= 12 && neverHidden; m++) {
                int dim = java.time.YearMonth.of(y, m).lengthOfMonth();
                for (int dd = 1; dd <= dim; dd++) {
                    Panchangam.Day pd = Panchangam.compute(y, m, dd);
                    for (String code : Panchangam.CELL_ALWAYS_SHOW_CODES) {
                        if (!pd.festivals.contains(code)) continue;
                        // Simulate the worst primary: some other code.
                        String other = pd.festivals.get(0).equals(code)
                                && pd.festivals.size() > 1
                                ? pd.festivals.get(1) : pd.festivals.get(0);
                        if (!other.equals(code)
                                && !Panchangam.cellSecondaryCodes(pd, other)
                                        .contains(code)) {
                            neverHidden = false;
                        }
                    }
                }
            }
        }
        check("Amavasai/Pournami/Kiruthigai/Ekadasi/Pradosham/Sashti/"
                + "Chathurthi/Sankatahara never hidden in cell 2024-2030",
                neverHidden);


        // Full-screen day detail page data (v2.4.0): thithi, nakshatram,
        // yogam and karanam spans contain Chennai sunrise that day,
        // with sane durations; viratham notes only for fasting days.
        Panchangam.Day day23 = Panchangam.compute(2026, 12, 23);
        long sunrise23 = Astro.istMillis(2026, 12, 23, day23.sunriseMin);
        long[] thSpan = Panchangam.thithiSpan(day23);
        long[] nakSpan = Panchangam.nakshatraSpan(day23);
        long[] yogSpan = Panchangam.yogamSpan(day23);
        long[] karSpan = Panchangam.karanamSpan(day23);
        check("Day page thithi span contains sunrise, 18-32h",
                thSpan != null && thSpan[0] <= sunrise23 && sunrise23 < thSpan[1]
                && (thSpan[1] - thSpan[0]) > 18L * 3600000L
                && (thSpan[1] - thSpan[0]) < 32L * 3600000L);
        check("Day page nakshatram span contains sunrise, 20-30h",
                nakSpan != null && nakSpan[0] <= sunrise23 && sunrise23 < nakSpan[1]
                && (nakSpan[1] - nakSpan[0]) > 20L * 3600000L
                && (nakSpan[1] - nakSpan[0]) < 30L * 3600000L);
        check("Day page yogam span contains sunrise, 17-30h",
                yogSpan != null && yogSpan[0] <= sunrise23 && sunrise23 < yogSpan[1]
                && (yogSpan[1] - yogSpan[0]) > 17L * 3600000L
                && (yogSpan[1] - yogSpan[0]) < 30L * 3600000L);
        check("Day page karanam span contains sunrise, 8-16h",
                karSpan != null && karSpan[0] <= sunrise23 && sunrise23 < karSpan[1]
                && (karSpan[1] - karSpan[0]) > 8L * 3600000L
                && (karSpan[1] - karSpan[0]) < 16L * 3600000L);
        boolean spansYear = true;
        for (int m = 1; m <= 12; m++) {
            for (int dd = 1; dd <= 28; dd += 7) {
                Panchangam.Day pd = Panchangam.compute(2026, m, dd);
                long sr = Astro.istMillis(2026, m, dd, pd.sunriseMin);
                long[][] spans = {Panchangam.thithiSpan(pd),
                        Panchangam.nakshatraSpan(pd), Panchangam.yogamSpan(pd),
                        Panchangam.karanamSpan(pd)};
                for (long[] span : spans) {
                    if (span == null || span[0] > sr || sr >= span[1]) spansYear = false;
                }
            }
        }
        check("Day page spans contain sunrise all year (sampled)", spansYear);
        check("Viratham notes for fasting days, none for Christmas",
                Strings.virathamNote(Strings.EN, "EKADASI") != null
                && Strings.virathamNote(Strings.TA, "PRADOSHAM") != null
                && Strings.virathamNote(Strings.TANGLISH, "KIRUTHIGAI") != null
                && Strings.virathamNote(Strings.EN, "SANKATAHARA_CHATURTHI") != null
                && Strings.virathamNote(Strings.EN, "CHRISTMAS") == null
                && Strings.virathamNote(Strings.EN, "RAMZAN") == null);
        boolean virathamPure = true;
        for (String code : Strings.FESTIVAL_CODES) {
            for (int lang = 0; lang < 3; lang++) {
                String note = Strings.virathamNote(lang, code);
                if (note == null) continue;
                if (lang == Strings.TA ? hasLatin(note) : hasTamil(note))
                    virathamPure = false;
            }
        }
        check("Viratham notes script-pure in 3 languages", virathamPure);
        check("Day page labels in 3 languages",
                Strings.DAY_DETAILS.length == 3
                && !hasLatin(Strings.DAY_DETAILS[Strings.TA])
                && !hasTamil(Strings.DAY_DETAILS[Strings.TANGLISH]));

        // Published dates (v2.5.4, sources in docs/DATA_SOURCES.md): each
        // festival falls on that day and on no other day of the year.
        checkPublished("DEEPAVALI", "2025-10-20 2026-11-08 2027-10-28 2028-10-17 2029-11-05 2030-10-26");
        checkPublished("NAVARATRI", "2025-09-22 2026-10-11 2027-09-30 2028-09-19 2029-10-08");
        checkPublished("AYUDHA_POOJA", "2025-10-01 2026-10-19 2027-10-08");
        checkPublished("VIJAYADASAMI", "2025-10-02 2026-10-20 2027-10-09 2028-09-27 2029-10-16");
        checkPublished("KARTHIGAI_DEEPAM", "2024-12-13 2026-11-24 2027-12-11 2028-12-01 2029-11-20 2030-12-08 2032-11-17");
        checkPublished("THAI_POOSAM", "2025-02-11 2026-02-01 2027-01-22 2028-02-09 2029-01-30 2030-01-20");
        checkPublished("PANGUNI_UTHIRAM", "2025-04-11 2026-04-01 2027-03-22 2028-04-08 2029-03-29 2030-03-20");
        checkPublished("MAASI_MAGAM", "2025-03-12 2026-03-03 2027-02-21 2028-03-10 2029-02-28 2030-02-18");
        checkPublished("KRISHNA_JAYANTHI", "2025-08-16 2026-09-04 2027-08-25 2028-08-13 2029-09-01 2030-08-21");
        checkPublished("BUDDHA_POURNAMI", "2025-05-12 2026-05-01 2027-05-20 2028-05-08 2029-05-27");
        checkPublished("GURU_POURNAMI", "2023-07-03 2024-07-21 2025-07-10");
        checkPublished("AVANI_AVITTAM", "2025-08-09 2026-08-28 2027-08-17 2028-08-05 2029-08-24");
        checkPublished("VARALAKSHMI", "2024-08-16 2025-08-08 2026-08-21 2027-08-13 2028-08-04");
        checkPublished("AKSHAYA_TRITIYA", "2025-04-30 2027-05-09 2028-04-27 2029-05-16 2030-05-05");
        checkPublished("RAMZAN", "2025-03-31 2026-03-21 2027-03-10");
        checkPublished("BAKRID", "2025-06-07 2026-05-28 2027-05-17");
        checkPublished("MILAD_UN_NABI", "2025-09-05 2026-08-26 2027-08-15");

        // Dates before 1970 have negative millis; these used to crash.
        Panchangam.Day old = Panchangam.compute(1955, 6, 15);
        check("Dates before 1970 work", old.tamil.monthIndex == 2
                && Panchangam.thithiSpan(old) != null
                && Panchangam.karanamSpan(old) != null);
        java.util.Locale was = java.util.Locale.getDefault();
        java.util.Locale.setDefault(java.util.Locale.forLanguageTag("ar-EG"));
        check("Clock digits do not follow the phone language",
                Panchangam.fmtTime(Strings.EN, 465).equals("7:45 AM"));
        java.util.Locale.setDefault(was);

        System.out.println(failures == 0 ? "ALL TESTS PASSED" : failures + " FAILURES");
        if (failures > 0) System.exit(1);
    }
}
