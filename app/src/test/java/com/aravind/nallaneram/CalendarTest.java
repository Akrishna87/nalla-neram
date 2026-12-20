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
                p.festivals.toString().contains("Vaikunta Ekadasi"));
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

        System.out.println(failures == 0 ? "ALL TESTS PASSED" : failures + " FAILURES");
        if (failures > 0) System.exit(1);
    }
}
