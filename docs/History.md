# سَحَر V.0.30.1
Standalone Java Android project. Linux, JDK 17 or 21, Python 3, Android SDK platform 35 and build-tools 35.0.0. Set ANDROID_HOME to your SDK path.
Run bash build.sh to generate a test-signed APK. No Gradle or API keys required. The script creates a local development key. A different signing key requires uninstalling the existing test app first, which clears settings. Use a dedicated private release key for publication.
Run tests from this directory

    mkdir -p tmp
    javac -d tmp src/Plan.java src/Book.java tests/*.java
    java -cp tmp app.injaz.musahar.Check
    java -ea -cp tmp app.injaz.musahar.BookTest

The timing tests cover calculations only. Test on physical devices before relying on the alarm. The attached Arabic plan describes the exact scope and the future connected service.

Offline reader
- assets/quran.txt is the verbatim Tanzil Uthmani 1.1 download (https://tanzil.net). Retain its full copyright block and attribution.
- Page numbers from https://api.alquran.cloud/v1/quran/quran-uthmani, chapter names from https://cdn.jsdelivr.net/npm/quran-json@3.1.2/dist/quran.json
- Amiri Quran from Google Fonts, license in assets/OFL.txt.
- Verify glyph rendering, alarm interaction, date rollover and preferences on Android devices before release.

Run bash test.sh for the full JVM suite including missed days, prayer quotas and family ranges. Android permissions, UI, network playback and alarm lifecycle require device tests.
Network is used on demand for MP3Quran audio and Al Quran Cloud ar.muyassar. Tafsir responses are cached in the private app cache. An external share sheet sends selected text or PNG only when the user completes sharing.

Version 0.5 includes separate native Android interface tests in ui-tests/Ui.java. Run from the project root with a built Musahar.apk, JUnit 4.13.2 and Robolectric 4.14.1 with SDK 34 native graphics. These tests use synthetic times, permissions and enabled sound. They exercise navigation and alarm scheduling, not physical wakeup. The standard test.sh script only runs the platform-independent tests.

Version 0.6.1 defaults to online RPC on the independent Musahar project. A publishable client key is included. The optional local Wi-Fi mode is retained. The live_test.py script creates temporary sessions against the configured backend. Run from the project directory with python3 server/live_test.py pair or group. See Update-061.md for operation and testing limits.

Version 0.7 — Quran reader
- Long press a word for sharing, audio, explanation or bookmark. Single taps do nothing. The share icon also opens whole-page and daily progress cards. PNG previews use 1080×1920. Save uses Android's document picker. Sharing uses a temporary URI grant with read access. Old cached PNG files are removed after 24h on the next export.
- See version 0.22 for continuous chapter playback. See version 0.23 for background playback.
- Test with two physical phones before release. Check network latency, media focus during alarms, changing reciters, long-verse PNG and receiving app compatibility. Test-signed APK.

Version 0.8 — سَحَر
App label changed while keeping app.injaz.musahar and the existing preferences. The mutual alarm feature retains its own name. Tests use Robolectric native Android graphics.
- The remembrance tab rotates 30 original reflections by device-local calendar day. These are editorial prompts, not hadith or attributed quotations. There are no extra daily notifications.
- Each built-in remembrance, the wake-up text, the reflection and each successfully loaded ar.muyassar interpretation can be previewed, saved or shared. The interpretation is fetched on demand from Al Quran Cloud and cached on the device. Buttons remain disabled for missing text. A connection is needed for uncached interpretations.
- New green/gold images have a variable height to suit text length. Page, verse and progress cards retain the 9:16 format with an app footer. Storage access remains via a read-only content URI or the Android file picker. No automatic posting.

## Version 0.9 — Seasonal interface
The default is year-round. LocalDate.now() uses the device zone, with dates changing at local midnight. Season.at uses the Android ICU Umm al-Qura calendar at UTC noon for that civil date, with an optional local calendar correction in the range -1 to +1 day. It does not receive local moon sighting announcements. This is a display preference only, never applied to the actual clock or the alarm schedule.
- Default daily screen includes Fajr, custom hour, night prayer, nap and optional suhoor.
- All of Ramadan uses the lantern theme and primary suhoor action.
- Shawwal 1–3 uses the Fitr theme. Dhu al-Hijjah 10–13 uses the Adha theme. The first day has a manually timed Eid wake-up shortcut.
- On other dates, the friends group is presented as الفزعة المتبادلة. Existing memberships, previously set alarms and reading data use the same keys.
- The reader retains its dark page background. The accent follows the active season. Share card templates stay consistent.
- ui-tests/Ui.java exercises the seasonal decisions across a full civil year. It also tests one-day adjustments and alarm modes. Run bash test.sh for the independent regression suite.

## Version 0.10 — Direct reading and online Hijri date
- Open the last page and saved verse from the main shortcut, main navigation or remembrance tab. The reader provides named chapters, daily plan and home controls. Tap the chapter/page heading to jump. Credits moved to Settings → About → Sources and licenses. Shared references retained.
- The Hijri display fetches https://api.aladhan.com/v1/gToH/DD-MM-YYYY?calendarMethod=UAQ via HTTPS in the foreground, in a background thread. Only the civil date and calendar method are sent, with no location or app identifier. The service sees normal network metadata. A date anchor uses the response Date and Age adjusted for the device zone, plus elapsed realtime. A mismatched date gets one followup. Replies are checked against the requested civil date, method, day range, and local Umm al-Qura conversion within two days. The validated calendar day is cached. A fresh app process rechecks time. Errors use the cached day or offline ICU conversion. Failed attempts are throttled to five minutes. An existing one-day sighting adjustment remains available. This does not set the phone clock, reschedule alarms or change the local daily progress reset.
- ui-tests/calendar.json contains the AlAdhan UAQ reply for Dec 24, 2026. The UI tests run offline with that fixture and include both direct reader entry points, resuming from adhkar, rejecting mismatched dates and methods, and calendar fallback.

## Version 0.11 — Sahar sharing
A single 1080×1920 template follows the active app palette across verse, page, daily goal, wisdom, dhikr and tafsir exports. The header reuses the home scene for the selected season. Dense text uses a compact header and adaptive type to leave more room for reading. Only the content and source are shared along with the Sahar signature. Sharing and saving still use the existing Android chooser and document picker.
The native graphics tests generate four seasonal examples of 94:5, a long verse, a full page, a progress card and short and long text examples. No audio, calendar source or alarm changes.

## Version 0.12 — Share images and About
- Removed source lines and website addresses from exported images. Verse and tafsir headings identify the surah and verse. The daily progress date is preserved. The bottom signature is the app name.
- Developer credit and selectable contact number are in Settings → About. They are never passed to the share renderer. Credits and license links remain accessible under About. Quran text and original license notices in the assets are unchanged.

## Version 0.13 — Contact the developer
Settings → About displays the developer's English signature. Tap the number to request a WhatsApp conversation, with WhatsApp Business and an HTTPS handler as fallbacks. No message is sent by the app. Long press copies the number. Native graphics tests check the English name, the ACTION_VIEW destination and the clipboard. Actual chat availability requires a registered WhatsApp account on a real device.

## Version 0.14 — Sahar launcher identity
The original PNG and scalable SVG are in branding/. The Android adaptive icon uses a navy background and a two-tone vector foreground in res/drawable/sahar_mark.xml. It supports round masks and a themed monochrome layer on Android 13+. Foreground services and reminders use a separate transparent status vector. No signing key is included.

## Version 0.15 — Sahar logo in the app
The launcher symbol now sits beside the name on the regular and active alarm home screens, and beside the app signature in every image export. Brand.java draws the same geometry in memory. A new launcher start uses a silent 890 ms entrance with a gradual star reveal. A tap dismisses it. An active or imminent alarm, saved-state recreation, notification launches and disabled system animators bypass the entrance. No audio is added.

## Version 0.16 — رسالة اليوم
Daily selection uses the device calendar, starting Dec 24, 2026 and repeating after 1,000 civil days. The main screen, remembrance menu and notification open the same reader. Notifications are opt-in, rescheduled after each alert, reboot, timezone/time change and app replacement. Android can defer inexact alarms. The daily reminder never changes the wake alarm. Quran explanation is available per verse on demand via the existing cached tafsir service.

assets/daily.tsv contains 1,000 distinct offline entries. Q = 800 verse/passage references to the unmodified Quran asset, H = 100 sayings of the Prophet from Sahih al-Bukhari, A = 5 sayings of companions preserved in that collection, S = 2 scholarly sources, W = 28 original reflections, R = 30 original reassurance notes and D = 35 original supplications. W, R and D are editorial, not prophetic quotations. The app displays sources under عن الرسالة. Card footers carry app branding, not external URLs.

server/daily.sql is the applied migration for the existing Musahar backend. Its public role has SELECT only under RLS. Daily.sync requests the whole ordered daily plan on first foreground use per device day and at the alert if needed. No personal values are added to that request. A validated list replaces the local schedule atomically. Invalid responses retain the previous list. This is a curated schedule rather than a live language model. The service has two original overrides at zero-based slots 5 and 33. The owner can publish reviewed short original reflections by updating reflection only on W rows. To change which reviewed entries are scheduled, replace the full permutation in one database transaction. Do not put hadith or quotations in the reflection field. New religious texts require review and a new bundled corpus. If deadlines are missed the notification can show cached wording. ui-tests/daily.json is the real schedule snapshot used for offline tests. 

## Version 0.17
The reader balances whole words at the current font size and width. Its fixed player sits outside the scrolling page. The RTL back arrow and system back return to the screen that opened the reader. The reader17 Android test covers page 118 at five text sizes and three widths, tap and hold, and return navigation.

## Version 0.18
Fixed RTL toolbar. The left chevron advances, the right chevron returns. The central bookmark toggles today's page credit without changing the scroll position or page. The title opens the synchronized slider and page field.

## Version 0.19
The home, prayer alarm, settings, friends, reader shortcuts, dhikr, daily message and reading plan screens share seasonal icons and navigation. Reciter 5 is Yasser Al-Dosari (EveryAyah Yasser_Ad-Dussary_128kbps). Existing reciter IDs 0–4 remain unchanged. Playback needs internet. The nav19 test checks picker selection, preference restoration and source URL, and back navigation from sections 4–10. Test network playback on physical devices before publishing.

## Version 0.20
The four offline collections use the supplications in Hisn al-Muslim 1–4 and 75–111. Source files https://www.hisnmuslim.com/api/ar/1.json, /27.json and /28.json. The fields in assets/adhkar.tsv are group, persistent counter id, Hisn number, default target, heading, text or @chapter:first:last and a reading note. Zero means end of chapter. Text for Quran ranges comes from the original local Quran. Hisn 93 shares 92's morning selector. The daily 96 appears once. Existing counter IDs are preserved. Hisn 104 uses one recitation given the grading on Abu Dawud 5045. The adhkar20 test checks totals, old keys, undo, wake navigation, verse ranges and reassembly of long cards.

## Version 0.21
Morning, evening and bedtime alerts are opt-in, use the phone's time zone and keep distinct alarm and notification identities. The schedule is restored on reboot, app update and clock changes. The OS may delay delivery without exact alarm access. Android 13+ needs notification permission. Settings and Adhkar open the same schedule. The dark palette remains the default. The light preference persists locally for all seasons. Shared image templates retain their original branding.
The Android tests alerts21 and appearance21 cover notification destinations, scheduling, cancellation, permission fallback, light and dark preference switching and screen rendering. Validate device power management on physical phones before production.

## Version 0.22
The six existing reader IDs now map to full chapter streams. Timings use https://www.mp3quran.net/api/v3/ayat_timing?surah=1&read=123 with each chapter 1–114 and read IDs 123,118,112,102,245,92 respectively. Each file has 114 rows of verse start times in milliseconds. AudioStore uses the corresponding MP3Quran CDN folders. No audio files are embedded. The active recording stays alive when the chapter continues across a page. Version 0.23 automatically starts the next available consecutive chapter. Selecting a different page manually stops playback.
Use the download icon on the reader dock for a single chapter or the reader's remaining chapters. A foreground data-sync service writes to private files, checks length, header and duration, and commits by atomic rename. Stopping retains completed chapters. Restarting retries the unfinished chapter from the beginning. Completed files take priority over the network until deleted or app data is cleared. Playback runs in a separate foreground service as of version 0.23.
Test continuous22 covers all timings, page transitions and local routing. download22 exercises storage with simulated HTTP and a stand-in duration check. Supply -DaudioDir=... for actual chapter samples named by the AudioStore identifiers. Physical-device playback, seek accuracy and a full 114-file download remain device checks.

## Version 0.23
Playback owns MediaPlayer, MediaSession, audio focus, wake lock and a mediaPlayback foreground notification. Reader screens follow the session when visible. Use the play button to pause and resume, or hold it to end playback. Manual page changes stop the current recording. A system force stop ends playback. An alarm or unplugging headphones pauses playback.
For local playback, open the download icon and choose saved chapters. This starts a local-only session. The download-only toggle also restricts ordinary playback. No network fallback occurs in that mode. The original six storage folders are unchanged.
Additional MP3Quran read IDs in order are 53 (Abdul Basit murattal, r3), 86, 54, 31, 30, 5, 76, 20, 231 and 10925 (Ayman Suwayd, teaching edition). Timing files reader6 through reader15 were generated from the same v3 endpoint as in 0.22. Reader 14 has 91 chapters. A dash marks unavailable chapters. Playback stops on unavailable chapters and at the end of An-Nas.
Run Ui.catalog23 and Ui.service23 with the other Robolectric tests. These use simulated media playback. Check lock screen controls, headset events and manufacturer power management on physical devices.

## Version 0.24
Prayer times use Batoul Apps adhan-java 1.2.1 (lib/adhan.jar under MIT, see assets/adhan-license.txt). Calculated locally in the phone time zone using foreground location fixes or manual city. Saved coordinates are used between launches. An individual notification is scheduled for the next prayer and restored at time changes, reboot and app update. Exact alarm permission can reduce delays. Choose matching calculation method and Asr preference for local practice. Compare with your mosque.
Ruqyah uses the selected reader's chapters 1, 112, 113 and 114, sharing existing private offline storage. The recording set uses the same playback service as the Quran.
The inside-only option removes both wake notification actions and guards existing actions. Android system controls remain available. Test alarm volume, timings and location on physical devices.

## Version 0.25
Fajr uses the four owner-supplied MP3s in res/raw/wake0–3. The previous adhan files were removed. Confirm rights to distribute these recordings and the spoken material before publishing.
The main Ruqyah track is bundled for offline use. Its 17 Quran passages (60 verses) follow Ruqyah.ranges. Alafasy recitation from https://everyayah.com/data/Alafasy_128kbps/ followed by Hisn Muslim 146, 147, 148 and 243 from https://www.hisnmuslim.com/audio/ar/ and a spoken explanation including two invocations from https://binbaz.org.sa/fatwas/18771 (Nour 94613). Selection also references https://binbaz.org.sa/fatwas/6865. Other reciters retain the four-surah option. Export uses Android's document picker.
City names use a local proximity estimate for nine cities and Android Geocoder for other coordinates. Geocoder may use a network service. The app does not append location or time zone to friend invitations.

## Version 0.26
Alarm sound and vibration loop without an app timeout until dismissal or snooze. Android can redeliver the current alarm intent on service restart. The stored time is checked before restarting. Force-stop, shutdown, audio settings and system restrictions can interrupt playback.

## Version 0.27
The alarm uses Android AlarmClock, a foreground playback service independent of the task, looping audio, retry on playback error and optional full-screen notification. Enable exact alarms and notifications. Test with a locked screen before relying on it. Force-stop, power off, muted alarms, and vendor battery settings can interrupt delivery.
The Quran-only track ends after An-Nas. supp17 through supp20 are separate Hisn Muslim files and supp21 contains the explanation. The main audio and text export buttons are limited to the verses.
Daily selections use Friday and the Hijri calendar. A date-specific choice overrides suggestions for that day. The reset option restores the automatic selection. Seasonal reflections are app-authored and Quran references use the local book.

## Version 0.28
The offline search index in assets/lookup.tsv is aligned in verse order with assets/quran.txt. The source for simple Arabic search, revelation type, juz and hizb quarter is https://api.alquran.cloud/v1/quran/quran-simple-clean . Initial surah basmalas outside numbered verse text are omitted from the search keys and verse-only text sharing. The existing Uthmani reading data is unchanged. Finder supports numeric references, surah names and phrases with or without diacritics. Short tap toggles reading controls, long press opens verse tools. The home card displays the device time and the next prayer separately. No new permissions.

## Version 0.29
Daily message selection now uses eight category cards with full text, searchable by author or content. The 1,000-row sync table stays separate from 25 additional attributions in assets/sayings.tsv. Seasonal entries are inserted into their matching categories. Categories rotate independently of their size. Friday, seasonal suggestions, and date-specific manual selections take priority. The reset action clears only the current override.

## Version 0.30
The nine daily message categories include 100 individual verses, 50 original reflections, 30 reports from companions and 50 from the early Muslims. The old 1,000-row synchronization table is retained to preserve server IDs. Messages.library ignores all its Q rows. Only assets/curated.tsv supplies Quran selections. Seasonal prompts reuse those references. The F entries are editorial reflections linked to the same verses. The full Quran remains unchanged.

## V.0.30.1
The app reads a full snapshot of the nine categories via sahar_catalog_301. For a fresh database apply server/messages301.sql then server/seed301.sql once. Both have already been applied to the current project. Earlier clients keep the original v1 feed. Maintain the new catalogue in public.sahar_messages_v301. Only publish reviewed rows. Set published=true for visible content. For Q and F, source and author hold decimal surah and ayah numbers. Replace a Q reference in the same transaction to preserve exactly 100. For all kinds follow the seed format. The content of Quran verses comes from the local mushaf. A and H use Bukhari numbers. No user history is uploaded.

A validated connection triggers refresh during the process lifetime. While foregrounded the app also checks hourly after success and retries failed checks after one minute. Android schedules a persisted 12-hour network job subject to system restrictions. Fetches within 30 seconds of success reuse the current snapshot. A successful sync replaces the private cache only after validation, including per-category minimum counts and Quran bounds. The embedded data remains an offline fallback. Normalized Arabic text and verse references identify duplicates. Automatic rotation remembers shown messages until the relevant pool (including seasonal pools) is exhausted. Manual picks override the day.
Run ui-tests/SyncTest.java with Robolectric alongside Ui.java. Pass -Dlive=true for the optional endpoint check.
