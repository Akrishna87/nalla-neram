# Data sources & method

- Astronomy: Meeus low-precision Sun/Moon longitude series,
  Lahiri ayanamsa linear approximation. Chennai reference
  13.0827 N, 80.2707 E; NOAA sunrise/sunset approximation.
- Tamil calendar: month starts at sidereal sankranti; after ~18:00 IST
  counts from next day. Validated against known dates
  (14 Apr 2026 Chithirai 1 Parabhava; 20 Dec 2026 Margazhi 5).
- Weekday tables (nalla neram, rahu kalam, yamagandam, kuligai,
  soolam/parigaram, gowri sequences): standard tables printed in
  Tamil wall calendars / panchangam references; calendars vary slightly.
- Festivals: rule-based from Tamil month/day + thithi; lunar ones
  approximate. Confirm exact observance with a printed calendar.
- All computed on-device, offline. No external data fetched.
