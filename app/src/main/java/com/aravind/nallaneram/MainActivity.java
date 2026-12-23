package com.aravind.nallaneram;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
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

/**
 * Nalla Neram — English monthly calendar with Tamil dates in every cell.
 * Selecting a day shows the full Tamil day details (panchangam, nalla
 * neram, rahu kalam, vasthu/soolam direction) in a panel under the grid.
 * Plain Java, UI in code, offline, zero permissions.
 */
public class MainActivity extends Activity {

    private boolean dark;
    private int lang = Strings.EN;
    private ScrollView scroll;
    private int viewYear, viewMonth1;
    private int selYear, selMonth1, selDay;
    private LinearLayout root;
    private TextView monthTitle, monthSub;
    private GridLayout grid;
    private LinearLayout detailBox;
    private LinearLayout summaryBox;

    // Palette
    private int bg, card, text, sub, accent, accent2, chipBg, good, bad, gold;

    // Settings (saved on the phone)
    private boolean showSettings;
    private int themeMode;   // 0 = follow system, 1 = light, 2 = dark
    private int accentIdx;   // index into THEMES
    private int sizeIdx = 1; // index into TEXT_SCALES
    private float textScale = 1f;
    private int[] headerColors = new int[3];

    private static final float[] TEXT_SCALES = {0.9f, 1f, 1.15f};

    /** Colour themes: accent (light mode), accent (dark mode), highlight, header gradient. */
    private static final String[][] THEME_NAMES = {
        {"Kumkum", "குங்குமம்"}, {"Saffron", "காவி"},
        {"Green", "பச்சை"}, {"Indigo", "நீலம்"}};
    private static final String[][] THEME_COLORS = {
        {"#5C141C", "#C0485A", "#E87722", "#5C141C", "#A03C19", "#E87722"},
        {"#B5560C", "#F0903A", "#F2B01E", "#8A3D08", "#C96A12", "#F2B01E"},
        {"#1F5D3A", "#4DB37A", "#C9942C", "#143D27", "#2E7D4F", "#C9942C"},
        {"#2B3A8C", "#7C8CF0", "#E8A33D", "#1B2566", "#3F51B5", "#E8A33D"}};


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
        root.setPadding(dp(14), dp(14), dp(14), dp(28));
        scroll.addView(root);
        setContentView(scroll);
        buildUi();
    }

    /** Reads the saved settings and sets every colour and the text scale. */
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
            bg = Color.parseColor("#1A1114"); card = Color.parseColor("#2A1E22");
            text = Color.parseColor("#F5E8DC"); sub = Color.parseColor("#D8BFA8");
            chipBg = Color.parseColor("#40302C");
        } else {
            bg = Color.parseColor("#FFF8EB"); card = Color.WHITE;
            text = Color.parseColor("#332018"); sub = Color.parseColor("#6B4A35");
            chipBg = Color.parseColor("#FFE8CC");
        }
        String[] t = THEME_COLORS[accentIdx];
        accent = Color.parseColor(dark ? t[1] : t[0]);
        accent2 = Color.parseColor(t[2]);
        headerColors = new int[]{Color.parseColor(t[3]), Color.parseColor(t[4]),
                Color.parseColor(t[5])};
        good = Color.parseColor("#2E8B57");
        bad = Color.parseColor("#B23C32");
        gold = Color.parseColor("#C9942C");
    }

    /** (Re)builds every view in the current language, keeping selection. */
    private void buildUi() {
        scroll.setBackgroundColor(bg);
        root.removeAllViews();
        if (showSettings) {
            buildSettings();
            return;
        }
        buildHeader();
        buildCalendarCard();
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

    /** Rebuilds the screen after a setting changes, keeping the scroll position. */
    private void rebuildKeepingScroll() {
        int y = scroll.getScrollY();
        buildUi();
        scroll.post(() -> scroll.scrollTo(0, y));
    }

    private void setLanguage(int newLang) {
        if (newLang == lang) return;
        lang = newLang;
        getSharedPreferences("nalla_neram", MODE_PRIVATE).edit()
                .putString("lang", Strings.code(lang)).apply();
        rebuildKeepingScroll();
    }

    private void saveInt(String key, int value) {
        getSharedPreferences("nalla_neram", MODE_PRIVATE).edit().putInt(key, value).apply();
        applyPalette();
        rebuildKeepingScroll();
    }

    @Override
    public void onBackPressed() {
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

    // ---------- header ----------
    private void buildHeader() {
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setPadding(dp(18), dp(16), dp(18), dp(16));
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                headerColors);
        g.setCornerRadius(dp(20));
        head.setBackground(g);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = tv(Strings.TITLE[lang], 24, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        top.addView(title, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView gear = tv("⚙", 24, Color.WHITE);
        gear.setPadding(dp(10), dp(4), dp(4), dp(4));
        gear.setContentDescription("Settings");
        gear.setOnClickListener(v -> {
            showSettings = true;
            buildUi();
            scroll.post(() -> scroll.scrollTo(0, 0));
        });
        top.addView(gear);
        head.addView(top);
        TextView s = tv(Strings.SUBTITLE[lang], 12, Color.parseColor("#FFEBD2"));
        head.addView(s);
        root.addView(head);
        root.addView(spacer(12));
    }

    // ---------- calendar ----------
    private void buildCalendarCard() {
        LinearLayout box = cardBox();
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        // Coloured month bar (theme gradient), like a printed wall calendar.
        GradientDrawable bar = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT, headerColors);
        bar.setCornerRadius(dp(14));
        nav.setBackground(bar);
        nav.setPadding(dp(4), dp(6), dp(4), dp(6));

        Button prev = navBtn("‹");
        prev.setTextColor(Color.WHITE);
        prev.setOnClickListener(v -> shiftMonth(-1));
        nav.addView(prev);

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setGravity(Gravity.CENTER);
        monthTitle = tv("", 20, Color.WHITE);
        monthTitle.setTypeface(Typeface.DEFAULT_BOLD);
        monthTitle.setGravity(Gravity.CENTER);
        monthSub = tv("", 12, Color.parseColor("#FFEBD2"));
        monthSub.setGravity(Gravity.CENTER);
        titles.addView(monthTitle);
        titles.addView(monthSub);
        nav.addView(titles, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button next = navBtn("›");
        next.setTextColor(Color.WHITE);
        next.setOnClickListener(v -> shiftMonth(1));
        nav.addView(next);
        box.addView(nav);

        Button today = navBtn(Strings.TODAY[lang]);
        today.setTextSize(13);
        today.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance(Astro.IST);
            viewYear = selYear = now.get(Calendar.YEAR);
            viewMonth1 = selMonth1 = now.get(Calendar.MONTH) + 1;
            selDay = now.get(Calendar.DAY_OF_MONTH);
            renderMonth(); renderDetail();
        });
        LinearLayout todayRow = new LinearLayout(this);
        todayRow.setGravity(Gravity.CENTER);
        todayRow.addView(today);
        box.addView(todayRow);

        // Weekday header Sun..Sat
        LinearLayout dow = new LinearLayout(this);
        dow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 7; i++) {
            // English (upper case) over Tamil, like a printed wall calendar.
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER);
            int c = i == 0 ? accent : sub;
            TextView en = tv(Strings.WEEKDAYS_SHORT[Strings.EN][i].toUpperCase(), 12, c);
            en.setTypeface(Typeface.DEFAULT_BOLD);
            en.setGravity(Gravity.CENTER);
            TextView ta = tv(Strings.WEEKDAYS_SHORT[Strings.TA][i], 11, c);
            ta.setTypeface(Typeface.DEFAULT_BOLD);
            ta.setGravity(Gravity.CENTER);
            col.addView(en);
            col.addView(ta);
            dow.addView(col, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        dow.setPadding(0, dp(8), 0, dp(4));
        box.addView(dow);

        grid = new GridLayout(this);
        grid.setColumnCount(7);
        box.addView(grid);
        root.addView(box);
        root.addView(spacer(12));
    }

    private void shiftMonth(int delta) {
        viewMonth1 += delta;
        if (viewMonth1 < 1) { viewMonth1 = 12; viewYear--; }
        if (viewMonth1 > 12) { viewMonth1 = 1; viewYear++; }
        renderMonth();
    }

    private void renderMonth() {
        // Month header is shown in Tamil and English together.
        monthTitle.setText(bi("\n", L -> Strings.GREG_MONTHS[L][viewMonth1 - 1] + " " + viewYear));
        // Tamil months spanned by this English month
        TamilCalendar.TamilDate first = TamilCalendar.convert(viewYear, viewMonth1, 1);
        Calendar cal = Calendar.getInstance(Astro.IST);
        cal.set(viewYear, viewMonth1 - 1, 1);
        int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        TamilCalendar.TamilDate last = TamilCalendar.convert(viewYear, viewMonth1, daysInMonth);
        String subText = bi("\n", L -> Strings.TAMIL_MONTHS[L][first.monthIndex] + " " + first.day + " – "
                + Strings.TAMIL_MONTHS[L][last.monthIndex] + " " + last.day
                + " • " + Strings.yearName(L, last) + " " + Strings.YEAR_WORD[L]);
        monthSub.setText(subText);

        grid.removeAllViews();
        int firstDow = cal.get(Calendar.DAY_OF_WEEK) - 1; // 0=Sun
        Calendar now = Calendar.getInstance(Astro.IST);
        int todayY = now.get(Calendar.YEAR), todayM = now.get(Calendar.MONTH) + 1,
                todayD = now.get(Calendar.DAY_OF_MONTH);

        for (int i = 0; i < firstDow; i++) grid.addView(cell(null, 0, false, false, "", ""));
        for (int d = 1; d <= daysInMonth; d++) {
            TamilCalendar.TamilDate td = TamilCalendar.convert(viewYear, viewMonth1, d);
            Panchangam.Day pd = Panchangam.compute(viewYear, viewMonth1, d);
            boolean isToday = viewYear == todayY && viewMonth1 == todayM && d == todayD;
            boolean isSel = viewYear == selYear && viewMonth1 == selMonth1 && d == selDay;
            String marker = "";
            if (pd.thithiIndex == 15) marker = "🌕";
            else if (pd.thithiIndex == 30) marker = "🌑";
            else if (!pd.festivals.isEmpty()) marker = "●";
            final int dayF = d;
            View c = cell(td, d, isToday, isSel, marker,
                    Strings.thithiName(lang, pd.thithiIndex));
            c.setOnClickListener(v -> {
                selYear = viewYear; selMonth1 = viewMonth1; selDay = dayF;
                renderMonth(); renderDetail();
            });
            grid.addView(c);
        }
        renderSummary(daysInMonth);
    }

    /** Amavasai / Pournami / Ekadasi / Pradosham dates in displayed month. */
    private void renderSummary(int daysInMonth) {
        if (summaryBox == null) return;
        summaryBox.removeAllViews();
        LinearLayout box = cardBox();
        // Shown in Tamil and English together, like the day panel.
        box.addView(sectionTitle(bi("\n", L -> Strings.IMPORTANT_DAYS[L] + " — "
                + Strings.GREG_MONTHS[L][viewMonth1 - 1] + " " + viewYear)));
        String[] codes = {"AMAVASAI", "POURNAMI", "EKADASI", "PRADOSHAM",
                "SASHTI", "SANKATAHARA_CHATURTHI", "KIRUTHIGAI"};
        int[] thithis = {30, 15, 11, 13, 6, 19, -3};
        for (int i = 0; i < codes.length; i++) {
            final List<int[]> hits = new ArrayList<>(); // {day, weekday}
            for (int d = 1; d <= daysInMonth; d++) {
                Panchangam.Day pd = Panchangam.compute(viewYear, viewMonth1, d);
                boolean hit;
                if (codes[i].equals("EKADASI")) hit = pd.thithiIndex == 11 || pd.thithiIndex == 26;
                else if (codes[i].equals("PRADOSHAM")) hit = pd.thithiIndex == 13 || pd.thithiIndex == 28;
                else if (codes[i].equals("SASHTI")) hit = pd.thithiIndex == 6 || pd.thithiIndex == 21;
                else if (thithis[i] < 0) hit = pd.nakshatraIndex == -thithis[i];
                else hit = pd.thithiIndex == thithis[i];
                if (hit) hits.add(new int[]{d, pd.weekday});
            }
            final String code = codes[i];
            String value = hits.isEmpty() ? "—" : bi("\n", L -> {
                StringBuilder dates = new StringBuilder();
                for (int[] h : hits) {
                    if (dates.length() > 0) dates.append(", ");
                    dates.append(h[0]).append(" ")
                            .append(Strings.GREG_MONTHS_SHORT[L][viewMonth1 - 1])
                            .append(" (").append(Strings.WEEKDAYS_SHORT[L][h[1]]).append(")");
                }
                return dates.toString();
            });
            box.addView(kv(bi("\n", L -> Strings.festival(L, code)), value));
        }
        summaryBox.addView(box);
    }

    private View cell(TamilCalendar.TamilDate td, int englishDay,
                      boolean isToday, boolean isSel, String marker, String thithi) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER);
        c.setPadding(dp(2), dp(6), dp(2), dp(6));
        int w = (getResources().getDisplayMetrics().widthPixels - dp(14) * 2 - dp(18) * 2) / 7;
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = w;
        lp.height = dp(72);
        lp.setMargins(dp(1), dp(1), dp(1), dp(1));
        c.setLayoutParams(lp);
        if (td == null) return c;

        GradientDrawable bgd = new GradientDrawable();
        bgd.setCornerRadius(dp(12));
        if (isSel) bgd.setColor(accent);
        else if (isToday) { bgd.setColor(chipBg); bgd.setStroke(dp(2), accent2); }
        else bgd.setColor(Color.TRANSPARENT);
        c.setBackground(bgd);

        int mainColor = isSel ? Color.WHITE : text;
        int subColor = isSel ? Color.parseColor("#FFEBD2") : sub;
        // Wall-calendar style: English date (with marker), Tamil date in green,
        // thithi name underneath.
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER);
        TextView e = tv(String.valueOf(englishDay), 17, mainColor);
        e.setTypeface(Typeface.DEFAULT_BOLD);
        top.addView(e);
        if (!marker.isEmpty()) {
            TextView dot = tv(marker, marker.equals("●") ? 7 : 10, isSel ? Color.WHITE : gold);
            dot.setPadding(dp(2), 0, 0, 0);
            top.addView(dot);
        }
        c.addView(top);
        TextView t = tv(Strings.TAMIL_MONTHS_SHORT[lang][td.monthIndex] + " " + td.day, 10,
                isSel ? Color.WHITE : good);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.CENTER);
        c.addView(t);
        TextView th = tv(thithi, 8, subColor);
        th.setGravity(Gravity.CENTER);
        th.setSingleLine(true);
        th.setEllipsize(android.text.TextUtils.TruncateAt.END);
        c.addView(th);
        return c;
    }

    // ---------- selected day detail ----------
    private void renderDetail() {
        detailBox.removeAllViews();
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
                    + "  •  " + Strings.yearName(L, d.tamil) + " " + Strings.YEAR_WORD[L];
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
                chips.addView(chip("★ " + bi(" / ", L -> Strings.festival(L, f)), gold));
            }
            head.addView(chips);
        }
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
        // Direction indices (Strings.DIRECTIONS order N,NE,E,SE,S,SW,W,NW), -1 = centre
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
        g.setCornerRadius(dp(20));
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
        b.setTextSize(18);
        b.setTextColor(accent);
        b.setBackgroundColor(Color.TRANSPARENT);
        b.setMinWidth(dp(44));
        return b;
    }
}
