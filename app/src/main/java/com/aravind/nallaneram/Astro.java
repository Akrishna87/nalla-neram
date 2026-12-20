package com.aravind.nallaneram;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * Approximate astronomical calculations (Meeus low-precision series).
 * Good to a few arc-minutes for the Sun and ~0.3 degree for the Moon,
 * which is enough for a calendar reference app. All times IST,
 * location reference Chennai (13.08 N, 80.27 E).
 */
public final class Astro {
    private Astro() {}

    public static final double CHENNAI_LAT = 13.0827;
    public static final double CHENNAI_LON = 80.2707;
    public static final TimeZone IST = TimeZone.getTimeZone("Asia/Kolkata");

    public static double norm360(double x) {
        x = x % 360.0;
        return x < 0 ? x + 360.0 : x;
    }

    private static double julianDay(long epochMillis) {
        return epochMillis / 86400000.0 + 2440587.5;
    }

    /** Tropical ecliptic longitude of the Sun, degrees. */
    public static double sunLongitude(long epochMillis) {
        double t = (julianDay(epochMillis) - 2451545.0) / 36525.0;
        double l0 = norm360(280.46646 + t * (36000.76983 + 0.0003032 * t));
        double m = 357.52911 + t * (35999.05029 - 0.0001537 * t);
        double mr = Math.toRadians(m);
        double c = (1.914602 - t * (0.004817 + 0.000014 * t)) * Math.sin(mr)
                + (0.019993 - 0.000101 * t) * Math.sin(2 * mr)
                + 0.000289 * Math.sin(3 * mr);
        return norm360(l0 + c);
    }

    /** Tropical ecliptic longitude of the Moon, degrees (main periodic terms). */
    public static double moonLongitude(long epochMillis) {
        double t = (julianDay(epochMillis) - 2451545.0) / 36525.0;
        double lp = norm360(218.3164477 + 481267.88123421 * t);
        double d = norm360(297.8501921 + 445267.1114034 * t);
        double m = norm360(357.5291092 + 35999.0502909 * t);
        double mp = norm360(134.9633964 + 477198.8675055 * t);
        double f = norm360(93.2720950 + 483202.0175233 * t);
        // {D, M, M', F, coefficient in 1e-6 degree}
        int[][] terms = {
            {0,0,1,0,6288774},{2,0,-1,0,1274027},{2,0,0,0,658314},{0,0,2,0,213618},
            {0,1,0,0,-185116},{0,0,0,2,-114332},{2,0,-2,0,58793},{2,-1,-1,0,57066},
            {2,0,1,0,53322},{2,-1,0,0,45758},{0,1,-1,0,-40923},{1,0,0,0,-34720},
            {0,1,1,0,-30383},{2,0,0,-2,15327},{0,0,1,2,-12528},{0,0,1,-2,10980},
            {4,0,-1,0,10675},{0,0,3,0,10034},{4,0,-2,0,8548},{2,1,-1,0,-7888},
            {2,1,0,0,-6766},{1,0,-1,0,-5163},{1,1,0,0,4987},{2,-1,1,0,4036},
            {2,0,2,0,3994},{4,0,0,0,3861},{2,0,-3,0,3665},{0,1,-2,0,-2689},
            {2,0,-1,2,-2602},{2,-1,-2,0,2390},{1,0,1,0,-2348},{2,-2,0,0,2236},
            {0,1,2,0,-2120},{0,2,0,0,-2069},{2,-2,-1,0,2048}
        };
        double sum = 0;
        for (int[] term : terms) {
            double arg = term[0] * d + term[1] * m + term[2] * mp + term[3] * f;
            sum += term[4] * Math.sin(Math.toRadians(arg));
        }
        return norm360(lp + sum / 1000000.0);
    }

    /** Lahiri ayanamsa, degrees (linear approximation). */
    public static double ayanamsa(long epochMillis) {
        double year = 2000.0 + (julianDay(epochMillis) - 2451545.0) / 365.25;
        return 23.85 + (year - 2000.0) * 50.29 / 3600.0;
    }

    public static double sunSidereal(long epochMillis) {
        return norm360(sunLongitude(epochMillis) - ayanamsa(epochMillis));
    }

    public static double moonSidereal(long epochMillis) {
        return norm360(moonLongitude(epochMillis) - ayanamsa(epochMillis));
    }

    /**
     * Approximate sunrise/sunset for Chennai.
     * Returns {sunriseMinutesIST, sunsetMinutesIST} for the given IST date.
     */
    public static int[] sunriseSunset(int year, int month1, int day) {
        Calendar cal = Calendar.getInstance(IST);
        cal.set(year, month1 - 1, day, 12, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        int doy = cal.get(Calendar.DAY_OF_YEAR);
        double lat = Math.toRadians(CHENNAI_LAT);
        // Solar declination and equation of time (NOAA approximation).
        double gamma = 2 * Math.PI / 365.0 * (doy - 1);
        double eqTime = 229.18 * (0.000075 + 0.001868 * Math.cos(gamma)
                - 0.032077 * Math.sin(gamma) - 0.014615 * Math.cos(2 * gamma)
                - 0.040849 * Math.sin(2 * gamma));
        double decl = 0.006918 - 0.399912 * Math.cos(gamma) + 0.070257 * Math.sin(gamma)
                - 0.006758 * Math.cos(2 * gamma) + 0.000907 * Math.sin(2 * gamma)
                - 0.002697 * Math.cos(3 * gamma) + 0.00148 * Math.sin(3 * gamma);
        double cosHa = (Math.cos(Math.toRadians(90.833)) / (Math.cos(lat) * Math.cos(decl)))
                - Math.tan(lat) * Math.tan(decl);
        cosHa = Math.max(-1, Math.min(1, cosHa));
        double haDeg = Math.toDegrees(Math.acos(cosHa));
        // Minutes from midnight UTC, then convert to IST (+330).
        double sunriseUtc = 720 - 4 * (CHENNAI_LON + haDeg) - eqTime;
        double sunsetUtc = 720 - 4 * (CHENNAI_LON - haDeg) - eqTime;
        return new int[]{(int) Math.round(sunriseUtc + 330), (int) Math.round(sunsetUtc + 330)};
    }

    /** Epoch millis for an IST date + minutes from midnight. */
    public static long istMillis(int year, int month1, int day, int minutes) {
        Calendar cal = Calendar.getInstance(IST);
        cal.set(year, month1 - 1, day, minutes / 60, minutes % 60, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }
}
