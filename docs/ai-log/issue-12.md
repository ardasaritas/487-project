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
| AC: tested on at least 5 real devices, rubric "Testing report [5]" | **Not done yet** | `docs/testing-report.md` |
| AC: report exported to PDF | **Not done yet** | n/a |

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
