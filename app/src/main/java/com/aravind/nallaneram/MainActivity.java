package com.aravind.nallaneram;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Nalla Neram v2.4.0 — traditional Tamil wall-calendar look: blue header
 * band (English + Tamil month, Tamil year name, Tamil months spanned),
 * pastel weekday row, white cells with gold borders, big purple English
 * date (red Sundays/holidays), green Tamil date bottom-right, thithi
 * top-left, festival name and drawn symbols (● Amavasai, ○ Pournami,
 * ■ Ashtami, ▲ Navami, ☀ karinaal; subamuhurtham and Panguni Uthiram
 * show a hand-drawn Hindu marriage couple, never a Christian
 * bride/groom; no animal emoji stands in for a god — Vinayagar,
 * monthly Chathurthi (modakam), Murugan days (Vel), Hanuman,
 * Pradhosham (Nandi before a Shiva lingam) and Maattu Pongal
 * (decorated cow) are hand-drawn figures in code). Tapping a date
 * opens a full-screen day detail page (thithi/nakshatram/yogam/
 * karanam with start-end times, sunrise/sunset, nalla neram, gowri,
 * rahu/yama/kuligai, festivals with drawn figures, viratham,
 * subamuhurtham/karinaal/vasthu); back returns to the same month
 * and selected date, and the summary/detail panel below the sheet
 * remains as before.
 * All artwork is simple shapes/text drawn in code — no copied images.
 * Plain Java, UI in code, offline, zero permissions.
 */
public class MainActivity extends Activity {

    private boolean dark;
    private int lang = Strings.EN;
    private ScrollView scroll;
    private int viewYear, viewMonth1;
    private int selYear, selMonth1, selDay;
    private LinearLayout root;
    private TextView headerMonth, headerYear;
    private GridLayout grid;
    private LinearLayout infoBox, detailBox, summaryBox;

    // Settings (saved on the phone; carried over from v1.2)
    private boolean showSettings;
    private boolean showDayPage;
    private int calendarScrollY;
    private int themeMode;   // 0 = follow system, 1 = light, 2 = dark
    private int accentIdx;
    private int sizeIdx = 1;
    private float textScale = 1f;
    private static final float[] TEXT_SCALES = {0.9f, 1f, 1.15f};
    private static final String[][] THEME_NAMES = {
        {"Kumkum", "குங்குமம்"}, {"Saffron", "காவி"},
        {"Green", "பச்சை"}, {"Indigo", "நீலம்"}};
    private static final String[][] THEME_COLORS = {
        {"#5C141C", "#C0485A", "#E87722"},
        {"#B5560C", "#F0903A", "#F2B01E"},
        {"#1F5D3A", "#4DB37A", "#C9942C"},
        {"#2B3A8C", "#7C8CF0", "#E8A33D"}};

    // Detail-panel palette (adapts to dark mode)
    private int bg, card, text, sub, accent, accent2, chipBg, good, bad, gold;

    // Wall-calendar sheet palette (paper look, same in dark mode)
    private static final int SHEET_BLUE = Color.parseColor("#0B55C4");
    private static final int SHEET_BLUE_DARK = Color.parseColor("#083E8F");
    private static final int CELL_BORDER = Color.parseColor("#E3B93C");
    private static final int DATE_PURPLE = Color.parseColor("#3B0A8F");
    private static final int DATE_RED = Color.parseColor("#D81F26");
    private static final int TAMIL_GREEN = Color.parseColor("#177A2E");
    private static final int SYMBOL_NAVY = Color.parseColor("#1B2A9E");
    private static final int[] DOW_PASTEL = {
        Color.parseColor("#FDE8EC"), Color.parseColor("#F3E8FD"),
        Color.parseColor("#E4F0FE"), Color.parseColor("#E6F7E9"),
        Color.parseColor("#FFF4D6"), Color.parseColor("#FDEBD7"),
        Color.parseColor("#E8F1F8")};
    private static final String[] DOW_EN = {"SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT"};
    /** Festival codes that make the big date red (holidays/major days). */
    /** In cell-label priority order (first match wins the cell). */
    private static final String[] MAJOR = {
        "CHRISTMAS", "PONGAL", "BHOGI", "MAATTU_PONGAL", "KAANUM_PONGAL",
        "TAMIL_NEW_YEAR", "DEEPAVALI", "NEW_YEAR", "REPUBLIC_DAY",
        "INDEPENDENCE_DAY", "GANDHI_JAYANTI", "RAMZAN", "BAKRID", "MUHARRAM",
        "GOOD_FRIDAY", "EASTER", "MAHAVIR_JAYANTI", "PARYUSHANA", "SAMVATSARI",
        "AADI_PERUKKU", "VAIKUNTA_EKADASI", "KARTHIGAI_DEEPAM", "THAI_POOSAM",
        "PANGUNI_UTHIRAM", "MAHA_SHIVARATRI", "VINAYAGAR_CHATURTHI_FEST",
        "KRISHNA_JAYANTHI", "NAVARATRI", "SARASWATI_POOJA", "AYUDHA_POOJA",
        "MAY_DAY", "CHILDRENS_DAY", "TEACHERS_DAY", "ISLAMIC_NEW_YEAR",
        "MILAD_UN_NABI", "JAIN_DIWALI", "AKSHAYA_TRITIYA", "GURU_POURNAMI",
        "AADI_AMAVASAI", "THIRUVATHIRAI", "HANUMAN_JAYANTHI", "KANDA_SASHTI",
        "MAASI_MAGAM", "RAMA_NAVAMI", "BUDDHA_POURNAMI", "AVANI_AVITTAM",
        "ONAM", "AADI_POORAM", "VARALAKSHMI", "CHITHRA_POURNAMI",
        "VAIKASI_VISAKAM", "AANI_THIRUMANJANAM", "VIJAYADASAMI",
        "VASTHU_NAAL", "AGNI_START", "AGNI_END"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        applyPalette();

        Calendar now = Calendar.getInstance(Astro.IST);
        viewYear = selYear = now.get(Calendar.YEAR);
        viewMonth1 = selMonth1 = now.get(Calendar.MONTH) + 1;
        selDay = now.get(Calendar.DAY_OF_MONTH);
        lang = Strings.fromCode(getSharedPreferences("nalla_neram", MODE_PRIVATE)
                .getString("lang", "en"));

        scroll = new ScrollView(this);
        scroll.setBackgroundColor(bg);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(8), dp(10), dp(8), dp(28));
        scroll.addView(root);
        setContentView(scroll);
        buildUi();
    }

    /** Reads saved settings; sets detail-panel colours and text scale.
     *  The wall-calendar sheet itself stays paper-white/blue. */
    private void applyPalette() {
        SharedPreferences sp = getSharedPreferences("nalla_neram", MODE_PRIVATE);
        themeMode = sp.getInt("theme_mode", 0);
        accentIdx = Math.max(0, Math.min(THEME_COLORS.length - 1, sp.getInt("accent", 0)));
        sizeIdx = Math.max(0, Math.min(TEXT_SCALES.length - 1, sp.getInt("text_size", 1)));
        textScale = TEXT_SCALES[sizeIdx];
        boolean sysDark = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        dark = themeMode == 2 || (themeMode == 0 && sysDark);
        if (dark) {
            bg = Color.parseColor("#14161F"); card = Color.parseColor("#222636");
            text = Color.parseColor("#F2EFE6"); sub = Color.parseColor("#B9BDCB");
            chipBg = Color.parseColor("#2E3550");
        } else {
            bg = Color.parseColor("#F4EFE2"); card = Color.WHITE;
            text = Color.parseColor("#2B2118"); sub = Color.parseColor("#6B5B45");
            chipBg = Color.parseColor("#EAF0FE");
        }
        String[] t = THEME_COLORS[accentIdx];
        accent = Color.parseColor(dark ? t[1] : t[0]);
        accent2 = Color.parseColor(t[2]);
        good = Color.parseColor("#2E8B57");
        bad = Color.parseColor("#B23C32");
        gold = Color.parseColor("#B8860B");
    }

    /** (Re)builds every view in the current language, keeping selection. */
    private void buildUi() {
        scroll.setBackgroundColor(bg);
        root.removeAllViews();
        if (showSettings) {
            buildSettings();
            return;
        }
        if (showDayPage) {
            buildDayPage();
            return;
        }
        buildLanguageRow();
        buildCalendarSheet();
        summaryBox = new LinearLayout(this);
        summaryBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(summaryBox);
        root.addView(spacer(12));
        detailBox = new LinearLayout(this);
        detailBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(detailBox);
        TextView foot = tv(Strings.FOOTER[lang], 11, sub);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, dp(16), 0, 0);
        root.addView(foot);
        renderMonth();
        renderDetail();
    }

    private void setLanguage(int newLang) {
        if (newLang == lang) return;
        lang = newLang;
        SharedPreferences.Editor e =
                getSharedPreferences("nalla_neram", MODE_PRIVATE).edit();
        e.putString("lang", Strings.code(lang));
        e.apply();
        int y = scroll.getScrollY();
        buildUi();
        scroll.post(() -> scroll.scrollTo(0, y));
    }

    private void saveInt(String key, int value) {
        getSharedPreferences("nalla_neram", MODE_PRIVATE).edit().putInt(key, value).apply();
        applyPalette();
        int y = scroll.getScrollY();
        buildUi();
        scroll.post(() -> scroll.scrollTo(0, y));
    }

    @Override
    public void onBackPressed() {
        if (showDayPage) {
            showDayPage = false;
            buildUi();
            scroll.post(() -> scroll.scrollTo(0, calendarScrollY));
            return;
        }
        if (showSettings) {
            showSettings = false;
            buildUi();
            scroll.post(() -> scroll.scrollTo(0, 0));
            return;
        }
        super.onBackPressed();
    }

    // ---------- settings ----------
    private String appVersion() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return pi.versionName + " (" + pi.versionCode + ")";
        } catch (Exception e) {
            return "?";
        }
    }

    /** A row of equal-width chips; the picked one is filled with its colour. */
    private View chipRow(String[] labels, int selected, int[] colors,
                         java.util.function.IntConsumer onPick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            boolean on = i == selected;
            TextView b = tv((on ? "✓ " : "") + labels[i], 12, on ? Color.WHITE : text);
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setGravity(Gravity.CENTER);
            b.setPadding(dp(4), dp(10), dp(4), dp(10));
            GradientDrawable g = new GradientDrawable();
            g.setCornerRadius(dp(14));
            int fill = colors != null ? colors[i] : accent;
            g.setColor(on ? fill : chipBg);
            if (!on && colors != null) g.setStroke(dp(2), colors[i]);
            b.setBackground(g);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(dp(3), 0, dp(3), 0);
            row.addView(b, lp);
            b.setOnClickListener(v -> onPick.accept(idx));
        }
        return row;
    }

    private TextView settingLabel(String s) {
        TextView t = tv(s, 13, sub);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(12), 0, dp(6));
        return t;
    }

    private void buildSettings() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        Button back = navBtn("‹");
        back.setTextColor(text);
        back.setOnClickListener(v -> onBackPressed());
        bar.addView(back);
        TextView title = tv(bi(" / ", L -> Strings.SETTINGS[L]), 22, text);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        bar.addView(title);
        root.addView(bar);
        root.addView(spacer(8));

        // Appearance
        LinearLayout ap = cardBox();
        ap.addView(sectionTitle(bi(" / ", L -> Strings.APPEARANCE[L])));
        ap.addView(settingLabel(bi(" / ", L -> Strings.THEME_MODE_L[L])));
        String[] modes = new String[3];
        for (int i = 0; i < 3; i++) {
            final int m = i;
            modes[i] = bi("\n", L -> Strings.THEME_MODES[m][L == Strings.TA ? 1 : 0]);
        }
        ap.addView(chipRow(modes, themeMode, null, i -> saveInt("theme_mode", i)));

        ap.addView(settingLabel(bi(" / ", L -> Strings.COLOUR_THEME_L[L])));
        String[] names = new String[THEME_NAMES.length];
        int[] cols = new int[THEME_NAMES.length];
        for (int i = 0; i < names.length; i++) {
            names[i] = THEME_NAMES[i][1] + "\n" + THEME_NAMES[i][0];
            cols[i] = Color.parseColor(THEME_COLORS[i][dark ? 1 : 0]);
        }
        ap.addView(chipRow(names, accentIdx, cols, i -> saveInt("accent", i)));

        ap.addView(settingLabel(bi(" / ", L -> Strings.TEXT_SIZE_L[L])));
        String[] sizes = new String[3];
        for (int i = 0; i < 3; i++) {
            final int m = i;
            sizes[i] = bi("\n", L -> Strings.TEXT_SIZES[m][L == Strings.TA ? 1 : 0]);
        }
        ap.addView(chipRow(sizes, sizeIdx, null, i -> saveInt("text_size", i)));
        root.addView(ap);
        root.addView(spacer(12));

        // Language
        LinearLayout lg = cardBox();
        lg.addView(sectionTitle(bi(" / ", L -> Strings.LANGUAGE[L])));
        int[] langs = {Strings.TA, Strings.TANGLISH, Strings.EN};
        int sel = lang == Strings.TA ? 0 : lang == Strings.TANGLISH ? 1 : 2;
        lg.addView(chipRow(new String[]{"தமிழ்", "Tanglish", "English"}, sel, null,
                i -> setLanguage(langs[i])));
        root.addView(lg);
        root.addView(spacer(12));

        // About
        LinearLayout ab = cardBox();
        ab.addView(sectionTitle(bi(" / ", L -> Strings.ABOUT[L])));
        ab.addView(kv(bi("\n", L -> Strings.TITLE[L]), ""));
        ab.addView(kv(bi("\n", L -> Strings.VERSION_L[L]), appVersion()));
        root.addView(ab);
    }

    /** மொழி selector: தமிழ் | Tanglish | English, plus Today button. */
    private void buildLanguageRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView label = tv(Strings.LANGUAGE[lang], 13, sub);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setPadding(dp(4), 0, dp(8), 0);
        row.addView(label);
        String[] names = {"தமிழ்", "Tanglish", "English"};
        int[] langs = {Strings.TA, Strings.TANGLISH, Strings.EN};
        for (int i = 0; i < 3; i++) {
            final int target = langs[i];
            TextView b = tv(names[i], 13, target == lang ? Color.WHITE : text);
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setGravity(Gravity.CENTER);
            b.setPadding(dp(12), dp(6), dp(12), dp(6));
            GradientDrawable g = new GradientDrawable();
            g.setCornerRadius(dp(20));
            g.setColor(target == lang ? SHEET_BLUE : chipBg);
            b.setBackground(g);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, dp(6), 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> setLanguage(target));
            row.addView(b);
        }
        View fill = new View(this);
        row.addView(fill, new LinearLayout.LayoutParams(0, 1, 1f));
        TextView today = tv(Strings.TODAY[lang], 13, Color.WHITE);
        today.setTypeface(Typeface.DEFAULT_BOLD);
        today.setGravity(Gravity.CENTER);
        today.setPadding(dp(12), dp(6), dp(12), dp(6));
        GradientDrawable tg = new GradientDrawable();
        tg.setCornerRadius(dp(20));
        tg.setColor(DATE_RED);
        today.setBackground(tg);
        today.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance(Astro.IST);
            viewYear = selYear = now.get(Calendar.YEAR);
            viewMonth1 = selMonth1 = now.get(Calendar.MONTH) + 1;
            selDay = now.get(Calendar.DAY_OF_MONTH);
            renderMonth(); renderDetail();
        });
        row.addView(today);
        TextView gear = tv("⚙", 20, sub);
        gear.setPadding(dp(10), dp(2), dp(2), dp(2));
        gear.setContentDescription("Settings");
        gear.setOnClickListener(v -> {
            showSettings = true;
            buildUi();
            scroll.post(() -> scroll.scrollTo(0, 0));
        });
        row.addView(gear);
        root.addView(row);
        root.addView(spacer(10));
    }

    // ---------- wall-calendar sheet ----------
    private void buildCalendarSheet() {
        LinearLayout sheet = new LinearLayout(this);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable frame = new GradientDrawable();
        frame.setColor(Color.WHITE);
        frame.setStroke(dp(3), SHEET_BLUE_DARK);
        sheet.setBackground(frame);
        sheet.setElevation(dp(3));

        // Blue header band, centred lines only (no side-by-side columns,
        // which clipped on narrow phones in v2.0/v2.0.1):
        //   ‹        DECEMBER 2026        ›
        //        Sri Parabhava \u2022 Karthigai - Margazhi
        // Fixed text sizes (not textScale) + auto-shrink as a safety net:
        // longest line 1 is "SEPTEMBER 2026" / "\u0b9a\u0bc6\u0baa\u0bcd\u0b9f\u0bae\u0bcd\u0baa\u0bb0\u0bcd 2026",
        // longest line 2 ~38 chars, both fit the full band width.
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(2), dp(10), dp(2), dp(10));
        head.setBackgroundColor(SHEET_BLUE);

        Button prev = navBtn("\u2039");
        prev.setOnClickListener(v -> shiftMonth(-1));
        head.addView(prev);

        LinearLayout centre = new LinearLayout(this);
        centre.setOrientation(LinearLayout.VERTICAL);
        centre.setGravity(Gravity.CENTER);
        headerMonth = tv("", 22, Color.WHITE);
        headerMonth.setTextSize(22);
        headerMonth.setTypeface(Typeface.DEFAULT_BOLD);
        headerMonth.setGravity(Gravity.CENTER);
        fitSingleLine(headerMonth, 22, 12);
        centre.addView(headerMonth, matchWrap());
        headerYear = tv("", 14, Color.parseColor("#E3EEFF"));
        headerYear.setTextSize(14);
        headerYear.setTypeface(Typeface.DEFAULT_BOLD);
        headerYear.setGravity(Gravity.CENTER);
        headerYear.setPadding(0, dp(2), 0, 0);
        fitSingleLine(headerYear, 14, 9);
        centre.addView(headerYear, matchWrap());
        head.addView(centre, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button next = navBtn("\u203a");
        next.setOnClickListener(v -> shiftMonth(1));
        head.addView(next);
        sheet.addView(head);

        // Weekday header: SUN ஞாயிறு ... pastel, Sunday red
        LinearLayout dow = new LinearLayout(this);
        dow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 7; i++) {
            LinearLayout c = new LinearLayout(this);
            c.setOrientation(LinearLayout.VERTICAL);
            c.setGravity(Gravity.CENTER);
            c.setPadding(0, dp(4), 0, dp(4));
            GradientDrawable g = new GradientDrawable();
            g.setColor(DOW_PASTEL[i]);
            g.setStroke(1, CELL_BORDER);
            c.setBackground(g);
            int col = i == 0 ? DATE_RED : Color.parseColor("#243B6B");
            // Bounded width + auto-shrink: long Tamil names (செவ்வாய்,
            // வியாழன்) shrink inside their own cell, never clip into
            // the neighbouring day.
            TextView en = tv(DOW_EN[i], 11, col);
            en.setTextSize(11);
            en.setTypeface(Typeface.DEFAULT_BOLD);
            en.setGravity(Gravity.CENTER);
            fitSingleLine(en, 11, 8);
            c.addView(en, matchWrap());
            // Fixed 9sp (ignores textScale): \u0b9a\u0bc6\u0bb5\u0bcd\u0bb5\u0bbe\u0baf\u0bcd / \u0bb5\u0bbf\u0baf\u0bbe\u0bb4\u0ba9\u0bcd
            // fit a ~1/7-width cell at 9sp; auto-shrink to 7sp is backup.
            TextView ta = tv(Panchangam.WEEKDAYS_TAMIL[i], 9, col);
            ta.setTextSize(9);
            ta.setTypeface(Typeface.DEFAULT_BOLD);
            ta.setGravity(Gravity.CENTER);
            ta.setLetterSpacing(-0.04f);
            fitSingleLine(ta, 9, 7);
            c.addView(ta, matchWrap());
            dow.addView(c, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        sheet.addView(dow);

        grid = new GridLayout(this);
        grid.setColumnCount(7);
        sheet.addView(grid);

        // Info strip like the printed sheet's corner boxes:
        // விரத நாட்கள் ... | சுபமுகூர்த்தம் ... கரிநாள் ...
        infoBox = new LinearLayout(this);
        infoBox.setOrientation(LinearLayout.HORIZONTAL);
        infoBox.setBackgroundColor(Color.parseColor("#FFFEF5"));
        sheet.addView(infoBox);

        root.addView(sheet);
        root.addView(spacer(12));
    }

    // ---- swipe left/right to change month (v2.4.7) ----
    private float swipeX0, swipeY0;
    private boolean swipeTracking;

    /** Watches touches without consuming them, so taps and vertical
     *  scrolling work as before. A clear horizontal swipe on the
     *  calendar screen moves to the next (swipe left) or previous
     *  (swipe right) month. Ignored on the day page and Settings. */
    @Override
    public boolean dispatchTouchEvent(android.view.MotionEvent e) {
        if (!showDayPage && !showSettings) {
            switch (e.getActionMasked()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    swipeX0 = e.getRawX();
                    swipeY0 = e.getRawY();
                    swipeTracking = true;
                    break;
                case android.view.MotionEvent.ACTION_UP:
                    if (swipeTracking) {
                        float dx = e.getRawX() - swipeX0;
                        float dy = e.getRawY() - swipeY0;
                        if (Math.abs(dx) > dp(90) && Math.abs(dx) > 2 * Math.abs(dy)) {
                            swipeTracking = false;
                            shiftMonth(dx < 0 ? 1 : -1);
                            android.view.MotionEvent cancel =
                                    android.view.MotionEvent.obtain(e);
                            cancel.setAction(android.view.MotionEvent.ACTION_CANCEL);
                            super.dispatchTouchEvent(cancel); // no tap on the date under the finger
                            cancel.recycle();
                            return true;
                        }
                    }
                    swipeTracking = false;
                    break;
                case android.view.MotionEvent.ACTION_CANCEL:
                    swipeTracking = false;
                    break;
                default:
                    break;
            }
        }
        return super.dispatchTouchEvent(e);
    }

    private void shiftMonth(int delta) {
        viewMonth1 += delta;
        if (viewMonth1 < 1) { viewMonth1 = 12; viewYear--; }
        if (viewMonth1 > 12) { viewMonth1 = 1; viewYear++; }
        renderMonth();
    }

    private void renderMonth() {
        Calendar cal = Calendar.getInstance(Astro.IST);
        cal.set(viewYear, viewMonth1 - 1, 1);
        int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        TamilCalendar.TamilDate first = TamilCalendar.convert(viewYear, viewMonth1, 1);
        TamilCalendar.TamilDate last = TamilCalendar.convert(viewYear, viewMonth1, daysInMonth);

        // Printed-sheet bilingual header in every language mode:
        //   DECEMBER \u0b9f\u0bbf\u0b9a\u0bae\u0bcd\u0baa\u0bb0\u0bcd 2026
        //   \u0bb8\u0bcd\u0bb0\u0bc0 \u0baa\u0bb0\u0bbe\u0baa\u0bb5 \u2022 \u0b95\u0bbe\u0bb0\u0bcd\u0ba4\u0bcd\u0ba4\u0bbf\u0b95\u0bc8 - \u0bae\u0bbe\u0bb0\u0bcd\u0b95\u0bb4\u0bbf
        // Two centred full-width lines + measured shrink: cannot clip
        // (longest line 1 SEPTEMBER + Tamil, verified in tests).
        headerMonth.setText(Strings.GREG_MONTHS[Strings.EN][viewMonth1 - 1]
                .toUpperCase(Locale.ENGLISH) + " "
                + Strings.GREG_MONTHS[Strings.TA][viewMonth1 - 1] + " " + viewYear);
        String m1 = Strings.TAMIL_MONTHS[Strings.TA][first.monthIndex];
        String m2 = Strings.TAMIL_MONTHS[Strings.TA][last.monthIndex];
        headerYear.setText(Strings.SRI[Strings.TA] + " "
                + Strings.yearName(Strings.TA, last)
                + " \u2022 " + (m1.equals(m2) ? m1 : m1 + " - " + m2));
        refit(headerMonth);
        refit(headerYear);

        grid.removeAllViews();
        int firstDow = cal.get(Calendar.DAY_OF_WEEK) - 1; // 0=Sun
        Calendar now = Calendar.getInstance(Astro.IST);
        int todayY = now.get(Calendar.YEAR), todayM = now.get(Calendar.MONTH) + 1,
                todayD = now.get(Calendar.DAY_OF_MONTH);

        Panchangam.Day[] monthDays = new Panchangam.Day[daysInMonth + 1];
        for (int d = 1; d <= daysInMonth; d++) {
            monthDays[d] = Panchangam.compute(viewYear, viewMonth1, d);
        }
        java.util.List<String[]> boxes = cornerBoxes(monthDays, daysInMonth);
        int tailCount = (7 - (firstDow + daysInMonth) % 7) % 7;
        int emptyTotal = firstDow + tailCount;
        int[] boxIdx = {0};
        for (int i = 0; i < firstDow; i++) {
            grid.addView(boxIdx[0] < boxes.size() && boxIdx[0] < emptyTotal
                    ? cornerCell(boxes.get(boxIdx[0]++)) : emptyCell());
        }
        for (int d = 1; d <= daysInMonth; d++) {
            Panchangam.Day pd = monthDays[d];
            boolean isToday = viewYear == todayY && viewMonth1 == todayM && d == todayD;
            boolean isSel = viewYear == selYear && viewMonth1 == selMonth1 && d == selDay;
            final int dayF = d;
            View c = cell(pd, d, isToday, isSel);
            c.setOnClickListener(v -> {
                selYear = viewYear; selMonth1 = viewMonth1; selDay = dayF;
                openDayPage();
            });
            grid.addView(c);
        }
        for (int i = 0; i < tailCount; i++) {
            grid.addView(boxIdx[0] < boxes.size()
                    ? cornerCell(boxes.get(boxIdx[0]++)) : emptyCell());
        }
        // Any corner box that did not fit an empty cell goes to the
        // strip under the grid (printed sheet behaviour when full).
        renderInfoStrip(boxes.subList(boxIdx[0], boxes.size()));
        renderSummary(daysInMonth);
    }

    /** Corner boxes like the printed sheet: viratha days,
     *  subamuhurtham dates, karinaal dates. Each {title, body, color}. */
    private java.util.List<String[]> cornerBoxes(Panchangam.Day[] monthDays,
                                                 int daysInMonth) {
        java.util.List<String[]> boxes = new ArrayList<>();
        StringBuilder viratha = new StringBuilder();
        String[] codes = {"EKADASI", "PRADOSHAM", "SASHTI", "CHATHURTHI",
                "SANKATAHARA_CHATURTHI", "CHANDRA_DARISANAM"};
        for (String code : codes) {
            StringBuilder dates = new StringBuilder();
            for (int d = 1; d <= daysInMonth; d++) {
                if (monthDays[d].festivals.contains(code)) {
                    if (dates.length() > 0) dates.append(", ");
                    dates.append(d);
                }
            }
            if (dates.length() > 0) {
                if (viratha.length() > 0) viratha.append("\n");
                viratha.append(dates).append(" ").append(shortFestival(code));
            }
        }
        boxes.add(new String[]{Strings.VIRATHA_DAYS[lang],
                viratha.length() == 0 ? "\u2014" : viratha.toString(),
                String.valueOf(DATE_RED)});
        StringBuilder suba = new StringBuilder();
        StringBuilder kari = new StringBuilder();
        for (int d = 1; d <= daysInMonth; d++) {
            if (Panchangam.isSubamuhurtham(monthDays[d])) {
                if (suba.length() > 0) suba.append(", ");
                suba.append(d);
            }
            if (Panchangam.isKarinaal(monthDays[d].tamil)) {
                if (kari.length() > 0) kari.append(", ");
                kari.append(d);
            }
        }
        boxes.add(new String[]{Strings.SUBAMUHURTHAM_ICON + " "
                + Strings.SUBAMUHURTHAM[lang],
                suba.length() == 0 ? "\u2014" : suba.toString(),
                String.valueOf(Color.parseColor("#C2185B"))});
        boxes.add(new String[]{"\u2600 " + Strings.KARINAAL_L[lang],
                kari.length() == 0 ? "\u2014" : kari.toString(),
                String.valueOf(Color.parseColor("#8A5A00"))});
        return boxes;
    }

    /** Leftover corner boxes under the grid, when empty cells ran out. */
    private void renderInfoStrip(java.util.List<String[]> leftover) {
        infoBox.removeAllViews();
        for (String[] b : leftover) {
            infoBox.addView(infoColumn(b[0], b[1], Integer.parseInt(b[2])));
        }
    }

    /** A corner box filling an empty grid cell, printed-sheet style. */
    private View cornerCell(String[] box) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(3), dp(3), dp(3), dp(2));
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = cellWidth();
        lp.height = dp(96);
        c.setLayoutParams(lp);
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.parseColor("#FFFEF5"));
        g.setStroke(1, CELL_BORDER);
        c.setBackground(g);
        TextView t = tv(box[0], 8, Integer.parseInt(box[2]));
        t.setTextSize(8);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setMaxLines(2);
        c.addView(t);
        TextView b = tv(box[1], 8, Color.parseColor("#333333"));
        b.setIncludeFontPadding(false);
        // Long lists (fasting days) shrink to fit the cell instead of
        // being cut off at the bottom (v2.4.4).
        b.setAutoSizeTextTypeUniformWithConfiguration(5, 9, 1,
                TypedValue.COMPLEX_UNIT_SP);
        c.addView(b, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return c;
    }

    private View infoColumn(String title, String body, int titleColor) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(8), dp(6), dp(8), dp(8));
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.parseColor("#FFFEF5"));
        g.setStroke(1, CELL_BORDER);
        c.setBackground(g);
        TextView t = tv(title, 11, titleColor);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        c.addView(t);
        TextView b = tv(body, 11, Color.parseColor("#333333"));
        c.addView(b);
        c.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        return c;
    }

    /** Festival name without "(approx)" / emoji, for small cell text. */
    private String shortFestival(String code) {
        String s = Strings.festival(lang, code);
        s = s.replace("🌕 ", "").replace("🌑 ", "");
        int cut = s.indexOf(" (");
        if (cut > 0) s = s.substring(0, cut);
        return s;
    }

    private boolean isMajor(Panchangam.Day pd) {
        for (String code : MAJOR) if (pd.festivals.contains(code)) return true;
        return false;
    }

    /** Best festival code for a cell: major festival, else observance. */
    private String cellFestivalCode(Panchangam.Day pd) {
        for (String code : MAJOR) {
            if (pd.festivals.contains(code)) return code;
        }
        String[] order = {"AMAVASAI", "POURNAMI", "CHANDRA_DARISANAM",
                "EKADASI", "PRADOSHAM", "SANKATAHARA_CHATURTHI", "SASHTI",
                "CHATHURTHI", "ASHTAMI", "NAVAMI", "KIRUTHIGAI",
                "VISAKAM", "POOSAM", "THIRUVONAM"};
        for (String code : order) {
            if (pd.festivals.contains(code)) return code;
        }
        return null;
    }

    /** Small printed-sheet symbol for a secondary observance line
     *  in a cell (v2.4.1): ○ Pournami, ★ Kiruthigai, ● Amavasai,
     *  ■ Ashtami, ▲ Navami, else the festival's symbol. */
    private String secondarySymbol(String code) {
        switch (code) {
            case "AMAVASAI": return "\u25CF";
            case "POURNAMI": return "\u25CB";
            case "KIRUTHIGAI": return "\u2605";
            case "ASHTAMI": return "\u25A0";
            case "NAVAMI": return "\u25B2";
            case "CHANDRA_DARISANAM": return "\uD83C\uDF19";
            default: return Strings.festivalIcon(code);
        }
    }

    private int cellWidth() {
        return (getResources().getDisplayMetrics().widthPixels - dp(16) - dp(6)) / 7;
    }

    private View emptyCell() {
        View c = new View(this);
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = cellWidth();
        lp.height = dp(96);
        c.setLayoutParams(lp);
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.parseColor("#FFFEF5"));
        g.setStroke(1, CELL_BORDER);
        c.setBackground(g);
        return c;
    }

    private View cell(Panchangam.Day pd, int englishDay, boolean isToday, boolean isSel) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(3), dp(2), dp(3), dp(2));
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = cellWidth();
        lp.height = dp(96);
        c.setLayoutParams(lp);
        GradientDrawable bgd = new GradientDrawable();
        if (isSel) {
            bgd.setColor(Color.parseColor("#FFF3B0"));
            bgd.setStroke(dp(3), SHEET_BLUE);
        } else if (isToday) {
            bgd.setColor(Color.parseColor("#FFE9E9"));
            bgd.setStroke(dp(2), DATE_RED);
        } else {
            bgd.setColor(Color.WHITE);
            bgd.setStroke(1, CELL_BORDER);
        }
        c.setBackground(bgd);

        boolean red = pd.weekday == 0 || isMajor(pd);
        int dateColor = red ? DATE_RED : DATE_PURPLE;
        String festCode = cellFestivalCode(pd);
        boolean suba = Panchangam.isSubamuhurtham(pd);
        boolean kari = Panchangam.isKarinaal(pd.tamil);
        // Printed sheet: festival picture fills the cell, date moves
        // top-right. Plain days keep the huge centred date.
        boolean picture = festCode != null || suba || kari;

        // Top row: thithi top-left; date top-right when picture present
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        // Midday thithi, as printed sheets name the day (23 Dec 2026 is
        // Pournami, not the sunrise Chaturdasi) - v2.4.6
        TextView thithi = tv(Strings.thithiName(lang, pd.thithiNoon), 8,
                Color.parseColor("#444444"));
        // Measured fit (autosize still cut "Chaturthi" on a phone):
        // shrinks down to 4sp so the whole name shows (v2.4.5).
        fitSingleLine(thithi, 8, 4);
        top.addView(thithi, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (picture) {
            TextView dateTop = tv(String.valueOf(englishDay), 17, dateColor);
            dateTop.setTextSize(17);
            dateTop.setTypeface(Typeface.DEFAULT_BOLD);
            dateTop.setIncludeFontPadding(false);
            top.addView(dateTop);
        }
        c.addView(top);

        if (picture) {
            String icon, label;
            int iconColor = Color.parseColor("#8A1F1F");
            if (festCode != null) {
                label = shortFestival(festCode);
                icon = Strings.festivalIcon(festCode);
                // Big printed shapes instead of small emoji
                if (festCode.equals("AMAVASAI")) { icon = "\u25CF"; iconColor = SYMBOL_NAVY; }
                else if (festCode.equals("POURNAMI")) { icon = "\u25CB"; iconColor = SYMBOL_NAVY; }
                else if (festCode.equals("ASHTAMI")) { icon = "\u25A0"; iconColor = SYMBOL_NAVY; }
                else if (festCode.equals("NAVAMI")) { icon = "\u25B2"; iconColor = SYMBOL_NAVY; }
                else if (festCode.equals("CHANDRA_DARISANAM")) { icon = "\uD83C\uDF19"; }
                else if (festCode.equals("KIRUTHIGAI")) { icon = "\u2605"; iconColor = SYMBOL_NAVY; }
            } else if (suba) {
                // Hindu kalyanam couple drawn below, not a heart and
                // not a Christian bride (Aravind, v2.3.0)
                icon = Strings.SUBAMUHURTHAM_CELL_ICON;
                iconColor = Color.parseColor("#C2185B");
                label = Strings.SUBAMUHURTHAM[lang];
                int cut = label.indexOf(" (");
                if (cut > 0) label = label.substring(0, cut);
            } else {
                icon = "\u2600";
                iconColor = Color.parseColor("#E87722");
                label = Strings.KARINAAL_L[lang];
            }
            // Hand-drawn figures in code (no animal emoji for a god,
            // no copied photo, Aravind v2.3.0): Vinayagar deity,
            // modakam for monthly Chathurthi, Vel for Murugan days,
            // Hanuman, Nandi+lingam, Hindu couple for kalyanam days,
            // decorated cow for Maattu Pongal (cattle honoured).
            int drawn = DeityIconView.kindFor(festCode, suba);
            if (drawn >= 0) {
                DeityIconView figure = new DeityIconView(this, drawn);
                figure.setContentDescription(label);
                c.addView(figure, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            } else {
                int iconSp = 32;
                TextView bigIcon = tv(icon, iconSp, iconColor);
                bigIcon.setTextSize(iconSp);
                bigIcon.setGravity(Gravity.CENTER);
                bigIcon.setIncludeFontPadding(false);
                c.addView(bigIcon, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            }
            // Secondary observances (v2.4.1, Aravind: "cannot see
            // Krithigai and Powrnami in the date shell"): when the
            // day has another observance besides the primary
            // picture — Kiruthigai behind Pradosham (22 Dec 2026),
            // Pournami behind Thiruvathirai (24 Dec), Ekadasi
            // behind Vaikunta Ekadasi (20 Dec) — show it as a
            // small symbol + label line under the primary label
            // instead of hiding it. Amavasai/Pournami/Kiruthigai/
            // Ekadasi/Pradosham/Sashti/Chathurthi/Sankatahara are
            // never hidden this way.
            List<String> secondary =
                    Panchangam.cellSecondaryCodes(pd, festCode);
            // Subamuhurtham / karinaal markers for a festival day get
            // their own small line (Chandra Darisanam 10 Dec 2026 hid
            // the subamuhurtham marker in a truncated label).
            String marks = "";
            if (festCode != null) {
                if (suba && !festCode.equals("AMAVASAI"))
                    marks += Strings.SUBAMUHURTHAM_CELL_ICON;
                if (kari) marks += (marks.isEmpty() ? "" : " ") + "\u2600";
            }
            TextView fest = tv(label, 8, Color.parseColor("#8A1F1F"));
            fest.setTextSize(8);
            fest.setGravity(Gravity.CENTER);
            if (secondary.isEmpty() && marks.isEmpty()) {
                fest.setMaxLines(2);
                fest.setEllipsize(TextUtils.TruncateAt.END);
            } else {
                fitSingleLine(fest, 8, 5); // "Chandra Darisanam" fits on one line
            }
            fest.setIncludeFontPadding(false);
            c.addView(fest);
            if (!secondary.isEmpty() || !marks.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                if (!marks.isEmpty()) sb.append(marks);
                for (String code : secondary) {
                    if (sb.length() > 0) sb.append("  ");
                    sb.append(secondarySymbol(code)).append(" ")
                            .append(shortFestival(code));
                }
                TextView second = tv(sb.toString(), 8, SYMBOL_NAVY);
                second.setTextSize(8);
                second.setTypeface(Typeface.DEFAULT_BOLD);
                second.setGravity(Gravity.CENTER);
                second.setMaxLines(2);
                second.setEllipsize(TextUtils.TruncateAt.END);
                second.setIncludeFontPadding(false);
                second.setContentDescription(sb.toString());
                c.addView(second);
            }
        } else {
            TextView big = tv(String.valueOf(englishDay), 34, dateColor);
            big.setTextSize(34);
            big.setTypeface(Typeface.DEFAULT_BOLD);
            big.setGravity(Gravity.CENTER);
            big.setIncludeFontPadding(false);
            c.addView(big, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            TextView blank = tv(" ", 8, Color.WHITE);
            blank.setTextSize(8);
            blank.setIncludeFontPadding(false);
            c.addView(blank);
        }

        // Bottom row: Tamil month short left, Tamil date green bottom-right
        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.BOTTOM);
        TextView tm = tv(Strings.TAMIL_MONTHS_SHORT[lang][pd.tamil.monthIndex], 8,
                Color.parseColor("#666666"));
        tm.setTextSize(8);
        tm.setSingleLine(true);
        bottom.addView(tm, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView td = tv(String.valueOf(pd.tamil.day), 15, TAMIL_GREEN);
        td.setTextSize(15);
        td.setTypeface(Typeface.DEFAULT_BOLD);
        td.setIncludeFontPadding(false);
        bottom.addView(td);
        c.addView(bottom);
        return c;
    }

    /** Important days: EVERY observance present in the month
     *  (Amavasai, Pournami, Kiruthigai, Ekadasi, Pradosham, Sashti,
     *  Chathurthi, Sankatahara, Ashtami, Navami, Visakam, Poosam,
     *  Thiruvonam, Chandra Darisanam) and then the month's other
     *  festivals, each with its dates (v2.3.1, Aravind: Kiruthigai
     *  and Pournami were not labelled below like Amavasai). When a
     *  thithi/nakshatra spans two dates (e.g. Amavasai 8 and 9 Dec
     *  2026) both dates are listed together with the approximate
     *  starting and ending date/time for Chennai. */
    private void renderSummary(int daysInMonth) {
        if (summaryBox == null) return;
        summaryBox.removeAllViews();
        LinearLayout box = cardBox();
        // Shown in Tamil and English together, like the day panel.
        box.addView(sectionTitle(bi("\n", L -> Strings.IMPORTANT_DAYS[L] + " \u2014 "
                + Strings.GREG_MONTHS[L][viewMonth1 - 1] + " " + viewYear)));
        Panchangam.Day[] month = new Panchangam.Day[daysInMonth + 1];
        for (int d = 1; d <= daysInMonth; d++) {
            month[d] = Panchangam.compute(viewYear, viewMonth1, d);
        }
        List<String> codes = new ArrayList<>();
        for (String code : Panchangam.OBSERVANCE_CODES) codes.add(code);
        for (String code : Strings.FESTIVAL_CODES) {
            if (!codes.contains(code)) codes.add(code);
        }
        for (String code : codes) {
            // Group the month's dates by observance span, so a thithi
            // covering two sunrises is one entry naming both dates.
            List<List<Integer>> entryDays = new ArrayList<>();
            List<long[]> entrySpans = new ArrayList<>();
            for (int d = 1; d <= daysInMonth; d++) {
                if (!month[d].festivals.contains(code)) continue;
                long[] span = Panchangam.observanceSpan(code, month[d]);
                int found = -1;
                if (span != null) {
                    for (int i = 0; i < entrySpans.size(); i++) {
                        long[] e = entrySpans.get(i);
                        if (e != null && Math.abs(e[0] - span[0]) < 3600000L) {
                            found = i;
                            break;
                        }
                    }
                }
                if (found >= 0) {
                    entryDays.get(found).add(d);
                } else {
                    List<Integer> days = new ArrayList<>();
                    days.add(d);
                    entryDays.add(days);
                    entrySpans.add(span);
                }
            }
            if (entryDays.isEmpty()) continue;
            String value = bi("\n", L -> {
                StringBuilder out = new StringBuilder();
                for (int i = 0; i < entryDays.size(); i++) {
                    if (out.length() > 0) out.append("\n");
                    List<Integer> days = entryDays.get(i);
                    for (int j = 0; j < days.size(); j++) {
                        if (j > 0) out.append(", ");
                        int d = days.get(j);
                        out.append(d).append(" ")
                                .append(Strings.GREG_MONTHS_SHORT[L][viewMonth1 - 1])
                                .append(" (")
                                .append(Strings.WEEKDAYS_SHORT[L][month[d].weekday])
                                .append(")");
                    }
                    long[] span = entrySpans.get(i);
                    if (span != null && spanSpansTwoDates(span)) {
                        out.append("\n  ").append(spanText(L, span));
                    }
                }
                return out.toString();
            });
            box.addView(kv(bi("\n", L -> Strings.festival(L, code)), value));
        }
        summaryBox.addView(box);
    }

    private boolean spanSpansTwoDates(long[] span) {
        Calendar a = Calendar.getInstance(Astro.IST);
        a.setTimeInMillis(span[0]);
        Calendar b = Calendar.getInstance(Astro.IST);
        b.setTimeInMillis(span[1]);
        return a.get(Calendar.YEAR) != b.get(Calendar.YEAR)
                || a.get(Calendar.DAY_OF_YEAR) != b.get(Calendar.DAY_OF_YEAR);
    }

    /** "starts 8 Dec 5:12 AM \u2013 ends 9 Dec 7:40 AM (approx, Chennai)"
     *  in the given language; clock digits stay English-style. */
    private String spanText(int lang, long[] span) {
        return Strings.STARTS[lang] + " " + spanWhen(lang, span[0])
                + " \u2013 " + Strings.ENDS[lang] + " " + spanWhen(lang, span[1])
                + " (" + Strings.APPROX_CHENNAI[lang] + ")";
    }

    private String spanWhen(int lang, long millis) {
        Calendar c = Calendar.getInstance(Astro.IST);
        c.setTimeInMillis(millis);
        int minutes = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
        return c.get(Calendar.DAY_OF_MONTH) + " "
                + Strings.GREG_MONTHS_SHORT[lang][c.get(Calendar.MONTH)]
                + " " + Panchangam.fmtTime(Strings.EN, minutes);
    }

    // ---------- full-screen day detail page (v2.4.0) ----------
    /** Tapping a date opens this page; back returns to the calendar
     *  at the same month, selected date and scroll position. */
    private void openDayPage() {
        if (!showDayPage) calendarScrollY = scroll.getScrollY();
        showDayPage = true;
        buildUi();
        scroll.post(() -> scroll.scrollTo(0, 0));
    }

    /** Selected language first, then the other of Tamil/English, so
     *  the day page follows the language selector while keeping the
     *  bilingual Tamil + English detail the panel below shows.
     *  Tanglish mode shows Tanglish + English. */
    private String bl(String sep, java.util.function.IntFunction<String> f) {
        String primary = f.apply(lang);
        String secondary = f.apply(lang == Strings.EN ? Strings.TA : Strings.EN);
        return primary.equals(secondary) ? primary : primary + sep + secondary;
    }

    private void shiftSelectedDay(int delta) {
        Calendar c = Calendar.getInstance(Astro.IST);
        c.set(selYear, selMonth1 - 1, selDay, 12, 0, 0);
        c.add(Calendar.DAY_OF_MONTH, delta);
        selYear = viewYear = c.get(Calendar.YEAR);
        selMonth1 = viewMonth1 = c.get(Calendar.MONTH) + 1;
        selDay = c.get(Calendar.DAY_OF_MONTH);
        buildUi();
        scroll.post(() -> scroll.scrollTo(0, 0));
    }

    private void buildDayPage() {
        Panchangam.Day d = Panchangam.compute(selYear, selMonth1, selDay);
        int wd = d.weekday;
        final int EN = Strings.EN;

        // Back bar + previous/next day
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        Button back = navBtn("‹");
        back.setTextColor(text);
        back.setContentDescription("Back to calendar");
        back.setOnClickListener(v -> onBackPressed());
        bar.addView(back);
        TextView title = tv(bl(" / ", L -> Strings.DAY_DETAILS[L]), 20, text);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        bar.addView(title, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(bar);
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setPadding(0, dp(6), 0, dp(6));
        TextView prevDay = dayNavButton("‹ " + Strings.PREV_DAY[lang]);
        prevDay.setOnClickListener(v -> shiftSelectedDay(-1));
        nav.addView(prevDay, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView nextDay = dayNavButton(Strings.NEXT_DAY[lang] + " ›");
        nextDay.setOnClickListener(v -> shiftSelectedDay(1));
        LinearLayout.LayoutParams nextLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        nextLp.setMargins(dp(8), 0, 0, 0);
        nav.addView(nextDay, nextLp);
        root.addView(nav);

        // Header card: big date, English + Tamil date, paksha, sun times
        LinearLayout head = cardBox();
        LinearLayout headRow = new LinearLayout(this);
        headRow.setOrientation(LinearLayout.HORIZONTAL);
        headRow.setGravity(Gravity.CENTER_VERTICAL);
        boolean red = wd == 0 || isMajor(d);
        TextView bigDate = tv(String.valueOf(selDay), 56, red ? DATE_RED : DATE_PURPLE);
        bigDate.setTypeface(Typeface.DEFAULT_BOLD);
        bigDate.setIncludeFontPadding(false);
        bigDate.setPadding(0, 0, dp(14), 0);
        headRow.addView(bigDate);
        LinearLayout headText = new LinearLayout(this);
        headText.setOrientation(LinearLayout.VERTICAL);
        int[] both = lang == Strings.EN
                ? new int[]{Strings.EN, Strings.TA}
                : new int[]{lang, Strings.EN};
        for (int L : both) {
            TextView line = tv(Strings.WEEKDAYS[L][wd] + ", " + selDay + " "
                    + Strings.GREG_MONTHS[L][selMonth1 - 1] + " " + selYear,
                    L == lang ? 17 : 14, text);
            line.setTypeface(Typeface.DEFAULT_BOLD);
            headText.addView(line);
        }
        for (int L : both) {
            TextView line = tv(Strings.TAMIL_MONTHS[L][d.tamil.monthIndex] + " "
                    + d.tamil.day + "  •  " + Strings.SRI[L] + " "
                    + Strings.yearName(L, d.tamil) + " " + Strings.YEAR_WORD[L],
                    L == lang ? 16 : 13, TAMIL_GREEN);
            line.setTypeface(Typeface.DEFAULT_BOLD);
            headText.addView(line);
        }
        headText.addView(tv(bl(" / ", L -> Strings.paksha(L, d.thithiIndex)), 13, sub));
        headRow.addView(headText, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        head.addView(headRow);
        head.addView(kv(bl("\n", L -> Strings.SUNRISE_L[L]),
                Panchangam.fmtTime(EN, d.sunriseMin)));
        head.addView(kv(bl("\n", L -> Strings.SUNSET_L[L]),
                Panchangam.fmtTime(EN, d.sunsetMin)));
        root.addView(head);
        root.addView(spacer(10));

        // Festivals / observances with pictures, spans and viratham
        LinearLayout fest = cardBox();
        fest.addView(sectionTitle(bl(" / ", L -> Strings.FESTIVALS_L[L])));
        boolean suba = Panchangam.isSubamuhurtham(d);
        boolean kari = Panchangam.isKarinaal(d.tamil);
        if (d.festivals.isEmpty() && !suba && !kari) {
            fest.addView(tv(bl("\n", L -> Strings.NO_SPECIAL[L]), 14, sub));
        }
        for (String code : d.festivals) {
            fest.addView(festivalRow(code, d));
        }
        if (suba || kari) {
            fest.addView(sectionTitle(bl(" / ", L -> Strings.SPECIAL_MARKERS_L[L])));
            if (suba) {
                fest.addView(markerRow(DeityIconView.HINDU_COUPLE, null,
                        bl(" / ", L -> Strings.SUBAMUHURTHAM[L])));
            }
            if (kari) {
                fest.addView(markerRow(-1, "☀",
                        bl(" / ", L -> Strings.KARINAAL_L[L])));
            }
        }
        root.addView(fest);
        root.addView(spacer(10));

        // Panchangam with start/end times (approx, Chennai)
        LinearLayout pan = cardBox();
        pan.addView(sectionTitle(bl(" / ", L -> Strings.PANCHANGAM[L])));
        pan.addView(kv(bl("\n", L -> Strings.THITHI_L[L]),
                bl("\n", L -> Strings.thithiName(L, d.thithiIndex)
                        + "  (" + Strings.paksha(L, d.thithiIndex) + ")")
                        + "\n" + spanText(lang, Panchangam.thithiSpan(d))));
        pan.addView(kv(bl("\n", L -> Strings.NAKSHATRA_L[L]),
                bl("\n", L -> Strings.NAKSHATRA[L][d.nakshatraIndex - 1]
                        + "  •  " + Strings.PADAM[L] + " " + d.nakshatraPada)
                        + "\n" + spanText(lang, Panchangam.nakshatraSpan(d))));
        pan.addView(kv(bl("\n", L -> Strings.YOGAM_L[L]),
                bl("\n", L -> Strings.YOGAM[L][d.yogamIndex])
                        + "\n" + spanText(lang, Panchangam.yogamSpan(d))));
        pan.addView(kv(bl("\n", L -> Strings.KARANAM_L[L]),
                bl("\n", L -> Strings.KARANAM[L][d.karanamIndex])
                        + "\n" + spanText(lang, Panchangam.karanamSpan(d))));
        root.addView(pan);
        root.addView(spacer(10));

        // Nalla neram + gowri + abhijit
        LinearLayout nn = cardBox();
        nn.addView(sectionTitle(bl(" / ", L -> Strings.NALLA_NERAM_L[L])));
        int[] n = Panchangam.NALLA_NERAM[wd];
        nn.addView(kvColor(bl("\n", L -> Strings.MORNING[L]),
                Panchangam.fmtTime(EN, n[0]) + " – " + Panchangam.fmtTime(EN, n[1]), good));
        nn.addView(kvColor(bl("\n", L -> Strings.EVENING[L]),
                Panchangam.fmtTime(EN, n[2]) + " – " + Panchangam.fmtTime(EN, n[3]), good));
        List<String> gNames = new ArrayList<>();
        List<int[]> gowri = Panchangam.gowriGoodPeriods(d, gNames);
        StringBuilder g = new StringBuilder();
        for (int i = 0; i < gowri.size(); i++) {
            if (i > 0) g.append("\n");
            final String gn = gNames.get(i);
            g.append(bl(" / ", L -> Strings.gowriName(L, gn)))
                    .append("  ").append(Panchangam.fmtRange(EN, gowri.get(i)));
        }
        nn.addView(kv(bl("\n", L -> Strings.GOWRI_L[L]),
                g.length() == 0 ? "—" : g.toString()));
        int noon = (d.sunriseMin + d.sunsetMin) / 2;
        nn.addView(kv(bl("\n", L -> Strings.ABHIJIT[L]),
                Panchangam.fmtTime(EN, noon - 24) + " – "
                        + Panchangam.fmtTime(EN, noon + 24)
                        + (wd == 3 ? "\n" + bl(" / ", L -> Strings.NOT_WED[L]) : "")));
        root.addView(nn);
        root.addView(spacer(10));

        // Rahu / yama / kuligai (gulikai)
        LinearLayout av = cardBox();
        av.addView(sectionTitle(bl(" / ", L -> Strings.AVOID[L])));
        av.addView(kvColor(bl("\n", L -> Strings.RAHU[L]),
                Panchangam.fmtRange(EN, Panchangam.RAHU_KALAM[wd]), bad));
        av.addView(kvColor(bl("\n", L -> Strings.YAMA[L]),
                Panchangam.fmtRange(EN, Panchangam.YAMAGANDAM[wd]), bad));
        av.addView(kvColor(bl("\n", L -> Strings.KULIGAI[L]),
                Panchangam.fmtRange(EN, Panchangam.KULIGAI[wd]), bad));
        root.addView(av);
        root.addView(spacer(10));

        // Vasthu direction + compass
        LinearLayout vas = cardBox();
        vas.addView(sectionTitle(bl(" / ", L -> Strings.VASTHU[L])));
        final String soolam = Panchangam.SOOLAM[wd];
        final String favourable = Panchangam.opposite(soolam);
        vas.addView(kvColor(bl("\n", L -> Strings.FAVOURABLE[L]),
                bl("\n", L -> Strings.direction(L, favourable)), good));
        vas.addView(kvColor(bl("\n", L -> Strings.SOOLAM_L[L]),
                bl("\n", L -> Strings.direction(L, soolam)), bad));
        vas.addView(kv(bl("\n", L -> String.format(Strings.PARIGARAM_L[L],
                        Strings.direction(L, soolam))),
                bl("\n", L -> String.format(Strings.PARIGARAM_NOTE[L],
                        Strings.PARIGARAM[L][Strings.PARIGARAM_BY_WEEKDAY[wd]]))));
        vas.addView(compass(soolam, favourable));
        TextView note = tv(bl("\n", L -> Strings.VASTHU_NOTE[L]), 11, sub);
        note.setPadding(0, dp(8), 0, 0);
        vas.addView(note);
        root.addView(vas);

        TextView foot = tv(Strings.FOOTER[lang], 11, sub);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, dp(16), 0, 0);
        root.addView(foot);
    }

    private TextView dayNavButton(String label) {
        TextView b = tv(label, 14, text);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable g = new GradientDrawable();
        g.setColor(chipBg);
        g.setCornerRadius(dp(14));
        b.setBackground(g);
        return b;
    }

    /** One festival/observance on the day page: drawn figure or big
     *  symbol on the left, name, span and viratham note on the right. */
    private View festivalRow(String code, Panchangam.Day d) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));
        int drawn = DeityIconView.kindFor(code, false);
        row.addView(pictureView(drawn, Strings.festivalIcon(code),
                Strings.festival(lang, code)));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView name = tv(bl("\n", L -> Strings.festival(L, code)), 15, text);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(name);
        long[] span = Panchangam.observanceSpan(code, d);
        if (span != null) {
            texts.addView(tv(spanText(lang, span), 12, sub));
        }
        String viratham = Strings.virathamNote(lang, code);
        if (viratham != null) {
            TextView v = tv(Strings.VIRATHAM_L[lang] + ": " + viratham, 12, accent);
            v.setPadding(0, dp(2), 0, 0);
            texts.addView(v);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    private View markerRow(int drawnKind, String icon, String label) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));
        row.addView(pictureView(drawnKind, icon, label));
        TextView name = tv(label, 15, text);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(name, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    /** 72dp picture: hand-drawn figure when one exists, else the
     *  festival symbol large. No animal emoji for a god (v2.3.0). */
    private View pictureView(int drawnKind, String icon, String description) {
        if (drawnKind >= 0) {
            DeityIconView figure = new DeityIconView(this, drawnKind);
            figure.setContentDescription(description);
            figure.setLayoutParams(new LinearLayout.LayoutParams(dp(72), dp(72)));
            return figure;
        }
        TextView t = tv(icon == null ? "★" : icon, 40, Color.parseColor("#8A1F1F"));
        t.setGravity(Gravity.CENTER);
        t.setContentDescription(description);
        t.setLayoutParams(new LinearLayout.LayoutParams(dp(72), dp(72)));
        return t;
    }

    // ---------- selected day detail ----------
    private void renderDetail() {
        detailBox.removeAllViews();
        TextView openFull = tv(bl(" / ", L -> Strings.OPEN_DAY_DETAILS[L]) + " \u203a",
                14, Color.WHITE);
        openFull.setTypeface(Typeface.DEFAULT_BOLD);
        openFull.setGravity(Gravity.CENTER);
        openFull.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable openBg = new GradientDrawable();
        openBg.setColor(SHEET_BLUE);
        openBg.setCornerRadius(dp(14));
        openFull.setBackground(openBg);
        openFull.setOnClickListener(v -> openDayPage());
        detailBox.addView(openFull);
        detailBox.addView(spacer(10));
        Panchangam.Day d = Panchangam.compute(selYear, selMonth1, selDay);
        int wd = d.weekday;

        // Title card
        LinearLayout head = cardBox();
        // Date info is always shown in both Tamil and English, whatever the
        // selected language is.
        int[] both = {Strings.TA, Strings.EN};
        for (int L : both) {
            head.addView(tv(Strings.WEEKDAYS[L][wd] + ", " + selDay + " "
                    + Strings.GREG_MONTHS[L][selMonth1 - 1] + " " + selYear, 13, sub));
        }
        for (int L : both) {
            String tamilText = Strings.TAMIL_MONTHS[L][d.tamil.monthIndex] + " " + d.tamil.day
                    + "  •  " + Strings.SRI[L] + " " + Strings.yearName(L, d.tamil) + " " + Strings.YEAR_WORD[L];
            TextView tamilLine = tv(tamilText, L == Strings.TA ? 22 : 16, text);
            tamilLine.setTypeface(Typeface.DEFAULT_BOLD);
            head.addView(tamilLine);
        }
        for (int L : both) {
            head.addView(tv(Strings.WEEKDAYS[L][wd] + " • "
                    + Strings.paksha(L, d.thithiIndex), 13, sub));
        }
        if (!d.festivals.isEmpty()) {
            LinearLayout chips = new LinearLayout(this);
            chips.setOrientation(LinearLayout.VERTICAL);
            chips.setPadding(0, dp(8), 0, 0);
            for (String f : d.festivals) {
                // Tapping any date names its observance here, with the
                // thithi/nakshatra start and end when it has a span
                // (both dates of a two-day Amavasai/Pournami/Kiruthigai
                // show the same span, v2.3.1).
                String label = Strings.festivalIcon(f) + " "
                        + bi(" / ", L -> Strings.festival(L, f));
                long[] span = Panchangam.observanceSpan(f, d);
                if (span != null) {
                    label += "\n" + bi("\n", L -> spanText(L, span));
                }
                chips.addView(chip(label, gold));
            }
            head.addView(chips);
        }
        LinearLayout extra = new LinearLayout(this);
        extra.setOrientation(LinearLayout.VERTICAL);
        extra.setPadding(0, dp(8), 0, 0);
        if (Panchangam.isSubamuhurtham(d)) {
            extra.addView(chip(Strings.SUBAMUHURTHAM_ICON + " "
                    + bi(" / ", L -> Strings.SUBAMUHURTHAM[L]),
                    Color.parseColor("#C2185B")));
        }
        if (Panchangam.isKarinaal(d.tamil)) {
            extra.addView(chip("☀ " + bi(" / ", L -> Strings.KARINAAL_L[L]), accent2));
        }
        if (extra.getChildCount() > 0) head.addView(extra);
        detailBox.addView(head);
        detailBox.addView(spacer(10));

        // Everything below is shown in Tamil and English together. Clock
        // times use the English format (digits + AM/PM) so rows stay short.
        final int EN = Strings.EN;

        // Panchangam card
        LinearLayout pan = cardBox();
        pan.addView(sectionTitle(bi(" / ", L -> Strings.PANCHANGAM[L])));
        pan.addView(kv(bi("\n", L -> Strings.THITHI_L[L]),
                bi("\n", L -> Strings.thithiName(L, d.thithiIndex)
                        + "  (" + Strings.paksha(L, d.thithiIndex) + ")")));
        pan.addView(kv(bi("\n", L -> Strings.NAKSHATRA_L[L]),
                bi("\n", L -> Strings.NAKSHATRA[L][d.nakshatraIndex - 1]
                        + "  •  " + Strings.PADAM[L] + " " + d.nakshatraPada)));
        pan.addView(kv(bi("\n", L -> Strings.YOGAM_L[L]),
                bi("\n", L -> Strings.YOGAM[L][d.yogamIndex])));
        pan.addView(kv(bi("\n", L -> Strings.KARANAM_L[L]),
                bi("\n", L -> Strings.KARANAM[L][d.karanamIndex])));
        pan.addView(kv(bi("\n", L -> Strings.SUNRISE_SUNSET[L]),
                Panchangam.fmtTime(EN, d.sunriseMin) + " / " + Panchangam.fmtTime(EN, d.sunsetMin)));
        detailBox.addView(pan);
        detailBox.addView(spacer(10));

        // Nalla neram card
        LinearLayout nn = cardBox();
        nn.addView(sectionTitle(bi(" / ", L -> Strings.NALLA_NERAM_L[L])));
        int[] n = Panchangam.NALLA_NERAM[wd];
        nn.addView(kvColor(bi("\n", L -> Strings.MORNING[L]),
                Panchangam.fmtTime(EN, n[0]) + " – " + Panchangam.fmtTime(EN, n[1]), good));
        nn.addView(kvColor(bi("\n", L -> Strings.EVENING[L]),
                Panchangam.fmtTime(EN, n[2]) + " – " + Panchangam.fmtTime(EN, n[3]), good));
        List<String> gNames = new ArrayList<>();
        List<int[]> gowri = Panchangam.gowriGoodPeriods(d, gNames);
        StringBuilder g = new StringBuilder();
        for (int i = 0; i < gowri.size(); i++) {
            if (i > 0) g.append("\n");
            final String gn = gNames.get(i);
            g.append(bi(" / ", L -> Strings.gowriName(L, gn)))
                    .append("  ").append(Panchangam.fmtRange(EN, gowri.get(i)));
        }
        nn.addView(kv(bi("\n", L -> Strings.GOWRI_L[L]), g.length() == 0 ? "—" : g.toString()));
        int noon = (d.sunriseMin + d.sunsetMin) / 2;
        nn.addView(kv(bi("\n", L -> Strings.ABHIJIT[L]), Panchangam.fmtTime(EN, noon - 24) + " – "
                + Panchangam.fmtTime(EN, noon + 24)
                + (wd == 3 ? "\n" + bi(" / ", L -> Strings.NOT_WED[L]) : "")));
        detailBox.addView(nn);
        detailBox.addView(spacer(10));

        // Avoid card
        LinearLayout av = cardBox();
        av.addView(sectionTitle(bi(" / ", L -> Strings.AVOID[L])));
        av.addView(kvColor(bi("\n", L -> Strings.RAHU[L]), Panchangam.fmtRange(EN, Panchangam.RAHU_KALAM[wd]), bad));
        av.addView(kvColor(bi("\n", L -> Strings.YAMA[L]), Panchangam.fmtRange(EN, Panchangam.YAMAGANDAM[wd]), bad));
        av.addView(kvColor(bi("\n", L -> Strings.KULIGAI[L]), Panchangam.fmtRange(EN, Panchangam.KULIGAI[wd]), bad));
        detailBox.addView(av);
        detailBox.addView(spacer(10));

        // Vasthu direction card
        LinearLayout vas = cardBox();
        vas.addView(sectionTitle(bi(" / ", L -> Strings.VASTHU[L])));
        final String soolam = Panchangam.SOOLAM[wd];
        final String favourable = Panchangam.opposite(soolam);
        vas.addView(kvColor(bi("\n", L -> Strings.FAVOURABLE[L]),
                bi("\n", L -> Strings.direction(L, favourable)), good));
        vas.addView(kvColor(bi("\n", L -> Strings.SOOLAM_L[L]),
                bi("\n", L -> Strings.direction(L, soolam)), bad));
        vas.addView(kv(bi("\n", L -> String.format(Strings.PARIGARAM_L[L],
                        Strings.direction(L, soolam))),
                bi("\n", L -> String.format(Strings.PARIGARAM_NOTE[L],
                        Strings.PARIGARAM[L][Strings.PARIGARAM_BY_WEEKDAY[wd]]))));
        vas.addView(compass(soolam, favourable));
        TextView note = tv(bi("\n", L -> Strings.VASTHU_NOTE[L]), 11, sub);
        note.setPadding(0, dp(8), 0, 0);
        vas.addView(note);
        detailBox.addView(vas);
    }

    /** Tamil then English text (identical text is shown once). */
    private String bi(String sep, java.util.function.IntFunction<String> f) {
        String ta = f.apply(Strings.TA), en = f.apply(Strings.EN);
        return ta.equals(en) ? ta : ta + sep + en;
    }

    /** 3x3 compass: 8 directions around a centre, soolam red, favourable green. */
    private View compass(String soolam, String favourable) {
        int[][] dirs = {{7, 0, 1}, {6, -1, 2}, {5, 4, 3}};
        int soolamIdx = Strings.directionIndex(soolam);
        int favIdx = Strings.directionIndex(favourable);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, dp(10), 0, 0);
        for (int r = 0; r < 3; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 3; c++) {
                int idx = dirs[r][c];
                final int di = idx;
                String label = idx < 0 ? "⌂" : bi("\n", L -> Strings.DIRECTIONS_SHORT[L][di]);
                TextView t = tv(label, 14, text);
                t.setGravity(Gravity.CENTER);
                t.setTypeface(Typeface.DEFAULT_BOLD);
                t.setPadding(0, dp(12), 0, dp(12));
                GradientDrawable g = new GradientDrawable();
                g.setCornerRadius(dp(10));
                if (idx == soolamIdx) {
                    g.setColor(bad); t.setTextColor(Color.WHITE);
                    t.setText(label + "  ✗");
                } else if (idx == favIdx) {
                    g.setColor(good); t.setTextColor(Color.WHITE);
                    t.setText(label + "  ✓");
                } else {
                    g.setColor(chipBg);
                }
                t.setBackground(g);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMargins(dp(2), dp(2), dp(2), dp(2));
                row.addView(t, lp);
            }
            box.addView(row);
        }
        return box;
    }

    // ---------- helpers ----------
    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private TextView tv(String s, int sizeSp, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sizeSp * textScale);
        t.setTextColor(color);
        return t;
    }

    /** MATCH_PARENT x WRAP_CONTENT params: bounds a line to its column. */
    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    /**
     * Single line that shrinks to fit its bounded width. Manual paint
     * measurement, not framework auto-size: auto-size did not shrink on
     * Aravind's phone (v2.0.1 header clipped). Fixed sizes ignoring the
     * user's text-size setting so the sheet header/weekday row can
     * never overflow. Refit runs on layout and whenever refit() is
     * called after setText (month navigation).
     */
    private void fitSingleLine(final TextView t, int maxSp, int minSp) {
        t.setSingleLine(true);
        t.setIncludeFontPadding(false);
        t.setTextSize(maxSp);
        t.setTag(new int[]{maxSp, minSp}); // on the view itself: no map holding old views alive
        t.addOnLayoutChangeListener((v, l, top, r, b, ol, ot, or, ob) -> {
            if (r - l != or - ol) refit(t);
        });
    }

    private void refit(final TextView t) {
        if (!(t.getTag() instanceof int[])) return;
        final int[] spec = (int[]) t.getTag();
        t.post(() -> {
            int w = t.getWidth() - t.getPaddingLeft() - t.getPaddingRight();
            if (w <= 0 || t.getText() == null) return;
            float maxPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,
                    spec[0], getResources().getDisplayMetrics());
            float minPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,
                    spec[1], getResources().getDisplayMetrics());
            Paint paint = new Paint(t.getPaint());
            paint.setTextSize(maxPx);
            float tw = paint.measureText(t.getText().toString());
            float sizePx = tw > w * 0.94f ? Math.max(minPx, maxPx * w * 0.94f / tw) : maxPx;
            t.setTextSize(TypedValue.COMPLEX_UNIT_PX, sizePx);
        });
    }

    private View spacer(int h) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(h)));
        return v;
    }

    private LinearLayout cardBox() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(14), dp(18), dp(14));
        GradientDrawable g = new GradientDrawable();
        g.setColor(card);
        g.setCornerRadius(dp(16));
        g.setStroke(1, CELL_BORDER);
        box.setBackground(g);
        box.setElevation(dp(2));
        return box;
    }

    private TextView sectionTitle(String s) {
        TextView t = tv(s, 15, accent);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, 0, 0, dp(8));
        return t;
    }

    private View kv(String key, String value) { return kvColor(key, value, text); }

    private View kvColor(String key, String value, int valueColor) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(4), 0, dp(4));
        TextView k = tv(key, 13, sub);
        row.addView(k, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView v = tv(value, 14, valueColor);
        v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setGravity(Gravity.END);
        row.addView(v, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f));
        return row;
    }

    private TextView chip(String s, int color) {
        TextView t = tv(s, 11, Color.WHITE);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(dp(10), dp(4), dp(10), dp(4));
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(20));
        t.setBackground(g);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(4));
        t.setLayoutParams(lp);
        return t;
    }

    private Button navBtn(String s) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextSize(24);
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(Color.TRANSPARENT);
        b.setMinWidth(dp(32));
        b.setPadding(0, 0, 0, 0);
        return b;
    }

    /**
     * Hand-drawn deity picture for a calendar cell, in code only — no
     * copied photo/artwork, no animal emoji standing in for a god and
     * no Christian bride/groom for Hindu marriage (Aravind, v2.3.0):
     * Vinayagar deity (elephant head, crown, trunk, modakam, seated
     * human body), modakam plate for monthly Chathurthi, Vel spear
     * for Murugan days, Hanuman with crown and mace, Nandi before a
     * Shiva lingam, Hindu kalyanam couple (red/gold saree + thali,
     * veshti/angavastram, garlands, kalasam), and a decorated cow for
     * Maattu Pongal (the cattle the festival itself honours).
     * Drawn in a 0..100 unit box, centred in whatever cell size given.
     */
    static final class DeityIconView extends View {
        static final int HANUMAN = 0, NANDI = 1, VINAYAGAR = 2,
                MODAKAM = 3, VEL = 4, HINDU_COUPLE = 5, MAATTU_COW = 6,
                FULL_MOON = 7, NATARAJA = 8, STAR = 9, MURUGAN = 10, VISHNU = 11, SHIVA = 12,
                DURGA = 13;

        /** Drawn figure for a cell, or -1 for a text/emoji picture. */
        static int kindFor(String festCode, boolean subamuhurtham) {
            if (festCode == null) return subamuhurtham ? HINDU_COUPLE : -1;
            switch (festCode) {
                case "HANUMAN_JAYANTHI": return HANUMAN;
                case "PRADOSHAM": return NANDI;
                case "VINAYAGAR_CHATURTHI_FEST": return VINAYAGAR;
                // Printed sheets show Ganesha on Chathurthi days, Murugan
                // on Sashti, Perumal on Ekadasi, Shiva on Shivaratri and
                // Durga for Navaratri; drawn here in our own style.
                case "CHATHURTHI":
                case "SANKATAHARA_CHATURTHI": return VINAYAGAR;
                case "SASHTI":
                case "KANDA_SASHTI": return MURUGAN;
                case "EKADASI":
                case "VAIKUNTA_EKADASI": return VISHNU;
                case "MAHA_SHIVARATRI": return SHIVA;
                case "NAVARATRI":
                case "VIJAYADASAMI": return DURGA;
                case "VISAKAM":
                case "VAIKASI_VISAKAM":
                case "THAI_POOSAM": return VEL;
                case "PANGUNI_UTHIRAM": return HINDU_COUPLE;
                case "MAATTU_PONGAL": return MAATTU_COW;
                case "POURNAMI": return FULL_MOON;
                case "POOSAM": return STAR;
                case "THIRUVATHIRAI": return NATARAJA;
                default: return -1;
            }
        }
        private final int kind;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float cx, cy, u; // centre + unit size in px

        DeityIconView(android.content.Context ctx, int kind) {
            super(ctx);
            this.kind = kind;
        }

        private float x(float v) { return cx + (v - 50f) * u / 100f; }
        private float y(float v) { return cy + (v - 50f) * u / 100f; }
        private float r(float v) { return v * u / 100f; }

        private void fill(String color) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.parseColor(color));
        }
        private void stroke(String color, float widthUnits) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(Math.max(1.5f, r(widthUnits)));
            paint.setColor(Color.parseColor(color));
        }
        private void circle(float vx, float vy, float vr, String color) {
            fill(color);
            // canvas passed via field to keep helpers short
            canvas.drawCircle(x(vx), y(vy), r(vr), paint);
        }
        private void oval(float l, float t, float rr, float b, String color) {
            fill(color);
            canvas.drawOval(new RectF(x(l), y(t), x(rr), y(b)), paint);
        }
        private void roundRect(float l, float t, float rr, float b,
                               float rad, String color) {
            fill(color);
            canvas.drawRoundRect(new RectF(x(l), y(t), x(rr), y(b)),
                    r(rad), r(rad), paint);
        }
        private void line(float x1, float y1, float x2, float y2,
                          String color, float w) {
            stroke(color, w);
            canvas.drawLine(x(x1), y(y1), x(x2), y(y2), paint);
        }
        private void poly(float[] pts, String color) {
            fill(color);
            Path path = new Path();
            path.moveTo(x(pts[0]), y(pts[1]));
            for (int i = 2; i < pts.length; i += 2) path.lineTo(x(pts[i]), y(pts[i + 1]));
            path.close();
            canvas.drawPath(path, paint);
        }

        private Canvas canvas;

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            canvas = c;
            cx = getWidth() / 2f;
            cy = getHeight() / 2f;
            u = Math.min(getWidth(), getHeight());
            if (u <= 0) return;
            switch (kind) {
                case HANUMAN: drawHanuman(); break;
                case VINAYAGAR: drawVinayagar(); break;
                case MODAKAM: drawModakam(); break;
                case VEL: drawVel(); break;
                case HINDU_COUPLE: drawHinduCouple(); break;
                case MAATTU_COW: drawMaattuCow(); break;
                case FULL_MOON: drawFullMoon(); break;
                case NATARAJA: drawNataraja(); break;
                case STAR: drawStar(); break;
                case MURUGAN: drawMurugan(); break;
                case VISHNU: drawVishnu(); break;
                case SHIVA: drawShiva(); break;
                case DURGA: drawDurga(); break;
                default: drawNandi(); break;
            }
        }

        private void drawHanuman() {
            String orange = "#E87722", deep = "#C75B12", gold = "#F2B01E",
                    cream = "#FBE3B9", red = "#C21807";
            // Curved tail behind the body, tuft at the top
            stroke(deep, 5);
            Path tail = new Path();
            tail.moveTo(x(62), y(78));
            tail.cubicTo(x(92), y(74), x(94), y(44), x(80), y(30));
            canvas.drawPath(tail, paint);
            circle(80, 28, 6, deep);
            // Mace (gada) in the raised right hand (viewer's right)
            line(74, 52, 86, 30, "#8A5A00", 4);
            oval(78, 8, 96, 32, gold);
            line(79, 20, 95, 20, deep, 2.5f);
            circle(87, 8, 3.5f, red);
            // Arms: right raised to the mace, left folded at the chest
            line(60, 52, 76, 40, orange, 9);
            line(40, 52, 48, 66, orange, 9);
            circle(77, 39, 5.5f, orange);
            circle(49, 67, 5.5f, orange);
            // Legs + feet
            line(43, 80, 38, 94, orange, 9);
            line(57, 80, 63, 94, orange, 9);
            oval(30, 92, 45, 98, deep);
            oval(56, 92, 71, 98, deep);
            // Torso, chest, sacred thread, necklace
            roundRect(36, 46, 64, 78, 10, orange);
            oval(42, 50, 58, 68, cream);
            line(40, 50, 60, 72, "#FFFFFF", 3);
            stroke(gold, 3);
            canvas.drawArc(new RectF(x(41), y(44), x(59), y(62)),
                    20, 140, false, paint);
            circle(50, 61, 3.5f, red);
            // White dhoti with gold border
            poly(new float[]{35, 72, 65, 72, 60, 86, 40, 86}, "#FFF8E7");
            line(36, 74, 64, 74, gold, 3);
            // Ears, head, muzzle, eyes, tilak
            circle(35, 34, 6, orange);
            circle(65, 34, 6, orange);
            circle(35, 34, 3, cream);
            circle(65, 34, 3, cream);
            circle(50, 34, 15, orange);
            oval(41, 36, 59, 48, cream);
            circle(50, 40, 2.2f, deep);
            line(45, 45, 55, 45, deep, 2);
            circle(44, 32, 2.2f, "#262626");
            circle(56, 32, 2.2f, "#262626");
            line(50, 22, 50, 29, "#FFFFFF", 3.5f);
            line(50, 23, 50, 28, red, 1.8f);
            // Gold crown with jewels
            poly(new float[]{36, 24, 64, 24, 58, 8, 50, 2, 42, 8}, gold);
            line(36, 24, 64, 24, deep, 3);
            circle(50, 14, 3.5f, red);
            circle(42, 19, 2.8f, "#177A2E");
            circle(58, 19, 2.8f, "#177A2E");
        }

        private void drawNandi() {
            String body = "#F5EFE0", shade = "#D8C9A8", grey = "#8A7A5C",
                    red = "#C21807", gold = "#F2B01E", black = "#2B2B33";
            // Shiva lingam on its pedestal (right), white tripundra
            poly(new float[]{76, 88, 98, 88, 94, 78, 80, 78}, grey);
            roundRect(81, 34, 93, 80, 6, black);
            oval(81, 28, 93, 44, black);
            line(83, 52, 91, 52, "#FFFFFF", 2.5f);
            line(83, 58, 91, 58, "#FFFFFF", 2.5f);
            line(83, 64, 91, 64, "#FFFFFF", 2.5f);
            circle(87, 46, 2.5f, red);
            // Tail curving down at the back (left), dark tuft
            stroke(grey, 4);
            Path tail = new Path();
            tail.moveTo(x(16), y(52));
            tail.cubicTo(x(4), y(62), x(6), y(80), x(12), y(88));
            canvas.drawPath(tail, paint);
            circle(12, 90, 4.5f, black);
            // Lying body, hump, folded legs
            oval(12, 48, 68, 86, body);
            circle(56, 50, 13, body);
            roundRect(20, 80, 42, 90, 5, shade);
            roundRect(48, 80, 70, 90, 5, shade);
            line(16, 92, 96, 92, shade, 3);
            // Red-and-gold blanket on the back
            roundRect(28, 50, 52, 70, 6, red);
            line(28, 66, 52, 66, gold, 3);
            circle(40, 58, 4, gold);
            // Head facing the lingam, horns, ears, muzzle, eye
            stroke(grey, 4.5f);
            Path hornL = new Path();
            hornL.moveTo(x(62), y(38));
            hornL.quadTo(x(54), y(24), x(62), y(16));
            canvas.drawPath(hornL, paint);
            Path hornR = new Path();
            hornR.moveTo(x(74), y(38));
            hornR.quadTo(x(82), y(24), x(74), y(16));
            canvas.drawPath(hornR, paint);
            oval(52, 40, 64, 50, shade);
            oval(72, 40, 84, 50, shade);
            oval(56, 32, 80, 66, body);
            oval(62, 52, 78, 66, "#EFD9C0");
            circle(66, 59, 1.8f, grey);
            circle(74, 59, 1.8f, grey);
            circle(64, 45, 2.4f, "#262626");
            // Tilak on the forehead, red collar with gold bell
            line(68, 36, 68, 43, "#FFFFFF", 3.5f);
            line(68, 37, 68, 42, red, 1.8f);
            stroke(red, 4);
            canvas.drawArc(new RectF(x(54), y(48), x(82), y(78)),
                    15, 130, false, paint);
            circle(68, 76, 4.5f, gold);
        }
        private void drawVinayagar() {
            String skin = "#B8B2C8", shade = "#8E87A8", pink = "#E8B7C8",
                    gold = "#F2B01E", deep = "#C75B12", red = "#C21807",
                    cream = "#FFF3D6";
            // Seated base / pedestal and crossed legs in red dhoti
            roundRect(14, 88, 86, 96, 4, "#8A5A00");
            oval(16, 72, 84, 92, red);
            line(20, 84, 80, 84, gold, 3);
            circle(28, 84, 5, skin);
            circle(72, 84, 5, skin);
            // Human torso with round belly, sacred thread, necklace
            oval(32, 50, 68, 82, skin);
            oval(40, 58, 60, 78, cream);
            line(38, 54, 62, 76, "#FFFFFF", 3);
            stroke(gold, 3);
            canvas.drawArc(new RectF(x(40), y(48), x(60), y(66)),
                    20, 140, false, paint);
            circle(50, 65, 3.5f, red);
            // Arms: one raised in blessing, one holding modakam bowl
            line(36, 56, 22, 44, skin, 9);
            circle(21, 42, 6, pink);
            line(64, 56, 78, 66, skin, 9);
            circle(79, 67, 5.5f, skin);
            oval(68, 68, 90, 78, gold);
            poly(new float[]{74, 70, 79, 60, 84, 70}, cream);
            circle(79, 59, 2.5f, deep);
            // Big deity ears with pink inner ear
            oval(14, 24, 36, 54, skin);
            oval(64, 24, 86, 54, skin);
            oval(20, 30, 32, 48, pink);
            oval(68, 30, 80, 48, pink);
            // Elephant head of the deity, forehead tilak
            oval(32, 18, 68, 54, skin);
            line(50, 24, 50, 32, "#FFFFFF", 4);
            line(50, 25, 50, 31, red, 2);
            circle(42, 36, 2.4f, "#262626");
            circle(58, 36, 2.4f, "#262626");
            // Small white tusks either side of the trunk
            poly(new float[]{38, 48, 42, 48, 39, 58}, "#FFFFFF");
            poly(new float[]{58, 48, 62, 48, 61, 58}, "#FFFFFF");
            // Trunk curving down and toward the modakam bowl
            stroke(skin, 11);
            Path trunk = new Path();
            trunk.moveTo(x(50), y(42));
            trunk.cubicTo(x(50), y(58), x(58), y(66), x(70), y(66));
            canvas.drawPath(trunk, paint);
            stroke(shade, 2.5f);
            Path trunkLine = new Path();
            trunkLine.moveTo(x(50), y(48));
            trunkLine.cubicTo(x(52), y(60), x(60), y(64), x(68), y(64));
            canvas.drawPath(trunkLine, paint);
            // Gold crown with jewels
            poly(new float[]{36, 22, 64, 22, 58, 6, 50, 0, 42, 6}, gold);
            line(36, 22, 64, 22, deep, 3);
            circle(50, 12, 3.5f, red);
            circle(42, 17, 2.8f, "#177A2E");
            circle(58, 17, 2.8f, "#177A2E");
        }

        private void drawModakam() {
            String cream = "#FFF3D6", gold = "#F2B01E", deep = "#C75B12";
            // Banana leaf under the plate
            oval(6, 68, 94, 90, "#2E9E4F");
            line(10, 79, 90, 79, "#177A2E", 2.5f);
            // Brass plate with three modakams
            oval(18, 66, 82, 84, gold);
            oval(24, 68, 76, 80, "#D9940D");
            float[] mx = {34, 50, 66};
            for (float cxm : mx) {
                poly(new float[]{cxm - 11, 70, cxm, 38, cxm + 11, 70}, cream);
                line(cxm, 44, cxm - 6, 68, "#E4C98A", 2.5f);
                line(cxm, 44, cxm + 6, 68, "#E4C98A", 2.5f);
                circle(cxm, 37, 3, deep);
            }
            // Small oil lamp in front of the plate
            poly(new float[]{38, 90, 62, 90, 56, 98, 44, 98}, "#8A5A00");
            oval(46, 80, 54, 92, "#FFB300");
            oval(48.5f, 84, 51.5f, 91, "#FFF3D6");
        }

        private void drawVel() {
            String gold = "#F2B01E", deep = "#C75B12", red = "#C21807";
            // Soft glow behind the spear head
            circle(50, 34, 30, "#FFF0C2");
            // Vel: leaf-shaped gold spear head with centre ridge
            poly(new float[]{50, 2, 68, 30, 62, 58, 50, 66, 38, 58, 32, 30}, gold);
            poly(new float[]{50, 10, 60, 32, 55, 54, 50, 58, 45, 54, 40, 32},
                    "#FFD45E");
            line(50, 8, 50, 62, deep, 3);
            circle(50, 40, 4, red);
            // Red cloth tied below the head, shaft and stand
            poly(new float[]{40, 64, 60, 64, 66, 76, 50, 70, 34, 76}, red);
            line(50, 66, 50, 92, "#8A5A00", 6);
            roundRect(32, 90, 68, 97, 3, "#8A5A00");
            line(34, 93, 66, 93, gold, 2.5f);
        }

        private void drawHinduCouple() {
            String skin = "#C68642", skin2 = "#A96A32", hair = "#262626",
                    red = "#C21807", gold = "#F2B01E", cream = "#FFF8E7",
                    green = "#177A2E";
            // Banana leaves behind the couple
            oval(2, 18, 30, 78, "#2E9E4F");
            oval(70, 18, 98, 78, "#2E9E4F");
            line(16, 24, 16, 72, green, 2.5f);
            line(84, 24, 84, 72, green, 2.5f);
            // Bride (left): red saree with gold border, hair bun + flowers
            poly(new float[]{14, 96, 42, 96, 38, 52, 20, 52}, red);
            line(17, 90, 40, 90, gold, 4);
            poly(new float[]{20, 52, 38, 52, 34, 72, 16, 66}, "#E03A1E");
            line(20, 54, 34, 70, gold, 3);
            circle(29, 40, 11, skin);
            oval(18, 27, 40, 42, hair);
            circle(18, 34, 6, hair);
            circle(14, 30, 3, "#FF8A00");
            circle(13, 37, 3, "#FFFFFF");
            circle(15, 44, 3, "#FF8A00");
            circle(29, 33, 2.5f, gold); // maang tikka / kumkum area
            circle(29, 36, 1.8f, red);
            circle(25, 41, 1.7f, hair);
            circle(33, 41, 1.7f, hair);
            // Thali (mangalsutra): yellow thread + gold pendant
            stroke("#F2B01E", 2.5f);
            canvas.drawArc(new RectF(x(21), y(46), x(37), y(64)),
                    15, 150, false, paint);
            poly(new float[]{26, 60, 32, 60, 29, 68}, gold);
            circle(29, 59, 2.5f, gold);
            // Groom (right): cream veshti gold border, bare chest,
            // angavastram over shoulder, sacred thread, vibuthi
            poly(new float[]{58, 96, 86, 96, 82, 68, 62, 68}, cream);
            line(60, 90, 84, 90, gold, 4);
            roundRect(60, 48, 84, 72, 8, skin2);
            poly(new float[]{62, 48, 72, 48, 84, 68, 76, 72}, cream);
            line(64, 50, 80, 68, gold, 3);
            line(63, 52, 81, 70, "#FFFFFF", 2.5f);
            circle(72, 36, 11, skin2);
            oval(61, 23, 83, 36, hair);
            line(66, 34, 78, 34, "#FFFFFF", 3);
            circle(72, 37, 1.8f, red);
            circle(68, 40, 1.7f, hair);
            circle(76, 40, 1.7f, hair);
            // Wedding garlands on both (marigold + white + green)
            garland(29, 50);
            garland(72, 50);
            // Joined hands in the middle
            line(38, 62, 48, 70, skin, 7);
            line(62, 62, 52, 70, skin2, 7);
            circle(50, 71, 5, skin);
            // Kalasam with mango leaves and coconut at their feet
            oval(40, 82, 60, 98, gold);
            oval(44, 78, 56, 86, "#8A5A00");
            circle(50, 76, 6, "#7A4A21");
            oval(38, 66, 48, 80, green);
            oval(52, 66, 62, 80, green);
            oval(45, 62, 55, 78, "#2E9E4F");
            circle(50, 90, 3, red);
        }


        /** Pournami: a bright full moon with glow, craters and stars
         *  in a night-blue disc. */
        private void drawFullMoon() {
            String night = "#1B2A57", night2 = "#26397A", cream = "#FFF6D0",
                    glow = "#FFE9A0", crater = "#E6D7A0", star = "#FFFFFF";
            circle(50, 50, 48, night);
            circle(50, 50, 40, night2);
            circle(50, 50, 33, "#3B4F94");
            circle(50, 50, 29, glow);
            circle(50, 50, 26, cream);
            circle(41, 42, 5.5f, crater);
            circle(58, 38, 3.5f, crater);
            circle(57, 57, 7, crater);
            circle(40, 61, 3.2f, crater);
            circle(48, 50, 2.2f, crater);
            circle(63, 48, 2f, crater);
            // Twinkling four-point stars
            float[][] st = {{16, 24}, {84, 22}, {20, 76}, {82, 74}, {50, 9}, {91, 50}, {9, 50}};
            for (float[] q : st) {
                line(q[0] - 3.5f, q[1], q[0] + 3.5f, q[1], star, 1.6f);
                line(q[0], q[1] - 3.5f, q[0], q[1] + 3.5f, star, 1.6f);
            }
            // Soft rim light
            stroke("#FFE9A0", 1.2f);
            canvas.drawCircle(x(50), y(50), r(48), paint);
        }

        /** Thiruvathirai (Arudra Darisanam): Nataraja dancing in the
         *  ring of fire. Bold dark silhouette on a gold disc so it
         *  still reads at cell size (v2.4.4, previewed before porting). */
        private void drawNataraja() {
            String fire = "#E8531E", fire2 = "#F2A31E", gold = "#F2B01E",
                    ink = "#3B1A08", red = "#C21807";
            circle(50, 50, 48, fire);
            for (int i = 0; i < 18; i++) {
                double a = Math.PI * 2 * i / 18.0;
                poly(new float[]{
                        50 + (float) (Math.cos(a - 0.12) * 46), 50 + (float) (Math.sin(a - 0.12) * 46),
                        50 + (float) (Math.cos(a) * 53), 50 + (float) (Math.sin(a) * 53),
                        50 + (float) (Math.cos(a + 0.12) * 46), 50 + (float) (Math.sin(a + 0.12) * 46)},
                        i % 2 == 0 ? fire : fire2);
            }
            circle(50, 50, 40, "#FFE9A8");
            // Lotus pedestal + Apasmara under the right foot
            oval(28, 88, 72, 97, "#C75B12");
            oval(36, 82, 62, 89, ink);
            circle(60, 81, 4, ink);
            // Standing right leg, raised left leg bent across
            line(47, 60, 45, 81, ink, 8);
            line(53, 60, 68, 62, ink, 7);
            line(68, 62, 62, 76, ink, 6);
            circle(61, 78, 3.5f, ink);
            // Torso and red waist cloth
            roundRect(42, 35, 58, 62, 7, ink);
            poly(new float[]{42, 54, 58, 54, 67, 73, 38, 73}, red);
            // Four arms: damaru (right), flame (left), abhaya, gajahasta
            line(57, 40, 69, 36, ink, 5.5f);
            circle(70, 35, 4, ink);
            line(43, 40, 31, 36, ink, 5.5f);
            circle(30, 35, 4, ink);
            line(58, 47, 74, 47, ink, 5.5f);
            circle(76, 47, 4.5f, ink);
            line(42, 47, 36, 62, ink, 5.5f);
            // Damaru (hourglass drum) and flame
            poly(new float[]{68, 17, 80, 17, 74, 26}, gold);
            poly(new float[]{68, 35, 80, 35, 74, 26}, gold);
            circle(74, 26, 1.6f, ink);
            poly(new float[]{20, 35, 32, 35, 26, 15}, "#D32F00");
            poly(new float[]{23, 35, 29, 35, 26, 22}, "#FFD23F");
            // Matted locks, head, third eye, crown
            line(43, 26, 30, 40, ink, 3.5f);
            line(57, 26, 70, 40, ink, 3.5f);
            circle(50, 25, 9, ink);
            circle(50, 22, 1.8f, red);
            poly(new float[]{43, 19, 57, 19, 54, 9, 50, 5, 46, 9}, gold);
        }

        /** Poosam: a bold eight-point star with glow on a night disc. */
        private void drawStar() {
            circle(50, 50, 48, "#1B2A57");
            circle(50, 50, 38, "#26397A");
            circle(50, 50, 28, "#3B4F94");
            float[] pts = new float[32];
            for (int i = 0; i < 16; i++) {
                double a = -Math.PI / 2 + Math.PI * i / 8.0;
                float rr = i % 2 == 0 ? 40 : 15;
                pts[2 * i] = 50 + (float) (Math.cos(a) * rr);
                pts[2 * i + 1] = 50 + (float) (Math.sin(a) * rr);
            }
            poly(pts, "#F2B01E");
            for (int i = 0; i < 16; i++) {
                double a = -Math.PI / 2 + Math.PI * i / 8.0;
                float rr = i % 2 == 0 ? 30 : 12;
                pts[2 * i] = 50 + (float) (Math.cos(a) * rr);
                pts[2 * i + 1] = 50 + (float) (Math.sin(a) * rr);
            }
            poly(pts, "#FFE27A");
            circle(50, 50, 7, "#FFF6D0");
        }

        /** Murugan (Sashti, Kanda Sashti): standing with the Vel and a peacock in a golden halo. Hand-drawn in code (v2.4.8). */
        private void drawMurugan() {
            circle(50, 46, 45, "#FFE45C");
            circle(50, 46, 38, "#FFF08A");
            circle(12, 70, 6, "#1E8A5A");
            circle(9, 79, 6, "#2AA06A");
            circle(15, 87, 5, "#1E8A5A");
            circle(12, 70, 2, "#3B5BDB");
            circle(9, 79, 2, "#3B5BDB");
            circle(15, 87, 1.8f, "#3B5BDB");
            oval(18, 74, 40, 91, "#1E6FA0");
            line(36, 76, 40, 63, "#1E6FA0", 5);
            circle(41, 61, 3.6f, "#1E6FA0");
            line(41, 58, 41, 53, "#F2B01E", 1.5f);
            line(46, 70, 45, 92, "#C98A4B", 6);
            line(54, 70, 55, 92, "#C98A4B", 6);
            poly(new float[]{40, 60, 60, 60, 64, 82, 36, 82}, "#E8531E");
            line(36, 82, 64, 82, "#F2B01E", 3);
            roundRect(41, 36, 59, 62, 7, "#C98A4B");
            line(43, 40, 50, 57, "#C21807", 2.6f);
            line(57, 40, 50, 57, "#C21807", 2.6f);
            circle(50, 57, 2.5f, "#F2B01E");
            line(41, 40, 33, 52, "#C98A4B", 5);
            line(33, 52, 41, 58, "#C98A4B", 5);
            line(59, 40, 67, 52, "#C98A4B", 5);
            circle(67, 53, 3.3f, "#C98A4B");
            circle(50, 26, 9, "#C98A4B");
            circle(46, 26, 1.2f, "#3B1A08");
            circle(54, 26, 1.2f, "#3B1A08");
            line(47, 31, 53, 31, "#8A1F1F", 1.2f);
            circle(50, 22, 1.4f, "#C21807");
            poly(new float[]{41, 20, 59, 20, 56, 8, 50, 3, 44, 8}, "#F2B01E");
            circle(50, 13, 2, "#C21807");
            line(67, 26, 67, 93, "#8A5A00", 2.2f);
            poly(new float[]{67, 3, 73, 17, 67, 27, 61, 17}, "#E4E4E4");
            line(67, 6, 67, 25, "#9A9A9A", 1.2f);
        }

        /** Vishnu / Perumal (Ekadasi): four arms with chakra, conch, mace and lotus. Hand-drawn in code (v2.4.8). */
        private void drawVishnu() {
            circle(50, 48, 46, "#F2B01E");
            circle(50, 48, 40, "#FFF1B8");
            oval(28, 88, 72, 98, "#E75480");
            line(46, 70, 44, 90, "#3F6FD1", 6);
            line(54, 70, 56, 90, "#3F6FD1", 6);
            poly(new float[]{40, 60, 60, 60, 66, 87, 34, 87}, "#F6C800");
            line(34, 87, 66, 87, "#C21807", 3);
            roundRect(41, 38, 59, 64, 7, "#3F6FD1");
            line(42, 42, 50, 60, "#FFB300", 3);
            line(58, 42, 50, 60, "#FFB300", 3);
            circle(50, 61, 2.6f, "#C21807");
            line(59, 40, 74, 30, "#3F6FD1", 5);
            circle(75, 29, 3.6f, "#3F6FD1");
            circle(75, 18, 8, "#F2B01E");
            circle(75, 18, 5.2f, "#FFF1B8");
            circle(75, 18, 1.8f, "#F2B01E");
            line(41, 40, 26, 30, "#3F6FD1", 5);
            circle(25, 29, 3.6f, "#3F6FD1");
            oval(15, 14, 33, 29, "#FFE4EC");
            poly(new float[]{29, 14, 36, 7, 34, 17}, "#FFE4EC");
            line(17, 21, 31, 21, "#D98BA6", 1.3f);
            line(19, 17, 29, 24, "#D98BA6", 1.3f);
            line(59, 52, 71, 62, "#3F6FD1", 5);
            circle(72, 63, 3.6f, "#3F6FD1");
            line(72, 63, 79, 86, "#8A5A00", 2.6f);
            circle(80, 84, 5.5f, "#F2B01E");
            line(41, 52, 29, 62, "#3F6FD1", 5);
            circle(28, 63, 3.6f, "#3F6FD1");
            poly(new float[]{20, 58, 28, 44, 36, 58}, "#F4A6C0");
            poly(new float[]{23, 58, 28, 50, 33, 58}, "#E75480");
            circle(50, 29, 9, "#3F6FD1");
            circle(46, 29, 1.2f, "#FFFFFF");
            circle(54, 29, 1.2f, "#FFFFFF");
            line(50, 20, 50, 25, "#FFFFFF", 2);
            circle(50, 25.5f, 1.1f, "#C21807");
            line(47, 33, 53, 33, "#FFFFFF", 1.2f);
            poly(new float[]{40, 22, 60, 22, 57, 8, 50, 1, 43, 8}, "#F2B01E");
            circle(50, 13, 2.3f, "#C21807");
        }

        /** Shiva (Maha Shivaratri): trident with damaru, crescent moon, Ganga and snake. Hand-drawn in code (v2.4.8). */
        private void drawShiva() {
            circle(50, 50, 48, "#1B2A57");
            circle(50, 50, 41, "#26397A");
            circle(50, 50, 33, "#3B4F94");
            line(46, 78, 45, 93, "#9FB4E8", 6);
            line(54, 78, 55, 93, "#9FB4E8", 6);
            poly(new float[]{38, 60, 62, 60, 67, 81, 33, 81}, "#E8A33D");
            line(40, 66, 44, 77, "#3B1A08", 1.5f);
            line(50, 66, 50, 79, "#3B1A08", 1.5f);
            line(60, 66, 56, 77, "#3B1A08", 1.5f);
            roundRect(40, 38, 60, 64, 7, "#9FB4E8");
            line(42, 46, 58, 46, "#FFFFFF", 1.2f);
            line(42, 51, 58, 51, "#FFFFFF", 1.2f);
            line(41, 40, 59, 40, "#2E8B3E", 3.5f);
            circle(60, 41, 3.4f, "#2E8B3E");
            circle(62, 40, 0.9f, "#FFFFFF");
            line(60, 42, 71, 52, "#9FB4E8", 5);
            circle(72, 53, 3.6f, "#9FB4E8");
            line(72, 6, 72, 93, "#CFCFCF", 2.4f);
            line(72, 4, 72, 22, "#E4E4E4", 2.4f);
            line(66, 9, 66, 22, "#E4E4E4", 2.2f);
            line(78, 9, 78, 22, "#E4E4E4", 2.2f);
            line(66, 22, 78, 22, "#E4E4E4", 2.2f);
            poly(new float[]{67, 30, 77, 30, 72, 37}, "#F2B01E");
            poly(new float[]{67, 44, 77, 44, 72, 37}, "#F2B01E");
            line(40, 42, 28, 52, "#9FB4E8", 5);
            circle(26, 50, 4.2f, "#9FB4E8");
            circle(50, 31, 9, "#9FB4E8");
            circle(46, 31, 1.2f, "#3B1A08");
            circle(54, 31, 1.2f, "#3B1A08");
            line(44, 26, 56, 26, "#FFFFFF", 1.2f);
            circle(50, 21.5f, 1.2f, "#C21807");
            circle(50, 15, 9, "#3B1A08");
            circle(43, 11, 4.8f, "#FFF6D0");
            circle(45, 10, 4, "#3B1A08");
            line(56, 18, 60, 36, "#CFE8FF", 2.2f);
        }

        /** Durga on her tiger (Navaratri, Vijayadasami): eight arms with weapons. Hand-drawn in code (v2.4.8). */
        private void drawDurga() {
            circle(50, 50, 47, "#F2A31E");
            circle(50, 50, 40, "#FFE9A8");
            line(20, 86, 20, 96, "#E8A33D", 5);
            line(34, 86, 34, 96, "#E8A33D", 5);
            line(62, 86, 62, 96, "#E8A33D", 5);
            line(74, 86, 74, 96, "#E8A33D", 5);
            line(16, 72, 7, 60, "#E8A33D", 4.5f);
            circle(6, 59, 3, "#3B1A08");
            oval(14, 62, 82, 90, "#E8A33D");
            line(30, 63, 34, 76, "#3B1A08", 2);
            line(42, 62, 46, 78, "#3B1A08", 2);
            line(54, 62, 57, 78, "#3B1A08", 2);
            line(66, 63, 68, 76, "#3B1A08", 2);
            circle(82, 68, 10, "#E8A33D");
            circle(75, 59, 3.2f, "#E8A33D");
            circle(89, 59, 3.2f, "#E8A33D");
            circle(79, 65, 1.5f, "#3B1A08");
            circle(86, 65, 1.5f, "#3B1A08");
            oval(78, 70, 91, 77, "#FFE9A8");
            circle(84, 71, 1.4f, "#3B1A08");
            line(79, 76, 89, 76, "#8A1F1F", 1.4f);
            roundRect(39, 40, 55, 62, 6, "#E6A96B");
            poly(new float[]{34, 56, 58, 56, 64, 72, 28, 72}, "#C21807");
            line(28, 72, 64, 72, "#F2B01E", 2.6f);
            circle(47, 31, 8.5f, "#E6A96B");
            circle(44, 31, 1.1f, "#3B1A08");
            circle(50, 31, 1.1f, "#3B1A08");
            circle(47, 28, 1.2f, "#C21807");
            poly(new float[]{39, 25, 55, 25, 52, 12, 47, 7, 42, 12}, "#F2B01E");
            circle(47, 17, 2, "#C21807");
            line(52, 43, 66, 25, "#E6A96B", 4.5f);
            circle(67, 24, 3.2f, "#E6A96B");
            line(70, 3, 67, 40, "#8A8A8A", 2.4f);
            line(64, 8, 64, 18, "#8A8A8A", 2);
            line(76, 8, 76, 18, "#8A8A8A", 2);
            line(52, 46, 70, 38, "#E6A96B", 4.5f);
            circle(71, 37, 3.2f, "#E6A96B");
            line(71, 37, 83, 22, "#CFCFCF", 2.6f);
            line(52, 49, 67, 52, "#E6A96B", 4.5f);
            circle(68, 52, 3.2f, "#E6A96B");
            circle(72, 49, 4.2f, "#F4A6C0");
            line(42, 43, 28, 25, "#E6A96B", 4.5f);
            circle(27, 24, 3.2f, "#E6A96B");
            circle(24, 17, 7, "#F2B01E");
            circle(24, 17, 4.2f, "#FFE9A8");
            line(42, 46, 24, 38, "#E6A96B", 4.5f);
            circle(23, 37, 3.2f, "#E6A96B");
            line(23, 37, 15, 24, "#8A5A00", 2.4f);
            circle(14, 22, 4.6f, "#F2B01E");
            line(42, 49, 27, 52, "#E6A96B", 4.5f);
            circle(26, 52, 3.2f, "#E6A96B");
            oval(15, 47, 25, 55, "#FFFFFF");
        }

        private void garland(float cxg, float top) {
            String[] cols = {"#FF8A00", "#FFFFFF", "#177A2E", "#F2B01E"};
            for (int i = 0; i <= 8; i++) {
                double a = Math.PI * (0.15 + 0.7 * i / 8.0);
                float gx = cxg + (float) (Math.cos(a) * 11);
                float gy = top + (float) (Math.sin(a) * 20);
                circle(gx, gy, 3, cols[i % cols.length]);
            }
        }

        private void drawMaattuCow() {
            // Decorated cow honoured on Maattu Pongal (the cattle
            // festival itself, not an animal standing in for a god).
            String body = "#F5EFE0", shade = "#D8C9A8", brown = "#B07A45",
                    red = "#C21807", gold = "#F2B01E", grey = "#8A7A5C";
            // Tail with dark tuft
            stroke(grey, 4);
            Path tail = new Path();
            tail.moveTo(x(14), y(44));
            tail.cubicTo(x(4), y(56), x(6), y(78), x(12), y(88));
            canvas.drawPath(tail, paint);
            circle(12, 90, 4.5f, "#2B2B33");
            // Legs with painted hooves
            line(26, 74, 24, 94, body, 8);
            line(38, 74, 38, 94, shade, 8);
            line(62, 74, 62, 94, shade, 8);
            line(74, 74, 76, 94, body, 8);
            line(20, 95, 28, 95, red, 4);
            line(72, 95, 80, 95, red, 4);
            // Body, hump, brown patch, decorated blanket
            oval(12, 40, 80, 80, body);
            circle(66, 42, 12, body);
            oval(24, 48, 46, 68, brown);
            roundRect(40, 42, 62, 64, 6, red);
            line(40, 59, 62, 59, gold, 3);
            circle(51, 51, 4, gold);
            // Head facing right, painted horns, ears, muzzle, eye
            stroke(gold, 5);
            Path hornL = new Path();
            hornL.moveTo(x(74), y(34));
            hornL.quadTo(x(66), y(18), x(74), y(10));
            canvas.drawPath(hornL, paint);
            Path hornR = new Path();
            hornR.moveTo(x(88), y(34));
            hornR.quadTo(x(96), y(18), x(88), y(10));
            canvas.drawPath(hornR, paint);
            circle(74, 12, 3.5f, red);
            circle(88, 12, 3.5f, red);
            oval(62, 36, 76, 46, shade);
            oval(86, 36, 98, 46, shade);
            oval(68, 28, 94, 62, body);
            oval(74, 48, 90, 62, "#EFD9C0");
            circle(78, 55, 1.8f, grey);
            circle(86, 55, 1.8f, grey);
            circle(76, 42, 2.4f, "#262626");
            // Turmeric + kumkum on forehead, garland + bell at neck
            circle(82, 34, 4, gold);
            circle(82, 34, 2, red);
            stroke(red, 4);
            canvas.drawArc(new RectF(x(64), y(42), x(94), y(76)),
                    15, 130, false, paint);
            circle(70, 66, 3, "#FF8A00");
            circle(76, 71, 3, "#FFFFFF");
            circle(82, 73, 4.5f, gold);
            circle(88, 71, 3, "#177A2E");
        }

    }
}
