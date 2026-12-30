# Changelog

## 2.5.5 — 2026-12-30

- Releases are signed with a private key, so on Android 9 and later
  nobody else can make an update for the app once this version is
  installed. It installs over older versions as usual.

## 2.5.4 — 2026-12-30

- Festival dates corrected against published dates. Navaratri,
  Saraswati/Ayudha Pooja and Vijayadasami were missing in 2027 and 2028,
  Deepavali was missing in 2030 and shown twice in 2028, and Varalakshmi
  Vratham was missing in most years. Karthigai Deepam, Thai Poosam,
  Panguni Uthiram, Maasi Magam, Krishna Jayanthi, Guru and Buddha
  Pournami, Avani Avittam, Akshaya Tritiya, Ramzan, Bakrid and
  Milad-un-Nabi were on the wrong day in some years.
- Chandra Darisanam no longer skips or repeats a month.
- Going back before 1970 no longer crashes the app.
- Rotating the phone keeps the month, date and page you were on.
- Left open overnight, the calendar moves "today" to the new date.
- Clock times use the same digits whatever the phone's language is.
- Build: CI can now publish the website APK (its token was read-only),
  and the build stops if the signing key is missing instead of making a
  new one that could not update installed apps.
- Removed drawings and fields that nothing used.

## 2.5.3 — 2026-12-24

- Date cells are taller (96dp to 106dp) so pictures stay bigger in busy
  cells that also carry markers.

## 2.5.2 — 2026-12-24

- Pournami now shows a real NASA full-moon photo and Kiruthigai the
  Pleiades (the Krithika star cluster), both public domain and framed
  like the paintings (CREDITS.md).

## 2.5.1 — 2026-12-24

- Krishna Jayanthi picture replaced with a clearer Krishna painting
  (Kaliya Mardhana, public domain; credit in CREDITS.md).

## 2.5.0 — 2026-12-24

- More framed public-domain paintings (CREDITS.md): Ambika for
  Navaratri, Saraswati Pooja, Ayudha Pooja and Vijayadasami; Sri Maha
  Lakshmi for Varalakshmi; Rama with Sita, Lakshmana and Hanuman for
  Rama Navami; Krishna for Krishna Jayanthi.

## 2.4.9 — 2026-12-24

- Framed public-domain Raja Ravi Varma paintings (credits in
  CREDITS.md): Murugan for Sashti/Kanda Sashti, Ganesha for Chathurthi,
  Sankatahara Chaturthi and Vinayagar Chaturthi, Vishnu (Seshanarayana)
  for Ekadasi/Vaikunta Ekadasi, and Shiva for Maha Shivaratri. They
  replace the drawn modakam plate, Om picture and Vel on those days.

## 2.4.8 — 2026-12-24

- Fixed the Tamil spelling of Pournami (பௌர்ணமி) in Pournami, Guru
  Pournami, Buddha Pournami and Chithra Pournami: four strings used a
  wrong character (U+0B8C, which is not a Tamil letter) so the word
  showed as ப஌ர்ணமி or a broken glyph. English "Pournami" and Tanglish
  "Pournami" were already consistent everywhere.

## 2.4.7 — 2026-12-24

- Swipe the calendar left for the next month and right for the previous
  month (the arrow buttons still work). Taps on dates and normal
  scrolling are unaffected; swipes are ignored on the day page and
  Settings.

## 2.4.6 — 2026-12-24

- The thithi name at the top of each date cell is now the midday thithi,
  as on printed sheets, so the Pournami cell (23 Dec 2026) says
  Pournami instead of "Chaturdasi", and the 24 Dec cell no longer says
  Pournami above a Thiruvathirai picture. The day detail page still
  lists the sunrise panchangam, labelled as such.

## 2.4.5 — 2026-12-24

- Thithi names in date cells ("Chaturthi", "Panchami", "Pournami") and
  the festival label under a picture ("Chandra Darisanam") are measured
  and shrunk to fit, so they are no longer cut off.

## 2.4.4 — 2026-12-24

- Corner boxes (Fasting days, Subamuhurtham, Karinaal) shrink their text
  to fit the cell, so the last line is no longer cut off.
- Month title no longer loses the end of "2026" in Tamil.
- Thithi name at the top of picture cells shrinks instead of showing
  "Chatu…", "Panc…", "Pourn…".
- Subamuhurtham / karinaal markers on festival days have their own line
  (10 Dec 2026 Chandra Darisanam now shows the subamuhurtham marker).
- Nataraja redrawn as a bold four-armed dancer with drum and flame in
  the ring of fire, readable at cell size; Poosam now has a drawn
  golden star instead of an emoji.
- Cross-checked all 365 days of 2026 against an independent ephemeris:
  thithi and nakshatram at sunrise match every day; sunrise/sunset
  within 1.5 min; Tamil month starts match the sankranti times (with the
  printed-sheet rule that a sankranti after sunset starts next day, and
  the Purattasi 2026 sheet exception).

## 2.4.3 — 2026-12-24

- **Checked 2025–2028 against an independent ephemeris** (same
  printed-sheet rules, separate astronomy code): all 797 monthly
  observance dates agree except a one-day Navami boundary case
  (21/22 Feb 2025) and the deliberate Avani-month Chathurthi.
- Festival fixes found by that check: Rama Navami was a month wrong in
  2026 and shown twice in 2027 (now Chaitra navami: 26 Mar 2026, 15 Apr
  2027); Maha Shivaratri is judged at midnight (15 Feb 2026, 6 Mar
  2027); Vinayagar Chaturthi at midday (14 Sep 2026); Onam on one day.
- New hand-drawn pictures: a full moon with glow, craters and stars for
  Pournami, and Nataraja in the ring of fire for Thiruvathirai.

## 2.4.2 — 2026-12-23

- **Dates now match the printed Oct–Dec 2026 wall-calendar sheets.**
  Observance days were taken from the thithi at sunrise, which put
  most of them a day later than the printed sheets. Each is now
  judged at the time of day the printed calendars use: Ekadasi 3 h
  after sunrise; Sashti, Chathurthi, Ashtami, Navami 5.5 h after
  sunrise; Amavasai, Pournami, Sankatahara Chaturthi at sunset;
  Pradosham 1.5 h after sunset; Kiruthigai and Thiruvonam by the
  nakshatram at sunset. Amavasai is now 8 Dec only, Pournami 23 Dec,
  Kiruthigai 21 Dec, Pradosham 21 Dec, Thiruvonam 13 Dec (was 8+9,
  24, 22, 22, 13+14). All three months match the sheets exactly.
- Karinaal table: Karthigai 7 added (23 Nov), Margazhi 11 dropped
  (no karinaal on 26 Dec), as printed.
- Purattasi 2026 starts 18 Sep (1 Oct = Purattasi 14), as printed;
  fixes the early-Oct Tamil dates and karinaal days.
- Subamuhurtham: no longer in Aadi, Purattasi or Margazhi; rule
  recalibrated on the printed sheets (all 14 printed days marked, 2
  extra in Oct/Nov). Still approximate.
- Faster: day panchangam is memoised, so tapping a date no longer
  recomputes the whole month several times.
- Fixed a small memory leak when changing language/theme (header text
  views were never released).
- Unit tests: printed-sheet regression tests for all of the above;
  six tests that expected the old sunrise dates updated.

## 2.4.1 — 2026-12-23

- **Kiruthigai / Pournami visible in the date cell (Aravind:
  "cannot see Krithigai and Powrnami details in the date shell.
  And in the below table")**: a cell showed only one
  festival/observance, so Kiruthigai on 22 Dec 2026 was hidden
  behind Pradosham and Pournami on 24 Dec behind Thiruvathirai.
  Cells now show a second observance as a small bold symbol +
  label line under the primary picture (★ Kiruthigai,
  ○ Pournami, ● Amavasai, ■ Ashtami, ▲ Navami), like the
  printed sheet. Amavasai, Pournami, Kiruthigai, Ekadasi,
  Pradosham, Sashti, Chathurthi and Sankatahara Chaturthi are
  never hidden behind another day's picture (e.g. Ekadasi also
  shows behind Vaikunta Ekadasi on 20 Dec 2026).
- **Important days table order**: Amavasai, Pournami,
  Kiruthigai, Ekadasi, Pradosham, Sashti, Chathurthi,
  Sankatahara first, so Kiruthigai and Pournami are at the top
  of the table below the sheet. The full-screen day detail page
  lists every festival/observance of the tapped day.
- Dec 2026 dates (Chennai sunrise, approx): Kiruthigai
  22 Dec, Pournami 24 Dec (starts 23 Dec, ends 24 Dec morning).
- Unit tests: Dec 2026 Kiruthigai/Pournami present in cell data
  as the secondary line, Important days table order, and no
  always-show observance hidden on any day of 2024–2030.

## 2.4.0 — 2026-12-23

- **Full-screen day detail page (Aravind's request)**: tapping any
  date now opens a new page for that day instead of only selecting
  it. The page shows the English and Tamil date/month/year and
  weekday, paksha, Chennai sunrise/sunset (approx), thithi,
  nakshatram with padam, yogam and karanam — each with its
  approximate starting and ending date/time — nalla neram morning
  and evening, gowri nalla neram, abhijit, rahu kalam, yamagandam
  and kuligai, the day's festivals/observances with their drawn
  figures or big symbols, span times and viratham (fasting) notes,
  subamuhurtham (hand-drawn Hindu couple) / karinaal markers when
  they apply, and the vasthu direction card with compass.
  Previous-day / next-day buttons move through days; back returns
  to the calendar at the same month, selected date and scroll
  position. The Important days summary and detail panel below the
  sheet remain, with an "Open full day details" button.
- Language follows the தமிழ் / Tanglish / English selector, with the
  bilingual Tamil + English detail kept (Tanglish + English in
  Tanglish mode).
- Unit tests: thithi/nakshatram/yogam/karanam spans contain Chennai
  sunrise with sane durations (sampled all year), viratham notes
  only for fasting days and script-pure in all 3 languages.

## 2.3.1 — 2026-12-23

- **Kiruthigai / Pournami labels below (Aravind's voice notes)**:
  Important days now lists every observance present in the month —
  Amavasai, Pournami, Kiruthigai, Ekadasi, Pradosham, Sashti,
  Chathurthi, Sankatahara Chaturthi, Ashtami, Navami, Visakam,
  Poosam, Thiruvonam, Chandra Darisanam — then the month's other
  festivals, each with its dates. Kiruthigai and Pournami are no
  longer missing from the list under the sheet.
- **Two-day thithi start/end times**: when a thithi or nakshatra
  spans two dates (e.g. Amavasai on both 8 and 9 Dec 2026), both
  dates stay highlighted, the Important days entry lists both
  dates together with the approximate starting and ending date/time
  for Chennai (Amavasai approx 8 Dec 4:15 AM – 9 Dec 6:24 AM), and
  tapping either date shows the observance name with the same
  start/end in the detail panel. Same for Pournami, Kiruthigai,
  Ekadasi and every other thithi/nakshatra observance.
- Kshaya thithi/nakshatra observances (skipped between sunrises)
  now show on the day they pass instead of disappearing.
- Unit tests: Dec 2026 Amavasai two-date span, Pournami 23–24 Dec
  span, Kiruthigai/Thiruvonam/Poosam labels and spans, every
  observance present in Dec 2026 with a span.

## 2.3.0 — 2026-12-23

- **Respectful festival pictures (Aravind's correction)**: no animal
  emoji standing in for a god, and Hindu marriage is not shown as a
  Christian bride/groom. Audited all 70 festival icons:
  - Vinayagar Chaturthi: elephant emoji → hand-drawn Vinayagar deity
    (elephant head, gold crown, trunk to a modakam bowl, seated
    human body); chip icon is now Om.
  - Monthly Chathurthi / Sankatahara Chaturthi: mouse → hand-drawn
    modakam plate on banana leaf with oil lamp; chip icon is a lamp.
  - Visakam / Vaikasi Visakam / Sashti / Kanda Sashti / Thai Poosam:
    peacock → hand-drawn Vel spear; chip icon is a trishul.
  - Pradhosham chip: bull removed (cell already drawn Nandi before
    a Shiva lingam). Hanuman stays hand-drawn, no monkey.
  - Krishna Jayanthi: oyster → flute. Thiruvathirai / Aani
    Thirumanjanam: dancing man → trishul. Gandhi Jayanti: dove →
    folded hands. Easter: egg → cross. Panguni Uthiram: ring →
    hand-drawn Hindu couple (below).
  - Maattu Pongal: ox emoji → hand-drawn decorated cow (painted
    horns, garland, bell) — the cattle the festival itself honours,
    not an animal standing in for a god; chip icon is paddy.
- **Subamuhurtham = Hindu kalyanam**: bride/groom emoji removed
  everywhere. The cell shows a hand-drawn Hindu couple — bride in
  red/gold saree with thali (mangalsutra), groom in cream
  veshti/angavastram with sacred thread, both with wedding
  garlands, banana leaves and a kalasam at their feet. Corner box
  and detail chip use a lamp beside the label.
- Christmas tree, Ramzan/Bakrid/Muharram crescent and Jain lotus
  kept as they are. Unit test now bans animal, bride/groom, heart,
  ring and dancer emoji in every icon.

## 2.2.1 — 2026-12-23

- **Monthly Chathurthi vs annual Vinayagar Chaturthi**: the monthly
  valarpirai Chathurthi was labelled "Vinayagar Chaturthi" with the
  same big elephant as the annual festival. It is now "Chathurthi"
  (சதுர்த்தி) with a smaller mouse picture every month; only the
  Avani festival is "Vinayagar Chaturthi" with the big elephant,
  once a year. Sankatahara Chaturthi also uses the mouse. Kshaya
  (skipped-at-sunrise) Chathurthis are now filled in and repeat
  thithis de-duplicated, so Chathurthi shows every month and
  Vinayagar Chaturthi exactly once a year (unit-tested 2024-2030;
  previously missing e.g. Apr/Jul 2026 and Sep 2029).
- **Subamuhurtham marriage picture**: the heart is replaced by a
  bride+groom picture in the corner box and detail chip, and a big
  bride picture in the calendar cell.
- **Hanuman Jayanthi / Pradhosham pictures**: no more monkey/bull
  emoji in cells — Hanuman is hand-drawn in code (gold crown, mace,
  curved tail) and Pradhosham shows Nandi lying before a Shiva
  lingam, also drawn in code. No copied photos/artwork.
- Monthly Chathurthi dates added to the viratha corner box and the
  monthly summary.

## 2.2.0 — 2026-12-23

- **Cells replicate the printed wall-calendar sheet for all months**:
  when a day has a festival/observance, a big picture (32sp emoji or
  drawn shape) fills the cell centre, the English date moves small to
  the top-right, thithi stays top-left, Tamil date green bottom-right.
  Plain days keep the huge centred purple/red date. Big shapes:
  ● Amavasai, ○ Pournami, ■ Ashtami, ▲ Navami, ★ Kiruthigai,
  🌙 Chandra Darisanam, ♥ subamuhurtham, ☀ karinaal.
- **Corner boxes inside the grid**: viratha naatkal, subamuhurtham
  dates and karinaal dates fill the empty lead/tail cells like the
  printed sheet; any box that does not fit goes to the strip below.
- **Bilingual printed header** in every language mode:
  "DECEMBER டிசம்பர் 2026" / "ஸ்ரீ பராபவ • கார்த்திகை - மார்கழி",
  two centred lines with measured shrink (all months 2024-2035
  unit-tested, cannot clip).
- **More printed observances (approx)**: Chandra Darisanam, Vasthu
  Naal (8 fixed Tamil dates), Agni Nakshatram begins/ends (4/28 May),
  Aadi Pooram, Varalakshmi Vratham, Chithra Pournami, Vaikasi
  Visakam, Aani Thirumanjanam, Vijayadasami; Navaratri /
  Saraswati-Ayudha Pooja / Vijayadasami now relative to Navaratri
  start (2026: 11/19/20 Oct, matching the printed sheet).
- No copied artwork/photos; emoji + drawn shapes only.

## 2.1.0 — 2026-12-23

- **Festival pictures in calendar cells**, like the printed sheet: a
  small emoji icon beside the festival name (🎄 Christmas, 🪔 Karthigai
  Deepam, 🌾 Pongal, 🐂 Maattu Pongal, 🐘 Vinayagar Chaturthi,
  🔱 Maha Shivaratri, 🎆 Deepavali, 🇮🇳 Republic/Independence Day,
  ☪ Ramzan/Bakrid/Muharram, 🪷 Mahavir Jayanti, 🙏 Paryushana …).
  Emoji from the phone font; no copied artwork. Detail-panel festival
  chips show the same icon.
- **Missing festivals added**: Christmas (25 Dec), New Year, Republic
  Day, May Day, Independence Day, Teachers Day, Gandhi Jayanti,
  Children's Day, Easter + Good Friday (Gregorian computus), Bhogi
  (day before Pongal), Thai Poosam, Guru Pournami, Aadi Amavasai,
  Thiruvathirai, Hanuman Jayanthi, Kanda Sashti, Maasi Magam,
  Rama Navami, Buddha Pournami, Avani Avittam, Onam, Akshaya Tritiya.
- **Islamic festivals (approx)**: Ramzan/Eid-ul-Fitr, Bakrid/Eid-ul-Adha,
  Muharram, Islamic New Year, Milad-un-Nabi from the tabular Islamic
  calendar adjusted for India observance (2026: Ramzan 21 Mar,
  Bakrid 28 May, Muharram 26 Jun); moon sighting can shift by a day.
- **Jain festivals (approx)**: Mahavir Jayanti, Paryushana begins,
  Samvatsari, Jain Diwali/Mahavir Nirvana (on Deepavali); sangh
  calendars can differ by a day.

## 2.0.2 — 2026-12-23

- Header clipping fixed properly: the blue band no longer uses
  side-by-side columns (which still cut "Karthigai" to "i" and hid the
  year on Aravind's phone in v2.0.1). It is now two centred full-width
  lines — "DECEMBER 2026" big, "Sri Parabhava \u2022 Karthigai - Margazhi"
  smaller, in the selected language — with nav arrows at the sides,
  fixed text sizes and auto-shrink as backup. Weekday Tamil names
  (\u0b9a\u0bc6\u0bb5\u0bcd\u0bb5\u0bbe\u0baf\u0bcd) reduced to fixed 9sp so they fit their cell.

## 2.0.1 — 2026-12-23

- Header overlap fix: the blue band's left (month + year) and right
  (Tamil year name, Tamil months spanned) columns now bound every line
  to its weighted column and auto-shrink the text to fit, so long names
  ("SEPTEMBER செப்டம்பர் 2026", "Karthigai - Margazhi") no longer run
  together or get cut in any language mode. Weekday row names
  (செவ்வாய், வியாழன், வெள்ளி) likewise shrink inside their own cell
  instead of clipping into the next day.

## 2.0 — 2026-12-23

- **Traditional Tamil wall-calendar UI** (mahacalendar-style sheet, all
  shapes/text drawn in code, no copied artwork): blue header band with
  "DECEMBER டிசம்பர் 2026", ஸ்ரீ year name and Tamil months spanned
  (கார்த்திகை - மார்கழி); pastel weekday row (SUN ஞாயிறு …, Sunday red);
  white cells with gold borders, big purple English date (red Sundays
  and major festivals), green Tamil date bottom-right, thithi small
  top-left, festival/observance name in the cell, and symbols
  ● Amavasai, ○ Pournami, ■ Ashtami, ▲ Navami, ☀ karinaal,
  ♥ subamuhurtham. Corner-box strip under the grid lists viratha days,
  subamuhurtham dates and karinaal dates for the month, like the
  printed sheet. Selected day = yellow cell with blue border, today =
  pink cell with red border.
- Karinaal days from the commonly printed 35-day Tamil-month list;
  subamuhurtham days by an approximate five-element screen
  (weekday/thithi/nakshatram/yogam/karanam, karinaal excluded) —
  labelled approximate, printed calendars may differ.
- Selected-day detail panel and monthly summary keep the v1.2
  Tamil + English together presentation; Settings screen (theme,
  colour theme, text size, language, version) carried over, with the
  language selector also kept on the main screen. Sheet stays
  paper-white/blue in dark mode.

## 1.2.0 — 2026-12-21

- New **Settings** screen (⚙ in the header): theme (Auto / Light / Dark),
  colour theme (Kumkum / Saffron / Green / Indigo), text size, language
  (moved here from the main screen) and the app version.
- Important days is now shown in Tamil and English together.
- The selected-day panel (title card, panchangam, nalla neram, avoid,
  vasthu) shows Tamil and English together.

## 1.1.1 — 2026-12-20

- Language purity fix: no more mixed/bilingual words. English mode no
  longer shows Tamil script (title, "Auspicious times" section, Tamil
  date line now single-language); Tamil mode clock times use
  மு.ப./பி.ப. instead of AM/PM; Tanglish mode uses romanised Tamil
  throughout ("Aangila naatkaatti", "(thoraayam)", Kaalai/Maalai clock
  markers, Tanglish spellings for nakshatram/yogam/60-year names and
  short month names). Script-purity unit tests guard every string table
  and label in all three languages.

## 1.1.0 — 2026-12-20

- Language selector (மொழி) under the header: **தமிழ்** (Tamil script),
  **Tanglish** (Tamil in English letters) and **English** (default).
  Applies across the whole UI — calendar cells, month/weekday names,
  Tamil months + 60-year year names, thithi/nakshatram/yogam/karanam,
  gowri names, festivals/observances, vasthu directions and compass,
  parigaram, labels and footer. Choice persists on the phone.
- Festival detection now returns language-neutral codes; display names
  come from the language tables. Unit tests verify table completeness
  in all three languages.

## 1.0.1 — 2026-12-20

- UI palette aligned exactly with Aalayam (maroon #5C141C, saffron #E87722, gold #C9942C, cream #FFF8EB; matching dark theme) so both apps feel like one family.

## 1.0 — 2026-12-20
- English monthly calendar with Tamil date in every cell,
  prev/next month, today highlight, selected-day detail panel
- Tamil date with 60-year cycle year name
- Panchangam at Chennai sunrise: thithi, nakshatram, yogam, karanam
- Nalla neram, Gowri nalla neram, Abhijit, Rahu kalam, Yamagandam, Kuligai
- Vasthu direction: favourable, soolam, parigaram, 8-direction compass
- Amavasai 🌑 / Pournami 🌕 / observances marked in cells + monthly summary
- Festivals derived from Tamil date + thithi rules
- Dark mode, offline, zero permissions, persistent debug signing key
