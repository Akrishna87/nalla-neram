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
  tabular Islamic calendar, which matches the Tamil Nadu government
  holidays of 2025 and 2027; Ramzan and Bakrid 2026 are shifted a day
  to match that year's list. Moon sighting can shift them. Jain festivals (Mahavir Jayanti =
  Chaitra Shukla Trayodashi, Paryushana/Samvatsari around Bhadrapada
  Shukla Chaturthi, Jain Diwali on Deepavali) are thithi-window
  approximations. Cell pictures are emoji from the phone font, not
  copied calendar artwork. Chandra Darisanam = Prathamai after
  Amavasai; Vasthu Naal = 8 fixed Tamil dates (Chithirai 10, Vaikasi
  21, Aadi 11, Avani 6, Aippasi 11, Karthigai 8, Thai 12, Maasi 22);
  Agni Nakshatram approx 4-28 May; Varalakshmi = last Friday before
  the Shravana Pournami; Navaratri = Ashvina Prathamai, Vijayadasami =
  Ashvina Dasami in the afternoon, Saraswati/Ayudha the day before.
  All labelled approx where derived.
- Published dates the festival rules are tested against (read 30 Dec
  2026): Tamil Nadu government holidays 2025 (officeholidays.com), 2026
  and 2027 (dtnext.in); prokerala.com festival tables 2020-2033 for
  Deepavali, Navaratri, Vijayadasami, Karthigai Deepam, Thai Poosam,
  Panguni Uthiram, Maasi Magam, Krishna Jayanthi, Buddha Pournami,
  Raksha Bandhan (Avani Avittam), Akshaya Tritiya and Varalakshmi;
  timeanddate.com for Guru Pournami; livechennai.com and goodreturns.in
  for Varalakshmi 2026. Known differences: Panguni Uthiram 2033 (12 Apr
  published), Krishna Jayanthi 2031 and 2032 and Akshaya Tritiya 2026
  (a day earlier in some lists).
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
