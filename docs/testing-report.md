# Device testing report

Research Paper Tracker · CTIS487 · 2026-2027 Fall

## 1. Test setup

| | |
|---|---|
| Tool | Firebase Test Lab (Spark plan) |
| Test type | Robo test: a robot opens the app and taps through the screens by itself |
| App file | `app-debug.apk` |
| App version | 1.0 (`versionCode` 1) |
| Commit | `f9a42c1` on `main` (all issues #2–#12 merged) |
| Date | 21.12.2026, 01:45 and 02:16 (Türkiye time), two runs |
| Locale and orientation | English (United States), portrait |
| Run link | [First run](https://console.firebase.google.com/project/paper-tracker-6c340/testlab/histories/bh.2de5aab6d164c4fd/matrices/5487714346341451308) (only team members can open it) |

The app needs Android 14 (API 34) or newer, so only physical devices with API 34–36 were chosen.

The first run had 5 devices. One of them was skipped, so a second run added one more device.

![Summary of the first run](images/testing/summary.png)

## 2. Devices and results

| # | Device | Android | Result | Robo time | Actions | Activities | Screens |
|---|---|---|---|---|---|---|---|
| 1 | Samsung Galaxy A26 5G | 16 (API 36) | ✅ Passed | 4 m 58 s (time limit) | 111 | 9 | 65 |
| 2 | Samsung Galaxy A13 | 14 (API 34) | ⏭️ Skipped | – | – | – | – |
| 3 | Samsung Galaxy A06 | 15 (API 35) | ✅ Passed | 4 m 55 s (time limit) | 87 | 8 | 53 |
| 4 | A38 (Firebase id `OP5759L1`) | 14 (API 34) | ⚠️ Failed | 46 s | 1 | 2 | 2 |
| 5 | Samsung Galaxy A05s | 15 (API 35) | ✅ Passed | 4 m 59 s (time limit) | 83 | 9 | 44 |
| 6 | Samsung Galaxy A56 5G (Firebase id `a56x`), second run | 15 (API 35) | ✅ Passed | 5 m (time limit) | 106 | 8 | 61 |

**Total:** 5 real devices ran the test: 4 passed, 1 failed. 1 more device was skipped by Firebase.

![Devices of the first run](images/testing/devices.png)

### Notes per device

- **Galaxy A26 5G, A06, A05s, A56 5G:** Robo used the app until the 5-minute limit and found no crash. "Timed out" means the time limit was reached, not an error.
- **Galaxy A13:** Firebase did not run the test. Its message: "App architecture or requested options are incompatible with this device." Skipped runs do not count as a test.
- **A38:** The app started and showed the Discover list. Then a system dialog of the phone's carrier, "Vodafone settings and apps", opened on top of our app. After that Robo did only one action and stopped after 46 seconds. Firebase marked the run as failed. **The exact cause is not confirmed yet:** the Logs tab of this device shows whether our app crashed.

## 3. What Robo visited (sitemaps)

The sitemap is the path Robo took through the app. Each box is a screen it saw.

| Galaxy A26 5G | Galaxy A06 | Galaxy A05s | Galaxy A56 5G | A38 |
|---|---|---|---|---|
| ![](images/testing/galaxy-a26-sitemap.png) | ![](images/testing/galaxy-a06-sitemap.png) | ![](images/testing/galaxy-a05s-sitemap.png) | ![](images/testing/galaxy-a56-sitemap.png) | ![](images/testing/a38-sitemap.png) |

Robo statistics of each device:

![Galaxy A26 5G](images/testing/galaxy-a26-stats.png)
![Galaxy A06](images/testing/galaxy-a06-stats.png)
![Galaxy A05s](images/testing/galaxy-a05s-stats.png)
![Galaxy A56 5G](images/testing/galaxy-a56-stats.png)
![A38](images/testing/a38-stats.png)

## 4. Problems found and fixes

| Problem | Device | Fix |
|---|---|---|
| Run marked as failed after a carrier dialog covered the app | A38 | Not fixed yet. First the logs must show if our app crashed. If it did not crash, the dialog is part of the phone and not of our app. |
| Test skipped: "incompatible with this device" | Galaxy A13 | No change in the app. The Galaxy A56 5G was tested instead. |

## 5. Limits of this test

- 4 of the 5 tested devices are from one brand (Samsung).
- All runs were in portrait and in English. Landscape, tablets and dark mode were checked on the emulator during development, not in Test Lab.
- Robo taps randomly. It does not check that every feature gives the right result.

## 6. Conclusion

The app was installed and used on 5 real devices with Android 14, 15 and 16. On 4 of them Robo used the app for 5 minutes, visited 44–65 screens and found no crash. The run on the A38 stopped after a carrier dialog appeared. Its logs still have to be checked.
