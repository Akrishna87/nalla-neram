# Changelog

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
