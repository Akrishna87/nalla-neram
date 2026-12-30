# Nalla Neram (நல்ல நேரம்)

Traditional Tamil wall-calendar style app: monthly sheet with Tamil
dates, daily panchangam, nalla neram and vasthu direction — for
Android, fully offline.

## What it shows

- **Wall-calendar sheet** (v2.0): blue header band
  "DECEMBER டிசம்பர் 2026" with ஸ்ரீ year name + Tamil months spanned,
  pastel weekday row (SUN ஞாயிறு …, Sunday red), white cells with gold
  borders, green Tamil date bottom-right, thithi small top-left.
  Festival/observance days show a big picture filling the cell
  (32sp emoji, e.g. 🎄 Christmas, 🪔 Karthigai Deepam, or drawn
  shapes ● Amavasai, ○ Pournami, ■ Ashtami, ▲ Navami, ★ Kiruthigai,
  🌙 Chandra Darisanam, ☀ karinaal; no animal emoji stands in for a
  god and Hindu marriage is not shown as a Christian bride/groom —
  Vinayagar (deity with crown, trunk and modakam), monthly
  Chathurthi (modakam plate), Murugan days (Vel), Hanuman (crown
  and mace), Pradhosham (Nandi before a Shiva lingam), Panguni
  Uthiram and subamuhurtham (Hindu couple: red/gold saree with
  thali, veshti/angavastram, garlands, kalasam) and Maattu Pongal
  (decorated cow, the cattle the festival honours) are hand-drawn
  figures) with the English
  date small at the top-right, like the printed sheet; plain days
  keep the huge centred purple date (red Sundays/major festivals).
  Viratha / subamuhurtham / karinaal corner boxes fill the empty
  lead/tail cells of the grid. All shapes and
  text are drawn in code; no copied calendar artwork.
- **Selected-day panel** under the calendar (no extra navigation):
  - Tamil date: month, day, 60-year cycle year name
    (e.g. Margazhi 5, Parabhava), weekday — in the selected language only
  - Panchangam at Chennai sunrise: thithi + paksham, nakshatram + padam,
    yogam, karanam, sunrise/sunset
  - **Nalla neram** morning/evening (wall-calendar table),
    **Gowri nalla neram** good periods computed from Chennai sunrise–sunset,
    Abhijit muhurtham
  - Rahu kalam, Yamagandam, Kuligai
  - **Vasthu direction for the day**: favourable direction, soolam
    (direction to avoid travel), parigaram, and an 8-direction compass
    (green ✓ favourable, red ✗ soolam)
  - Festivals/observances: Christmas, New Year, Republic/Independence
    Day, Gandhi Jayanti, Children's Day, Easter, Good Friday,
    Ramzan, Bakrid, Muharram, Milad-un-Nabi (Islamic, approx),
    Mahavir Jayanti, Paryushana, Samvatsari, Jain Diwali (Jain, approx),
    Bhogi, Pongal, Maattu/Kaanum Pongal, Tamil New Year, Aadi Perukku,
    Thai Poosam, Vaikunta Ekadasi, Karthigai Deepam, Panguni Uthiram,
    Maha Shivaratri, Vinayagar Chaturthi, Krishna Jayanthi, Navaratri,
    Saraswati/Ayudha Pooja, Deepavali, plus Amavasai, Pournami, Ekadasi,
    Pradosham, Sashti, monthly Chathurthi, Sankatahara Chaturthi,
    Ashtami, Navami,
    Kiruthigai, Visakam, Poosam, Thiruvonam — Chandra Darisanam, Vasthu Naal, Agni Nakshatram,
    Aadi Pooram, Varalakshmi, Chithra Pournami, Vaikasi Visakam,
    Aani Thirumanjanam, Vijayadasami — each with a big emoji/shape
    picture in the calendar cell, like the printed sheet
- **Day detail page**: tapping a date opens a full-screen page for
  that day — English + Tamil date, sunrise/sunset, thithi /
  nakshatram / yogam / karanam with approximate start–end times,
  nalla neram, gowri, abhijit, rahu / yamagandam / kuligai,
  festivals with drawn figures, viratham notes,
  subamuhurtham/karinaal markers and the vasthu compass — with
  previous/next day buttons; back returns to the same month and
  selected date. The summary and detail panel below the sheet
  remain, with an "Open full day details" button.
- **Settings (⚙)**: Auto/Light/Dark theme, four colour themes, text
  size, language and app version. Detail panel and monthly summary
  show Tamil and English together.
- **Monthly summary**: Amavasai / Pournami / Ekadasi / Pradosham /
  Sashti / Chathurthi / Sankatahara Chaturthi / Kiruthigai dates
  for the shown month
- **Language: தமிழ் / Tanglish / English** — selector under the header
  (மொழி). Applies everywhere: month/weekday names, Tamil months and
  60-year year names, thithi, nakshatram, yogam, karanam, gowri,
  festivals/observances, vasthu directions + compass, labels and
  calendar cells. Tanglish is Tamil in English letters
  (e.g. "Nalla Neram", "Rahu Kalam", "Amavasai", "Vadakku").
  Choice is saved on the phone; English is the default. Each mode is
  single-language: no bilingual/mixed labels (the blue sheet header
  stays bilingual like the printed calendar; clock times included —
  AM/PM, மு.ப./பி.ப., Kaalai/Maalai).
- Dark mode follows system for the detail panels; the calendar sheet
  stays paper-white/blue like a printed wall calendar. Zero
  permissions, no internet.

## Accuracy

- Tamil month starts from sidereal sankranti (Sun entering the sign);
  if after ~sunset, month counts from next day. Validated:
  14 Apr 2026 = Chithirai 1 Parabhava; 20 Dec 2026 = Margazhi 5.
- Thithi/nakshatram/yogam/karanam computed astronomically
  (Meeus approximations, Lahiri ayanamsa) at Chennai sunrise.
  20 Dec 2026 gives Ekadasi + Ashwini, matching published Chennai
  panchangam. Printed Vakya/Thirukanitham calendars may differ by
  minutes or occasionally a thithi boundary — reference only.
- Nalla neram / rahu kalam / yamagandam / kuligai / soolam use the
  standard weekday tables printed in Tamil calendars (calendars vary
  slightly). Gowri periods are eighths of the Chennai day.
- Festival dates marked "(approx)" are derived from thithi/Tamil
  month rules; confirm with a printed calendar for exact observance.
  Islamic dates use the tabular Islamic calendar (moon sighting can
  shift them by a day); Jain dates are
  lunar approximations (sangh calendars can differ by a day). Easter /
  Good Friday use the exact Gregorian computus.
- Karinaal uses the commonly printed 35-day Tamil-month list (some
  calendars differ by a day or two). Subamuhurtham markers use an
  approximate five-element screen (favourable weekday, thithi, one of
  11 marriage nakshatrams, no avoided yogam/Vishti karanam, not
  karinaal); printed calendars apply further rules.

## Build

Requires JDK 17 + Android SDK (platform 34, build-tools 34.0.0).
No Gradle, no dependencies — plain Java, UI in code.

```bash
bash build.sh          # -> build/nalla-neram-debug.apk
```

Unit tests (pure logic):

```bash
mkdir -p /tmp/nn-test
javac -encoding UTF-8 -d /tmp/nn-test \
  app/src/main/java/com/aravind/nallaneram/Astro.java \
  app/src/main/java/com/aravind/nallaneram/TamilCalendar.java \
  app/src/main/java/com/aravind/nallaneram/Panchangam.java \
  app/src/test/java/com/aravind/nallaneram/CalendarTest.java
java -cp /tmp/nn-test com.aravind.nallaneram.CalendarTest
```

## Signing

CI signs releases with a private key kept in the GitHub secrets
`RELEASE_KEYSTORE_B64` and `RELEASE_KEYSTORE_PASSWORD`. The older key in
`signing/` is public; `signing/lineage.bin` proves it handed over to the
private key, so Android 9+ installs the new APK over older versions.
Android 8 can't check that and still goes by the old key. Builds without
the secrets use the old key: for testing only, and they can't be
installed over a release on Android 9+.

## Install

Copy APK to Android phone (Android 8.0+), open from Files, allow
"install unknown apps", choose "Install anyway" if Play Protect warns.
Debug-signed, not a Play Store release.

## Structure

- `Astro.java` — Sun/Moon longitude, ayanamsa, Chennai sunrise/sunset
- `TamilCalendar.java` — Tamil solar calendar conversion, year names
- `Panchangam.java` — thithi/nakshatram/yogam/karanam, weekday tables,
  gowri, soolam/vasthu, festivals, and the `Strings` language tables
  (English / Tamil / Tanglish)
- `MainActivity.java` — calendar grid + selected-day detail UI
- `docs/` — data sources, roadmap
