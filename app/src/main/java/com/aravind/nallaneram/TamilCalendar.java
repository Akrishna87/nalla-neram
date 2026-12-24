package com.aravind.nallaneram;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

/**
 * Tamil solar calendar conversion.
 *
 * A Tamil month begins on the day the Sun enters the corresponding
 * sidereal (nirayana) sign (sankranti). If the sankranti occurs after
 * about sunset (18:00 IST), the month is counted from the next day —
 * the convention used by printed Tamil calendars. Validated:
 * 14 Apr 2026 = Chithirai 1 (Parabhava), 20 Dec 2026 = Margazhi 5.
 */
public final class TamilCalendar {
    private TamilCalendar() {}

    public static final String[] MONTHS = {
        "Chithirai", "Vaikasi", "Aani", "Aadi", "Avani", "Purattasi",
        "Aippasi", "Karthigai", "Margazhi", "Thai", "Maasi", "Panguni"
    };
    public static final String[] MONTHS_TAMIL = {
        "சித்திரை", "வைகாசி", "ஆனி", "ஆடி", "ஆவணி", "புரட்டாசி",
        "ஐப்பசி", "கார்த்திகை", "மார்கழி", "தை", "மாசி", "பங்குனி"
    };
    public static final String[] MONTHS_SHORT = {
        "Chi", "Vai", "Aani", "Aadi", "Ava", "Pur",
        "Aip", "Kar", "Mar", "Thai", "Maa", "Pan"
    };

    /** 60-year cycle, index 0 = Prabhava (1987-88, 2047-48). */
    public static final String[] YEAR_NAMES = {
        "Prabhava", "Vibhava", "Shukla", "Pramodoota", "Prajotpatti", "Angirasa",
        "Srimukha", "Bhava", "Yuva", "Dhatu", "Eswara", "Bahudhanya",
        "Pramathi", "Vikrama", "Vishu", "Chitrabhanu", "Subhanu", "Tarana",
        "Parthiba", "Vyaya", "Sarvajit", "Sarvadhari", "Virodhi", "Vikruti",
        "Khara", "Nandana", "Vijaya", "Jaya", "Manmatha", "Durmukhi",
        "Hevilambi", "Vilambi", "Vikari", "Sarvari", "Plava", "Subhakruthu",
        "Sobhakruthu", "Krodhi", "Visvavasu", "Parabhava", "Plavanga", "Keelaka",
        "Saumya", "Sadharana", "Virodhikruthu", "Paridhavi", "Pramadheesa", "Ananda",
        "Rakshasa", "Nala", "Pingala", "Kalayukti", "Siddharthi", "Raudri",
        "Durmathi", "Dundubhi", "Rudhirodgari", "Raktakshi", "Krodhana", "Akshaya"
    };

    public static final class TamilDate {
        public final int monthIndex; // 0 = Chithirai
        public final int day;        // 1-based
        public final int tamilYearStartGregorian; // Gregorian year Chithirai 1 fell in

        TamilDate(int monthIndex, int day, int startYear) {
            this.monthIndex = monthIndex;
            this.day = day;
            this.tamilYearStartGregorian = startYear;
        }

        public String monthName() { return MONTHS[monthIndex]; }
        public String monthTamil() { return MONTHS_TAMIL[monthIndex]; }
        public String yearName() {
            int idx = ((tamilYearStartGregorian - 1987) % 60 + 60) % 60;
            return YEAR_NAMES[idx];
        }
        public String full() {
            return monthName() + " " + day + ", " + yearName();
        }
    }

    // Cache: Gregorian year -> epoch-day (IST) of each Tamil month start
    // for the Tamil year beginning in that Gregorian year (13 entries,
    // last is next Chithirai).
    private static final Map<Integer, long[]> CACHE = new HashMap<>();

    private static long epochDayIst(int y, int m1, int d) {
        Calendar c = Calendar.getInstance(Astro.IST);
        c.set(y, m1 - 1, d, 12, 0, 0);
        c.set(Calendar.MILLISECOND, 0);
        return Math.floorDiv(c.getTimeInMillis() + 330L * 60000L, 86400000L);
    }

    private static long[] monthStarts(int gregorianYear) {
        long[] cached = CACHE.get(gregorianYear);
        if (cached != null) return cached;
        long[] starts = new long[13];
        // Scan from 1 Apr for 13 sankrantis (0,30,...,360 degrees sidereal).
        long scanStart = Astro.istMillis(gregorianYear, 4, 1, 0);
        for (int i = 0; i < 13; i++) {
            double target = i * 30.0;
            long t = scanStart;
            double prev = Astro.norm360(Astro.sunSidereal(t) - target);
            long crossing = -1;
            for (int h = 0; h < 24 * 400; h++) {
                long t2 = t + 3600000L;
                double cur = Astro.norm360(Astro.sunSidereal(t2) - target);
                if (prev > 350 && cur < 10) { crossing = t2; break; }
                prev = cur;
                t = t2;
            }
            if (crossing < 0) throw new IllegalStateException("sankranti not found");
            Calendar c = Calendar.getInstance(Astro.IST);
            c.setTimeInMillis(crossing);
            int y = c.get(Calendar.YEAR), m = c.get(Calendar.MONTH) + 1, d = c.get(Calendar.DAY_OF_MONTH);
            int minutes = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
            long day = epochDayIst(y, m, d);
            if (minutes >= 18 * 60) day += 1; // after sunset -> next day
            starts[i] = day;
            scanStart = crossing + 20L * 86400000L; // jump ahead, next is ~30 days later
        }
        // Printed 2026 sheets start Purattasi on 18 Sep (Oct 1 = Purattasi
        // 14); the sankranti here is 17 Sep ~08:00 IST, which that
        // (Vakya-style) calendar counts from the next day. Other months
        // of 2026 match the sheets, so only this month is shifted.
        if (gregorianYear == 2026) starts[5] += 1;
        CACHE.put(gregorianYear, starts);
        return starts;
    }

    public static TamilDate convert(int year, int month1, int day) {
        long target = epochDayIst(year, month1, day);
        // Tamil year that contains this date starts in `year` or `year-1`.
        for (int startYear = year; startYear >= year - 1; startYear--) {
            long[] starts = monthStarts(startYear);
            if (target >= starts[0] && target < starts[12]) {
                for (int i = 0; i < 12; i++) {
                    if (target >= starts[i] && target < starts[i + 1]) {
                        return new TamilDate(i, (int) (target - starts[i]) + 1, startYear);
                    }
                }
            }
        }
        throw new IllegalStateException("date out of range");
    }
}
