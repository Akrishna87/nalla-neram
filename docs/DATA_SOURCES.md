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
  Fixed Gregorian days (Christmas 25 Dec, national days) are exact;
  Easter/Good Friday use the Gregorian computus. Islamic festivals
  (Ramzan, Bakrid, Muharram, Islamic New Year, Milad-un-Nabi) use the
  tabular Islamic calendar, with Ramzan/Bakrid/Milad shifted one day
  to match India observance (2026: 21 Mar / 28 May / 26 Jun Muharram);
  moon sighting can shift them. Jain festivals (Mahavir Jayanti =
  Chaitra Shukla Trayodashi, Paryushana/Samvatsari around Bhadrapada
  Shukla Chaturthi, Jain Diwali on Deepavali) are thithi-window
  approximations. Cell pictures are emoji from the phone font, not
  copied calendar artwork. Chandra Darisanam = Prathamai after
  Amavasai; Vasthu Naal = 8 fixed Tamil dates (Chithirai 10, Vaikasi
  21, Aadi 11, Avani 6, Aippasi 11, Karthigai 8, Thai 12, Maasi 22);
  Agni Nakshatram approx 4-28 May; Varalakshmi = Friday before the
  Avani Pournami; Navaratri = Sep-Oct Prathamai, Saraswati/Ayudha
  +8 days, Vijayadasami +9 days. All labelled approx where derived.
- All computed on-device, offline. No external data fetched.
- Karinaal: commonly printed 35 fixed Tamil-month days (Chithirai
  6,15; Vaikasi 7,16,17,24; Aani 1,6; Aadi 2,10,20; Avani 2,9,28;
  Purattasi 16,29; Aippasi 6,20; Karthigai 1,10,17; Margazhi 6,9,11;
  Thai 1,2,3,11,17; Maasi 15,16,17; Panguni 6,15,19); lists vary.
- Subamuhurtham (approx): weekday not Tue/Sat, thithi
  2/3/5/7/10/11/13 of either paksham, nakshatram in
  Rohini/Mrigasheersham/Magam/Uthiram/Hastham/Swathi/Anusham/Moolam/
  Uthiradam/Thiruvonam/Revathi, avoided yogams and Vishti karanam
  excluded, karinaal excluded. Reference marker only.
