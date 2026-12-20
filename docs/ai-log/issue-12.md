# Issue #12: NFR-01 / NFR-02 Usability and compatibility: UI polish and test report

Owner: Başak Uran · Branch: `issue-12-ui-polish`

## AI prompts

<!-- Agents: append one block per prompt below, oldest first. Never edit or delete earlier prompts. -->

### Prompt 1

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:52 (added by the agent: the hook did not run in this session)

> tamam onları da tamamlayabilir miyiz hemen. sorun yoksa en son hepsini maine mergelicem

**Result:** Checked all layouts and resources, then fixed what was missing: theme colors, margins on tablets, large font size in the PDF reader. Removed the template tests and added the empty `docs/testing-report.md`. Owner: build, look at the screens, run the device test and fill in the report.

### Prompt 2

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:55

> 12 yi de yine scope a göre ve simple tuttun dimi. hepsini öyle yapacaksın tüm issueların

**Result:** Confirmed, and listed the parts that are not in the syllabus. No code changed.

### Prompt 3

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-20 00:00

> simdi 12 bitti mi bir yerden test etmek falan diyordun

**Result:** Explained the device test. No code changed.

### Prompt 4

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-20 00:09

> olayı anlamadım

**Result:** Explained the device test in simple words. No code changed.

### Prompt 5

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-20 00:23

> locate nerede bildirim gelmedi

**Result:** Showed where the APK file is. No code changed.

### Prompt 6

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-20 00:24

> burası güvenli bir site mi gmail hesabımı sordu

**Result:** Explained how to check the address of the Google sign-in page. No code changed.

### Prompt 7

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-20 00:26

> illa multiverifiaction eklmem gekerkiyor mu

**Result:** Explained that Firebase requires 2-Step Verification. No code changed.

### Prompt 8

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-20 00:34

> warning:
> Warning: Firebase Test Lab is deprecated and will be fully shut down on 30 September 2027. To maintain your testing workflows, you can migrate to the [Developer Device Platform](https://cloud.google.com/products/developer-device-platform?hl=en-GB&authuser=0) on Google Cloud. See the Developer Device Platform [migration guide](https://docs.cloud.google.com/developer-device-platform/device-run/migrate) and [FAQ](https://firebase.google.com/docs/test-lab/migrate-faq?hl=en-GB&authuser=0) for more details.

**Result:** Explained that the warning does not affect this test. No code changed.

### Prompt 9

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-20 00:35

> (screenshot: Robo test skipped on Pixel 5, API level 30)

**Result:** The app needs API 34, so that device cannot run it. No code changed.

### Prompt 10

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-20 00:35

> roo mu robo beta mı seçicem

**Result:** Advised the normal Robo test. No code changed.

### Prompt 11

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-20 00:36

> (screenshot: the "Run a Robo test" page)

**Result:** Explained where to upload the APK. No code changed.

### Prompt 12

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-20 00:39

> Physical ve API 34+ herhangi beş tanesi olur mu

**Result:** Explained how to choose five devices. No code changed.

### Prompt 13

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-20 00:46

> warning:
> Test quota exceeded: This project does not have enough quota to run this matrix.

**Result:** Explained the daily limit of the free plan. No code changed.

### Prompt 14

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-20 00:47

> api 34-36 arasıyla her telefonda nasıl tek api olucak

**Result:** Explained that each phone needs one API level. No code changed.

### Prompt 15

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-20 00:48

> (screenshot: A38, Lenovo Tab M11, Galaxy A15 5G, Xiaomi 14, Pixel 10a selected)
> böyle seçmiştim

**Result:** The choice is right, but the daily quota is used. The test will run later. No code changed.

### Prompt 16

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-21 01:42

> su firebase e koyduğumuz file ı terkar verebilir misin bulamıyorum

**Result:** Sent `app-debug.apk` again and showed its folder. No code changed.

### Prompt 17

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-21 01:46

> testi başlattım da ne zaman sonuç alırım

**Result:** Explained how long a Robo test takes. No code changed.

### Prompt 18

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-21 01:46

> amerikadan cihaz çalıştırıyorum da ben türkiyedeyim bir saat farkı yaratırmmı

**Result:** Explained that the device location does not affect the test. No code changed.

### Prompt 19

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-21 02:01

> testin sonuçlarını nasıl raporlıcam ve projede koyulması isteniyor mu isteniyorsa ne şekilde

**Result:** Explained what the report needs. No code changed.

### Prompt 20

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-21 02:02

> ben direkt sana firebase linkiniv ersem erişebiliyoru musun direkt sen hazırlasan hepsini

**Result:** Explained that the Firebase page needs the owner's Google sign-in. No code changed.

### Prompt 21

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-21 02:10

> (screenshots of the Test Lab summary and device list, four zip files with Robo results, and the Test Lab link)

**Result:** Filled in `docs/testing-report.md` from these results, added the images in `docs/images/testing/` and exported `docs/testing-report.pdf`. The cause of the A38 failure is not confirmed yet.

### Prompt 22

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-21 02:24

> (screenshot and sitemap of a second Robo run on one device)
> projeyi kapatmıştım su an runlamıyorum, sen güncel haini çekip sora bu cihazı da rapora ekleyerek sonra da raporu projeye ekleyerek repoya pushlar mısın. sonrasında da agent.md gibi ai related md dosyalarını kaldırarak projeyi submit etmeye hazır sekilde zip olarak ver.

**Result:** Added the Galaxy A56 5G run to `docs/testing-report.md` and the PDF, pushed the branch and merged it into `main`. Made a submission zip without the agent instruction files.

## Match report

_Last updated 2026-12-19, branch `issue-12-ui-polish`._

### 1. Lecture / lab match

The agent had the syllabus and Lab Guide 1, not the other lab guides. Course topics used: Material theming and files under the `values` folder (weeks 4-6).

### 2. Requirements match

| Requirement | Status | Where (file) |
|---|---|---|
| AC: Material 3 theme in light and dark mode | Dialogs, date picker and card borders now use our colors in both modes | `themes.xml`, `values/colors.xml`, `values-night/colors.xml` |
| AC: tablet and landscape look intentional | Same side margins on every list. Grid columns come from #8. No separate tablet layout for the details screen | `item_collection.xml`, `fragment_discover.xml` |
| AC: images are vectors or have every density | Checked: all icons are vectors, the app icon has mdpi to xxxhdpi | `res/drawable`, `res/mipmap-*` |
| AC: icons have content descriptions | Checked in all layouts. **Accessibility Scanner not run yet** | `res/layout` |
| AC: template leftovers and unused resources removed | Two `Example…Test` files removed. No unused resource found | `app/src/test`, `app/src/androidTest` |
| AC: tested on at least 5 real devices, rubric "Testing report [5]" | Firebase Test Lab, 5 real devices ran: 4 passed, 1 failed (A38, cause not confirmed); 1 more was skipped | `docs/testing-report.md` |
| AC: report exported to PDF | Done | `docs/testing-report.pdf` |

### 3. Graded-constraint check

- No new dependency and no Kotlin change. No `findViewById`, no fixed text or color in the layouts.

### 4. Build and test status

- Build, emulator and real devices: **not run yet**.
- Checked by the agent: XML files, resource names, unused resources.

## What I must be able to explain in the demo

### How it works
- All colors are in `colors.xml` and the theme gives them to the Material components. `values-night` has the same names with dark colors, so Android switches them by itself.
- Sizes are in `dimens.xml`. Tablets get wider margins from `values-sw600dp`.
- The test tool installs our APK on real phones, taps through the screens and reports crashes.

### Key files
- `res/values/themes.xml`, `res/values/colors.xml`, `res/values-night/colors.xml`
- `res/values/dimens.xml`, `res/values-sw600dp/dimens.xml`
- `docs/testing-report.md`

### Likely instructor questions (with short answers)
- **Q:** How does dark mode work?
  **A:** In dark mode Android reads `values-night/colors.xml` instead of `values/colors.xml`. The theme and the layouts do not change.
- **Q:** What does `sw600dp` mean?
  **A:** The smallest width of the screen is at least 600dp. That is usually a tablet.
- **Q:** How do you support different screen densities?
  **A:** Icons are vectors, which stay sharp at any size. The app icon has one file per density, from mdpi to xxxhdpi.
- **Q:** `dp` or `sp`?
  **A:** `dp` for sizes and margins. `sp` for text, because it also follows the font size the user chose.
- **Q:** Why test on real devices and not only on the emulator?
  **A:** Brands change Android, and screens, memory and speed are different.

### Live change I could make on request
- Change the main color: `primary` in `values/colors.xml` and `values-night/colors.xml`.
- Change the tablet margins: `paper_content_padding` in `values-sw600dp/dimens.xml`.
