# Issue #9: FR-02 Search and filtering by keyword, category and date

Owner: Başak Uran · Branch: `issue-9-search`

## AI prompts

<!-- Agents: append one block per prompt below, oldest first. Never edit or delete earlier prompts. -->

_Prompts 1-19 were added by the agent: the hook did not run in this session._

### Prompt 1

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 22:23

> simdi bir dersimin projesi için daha yine gihubdan projeyi çekip üzerinde kendi issuelarımızı tamamlayıp githuba koyucaz. herke ayrı branchte çalışmış sanırım onun için benim issualrı da ayrı branchlerde çalışmamız gerekebilir. github reposunu nasıl paylaşabilirim seninle. private sanırım ama linkini koyayım: https://github.com/ardasaritas/487-project.git

**Result:** Cloned the repo and read `AGENTS.md` and issues #9-#13. Proposed the order #9, #10, #11, #12. No code changed.

### Prompt 2

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 22:25

> android studioya nasıl bağlıcam githubımı ve prjeyi oraya nasıl koyucam

**Result:** Explained connecting GitHub to Android Studio and cloning the project. No code changed.

### Prompt 3

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 22:33

> The project is using an incompatible version (AGP 9.4.1) of the Android Gradle plugin. Latest supported version is AGP 8.13.0
> See Android Studio & AGP compatibility options.

**Result:** Android Studio was too old for AGP 9.4.1. Advised updating it and not changing the AGP version. No code changed.

### Prompt 4

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 22:34

> bir şey indirmeden çözülemiyor mu

**Result:** Explained building from the terminal with `gradlew` as an alternative. No code changed.

### Prompt 5

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 22:36

> Quail 4 sunu indirsek rabbit 3 yerine

**Result:** Confirmed that Quail 4 supports AGP 9.4. No code changed.

### Prompt 6

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 22:39

> @"/mnt/user-data/uploads/38f2a17b-LabGuide1.pdf" su laba göre Quail 4 hangisini indireyim. bir sürü versionı var sitesinde

**Result:** Recommended Quail 4 2026.1.4 Patch 1, which Lab Guide 1 allows. No code changed.

### Prompt 7

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 22:49

> tama syncledi sonraki step neydi

**Result:** Implemented issue #9: `PaperDao.search`, `likePattern`, `DateRange`, search text and date state in `PapersViewModel`, the search field, filter button and active-filter chips on Discover, and `FilterBottomSheet` with `MaterialDatePicker`. Added unit and DAO tests. Owner: build it, run the tests and try it on the emulator; none of that could run in the agent's environment.

### Prompt 8

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 22:55

> terminal kodlarını ver

**Result:** Gave the change as a patch file with the Git commands to apply, commit and push it. No app code changed.

### Prompt 9

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 22:57

> viyadotte@BasakMac 487-project % git apply --3way "$HOME/Downloads/issue-9-search.patch"
> error: can't open patch '/Users/viyadotte/Downloads/issue-9-search.patch': No such file or directory

**Result:** Explained how to find the patch file. No code changed.

### Prompt 10

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 22:58

> simdi ben anlamadım sen direkt issue 9 un kodunu android studio üzerinden düzenlemedin mi, erişimin yok mu yoksa açalım

**Result:** Got access to the local project folder and wrote the issue #9 files into it on `issue-9-search`. Not committed or pushed.

### Prompt 11

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 22:59

> simdi erişim verdim sana ben android studio için

**Result:** Asked for screen access to Android Studio; the owner declined. No code changed.

### Prompt 12

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:01

> hayır sadece vscodedaki erişim kadar erişimin olsun. nasıl orada projeyi görebiliyor ve güncelleyebiliyorsun fazlası değil

**Result:** Confirmed that the agent only reads and edits files in the project folder. No code changed.

### Prompt 13

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:05

> BUILD SUCCESSFUL in 17s
> 39 actionable tasks: 17 executed, 22 up-to-date
> Configuration cache entry reused.
>
> Build Analyzer results available

**Result:** Recorded the successful build in the match report. No app code changed.

### Prompt 14

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:10

> Filtre butonundan bir alan ve tarih aralığı seçince bir şey çıkmıyor yani no papers match yoru search... çıkıyor da tarih aralığını yeterince geniş tuttum. uçak modu araması da alakasız ise onu eklemeyelim onu da göremedim

**Result:** Re-read the search code and found no clear bug. No code changed.

### Prompt 15

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:10

> hayır bence kod çalışmıyor ya da başka bir şey makale tarihleriyle alakasız yok tarihi baya geniş tuttum

**Result:** Gave steps to test the date and area filters one by one with an empty search field, because text, area and dates are combined with AND. No code changed.

### Prompt 16

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:13

> tamam filter doğru çalışıyor sorun yok

**Result:** The owner confirmed on the emulator that the filters work. Updated the match report.

### Prompt 17

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:30

> evet 9 u da derin scopeuna göre ve kodu simple anlaşılır student project seviyesinde düzenle.

**Result:** Simplified the branch to fit the syllabus. One `SearchFilter` object replaces the separate flows, `debounce` and `combine`. A dialog with a Spinner replaces the bottom sheet. Removed `FilterBottomSheet`, `LikePattern` and its test. Owner: build and test again.

### Prompt 18

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:34

> 9 un ismini sade olarak etiketleme normal bir isim olsun gözükmesin

**Result:** Gave the patch file and the commit message a normal name. No app code changed.

### Prompt 19

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:34

> git apply build/issue-9-sade.patch bu neydi

**Result:** Explained what a patch file and `git apply` are. No code changed.

## Match report

_Last updated 2026-12-19, branch `issue-9-search`._

### 1. Lecture / lab match

The agent had the syllabus and Lab Guide 1, not the other lab guides, so this compares topics and not code.

| Course topic (syllabus) | Where it is used |
|---|---|
| Week 4, 8: Edit Text, Spinner | search field, research area in the filter dialog |
| Week 5: event handling | text change and click listeners in `DiscoverFragment` |
| Week 6: dialog, View Binding | `showFilterDialog()` with `DialogFiltersBinding` |
| Week 10-11: database | `PaperDao.search` |

Not in the syllabus by name: ViewModel, `StateFlow` and `flatMapLatest`. They were already in `PapersViewModel` (#5, #6).

### 2. Requirements match

| Requirement | How this change satisfies it | Where (file) |
|---|---|---|
| FR-02 / AC: search title, abstract or author | `LIKE` on three columns | `PaperDao.kt` |
| AC: ~300 ms debounce | **Left out on purpose** to keep the code simple. Each letter searches the papers saved on the phone (83 now) | `PapersViewModel.kt` |
| AC: pick a category and a date range | Dialog (not a sheet) with Spinner and `MaterialDatePicker` | `DiscoverFragment.kt`, `dialog_filters.xml` |
| AC: filters combine | One query with `AND` | `PaperDao.kt` |
| AC: active filters as chips, cleared one by one or all | Two closable chips and "Clear all". The search text has its own clear icon | `fragment_discover.xml`, `DiscoverFragment.kt` |
| AC: works in airplane mode | Only Room is read | `PaperRepository.search` |
| AC: empty state | "No papers match your search…" | `DiscoverFragment.kt` |
| AC: survives rotation | The filter is in the ViewModel. An open filter dialog closes on rotation | `PapersViewModel.kt` |
| NFR-04: nothing on the main thread | Room runs `Flow` queries on its own threads | `PaperDao.kt` |
| AC: portrait / landscape / small and large screen | **Not tested yet** | n/a |

Different from the issue text: the search field is above the list, not in the toolbar, because `MainActivity` rebuilds the toolbar menu and that would close an open search.

Code of other stages that changed: `PapersViewModel`, `DiscoverFragment` and `fragment_discover.xml` (#4-#7). The header scrolls away with the list. `PaperDao.observeAll` and `observeByCategories` stay, but Discover uses `search` instead.

### 3. Graded-constraint check

- No `findViewById`, no Compose, no new dependency. New classes are in sub-packages. Texts are in `strings.xml`.

### 4. Build and test status

- Build and emulator: **not run yet** for this version. The earlier version was built and its filters were tested by Başak.
- Checked by the agent: the SQL on a SQLite database with three sample papers, Kotlin syntax (no type check), XML files and resource names.
- `PaperDaoTest`: updated, **not run**.

## What I must be able to explain in the demo

### How it works
1. The ViewModel has one `SearchFilter` with the text, the area and the dates.
2. Typing, the dialog and the chips only change this object, e.g. `setText()` uses `copy(text = ...)`.
3. When it changes, `flatMapLatest` starts a new Room query with the new values.
4. `PaperDao.search` finds the papers in SQL, and the list on the screen updates.
5. `showFilter()` shows the same filter as text and chips.

### Key files
- `data/model/SearchFilter.kt` and `DateRange.kt`: what the user chose.
- `data/local/dao/PaperDao.kt`: the `search` query.
- `ui/papers/PapersViewModel.kt`: keeps the filter and runs the search.
- `ui/papers/DiscoverFragment.kt`: search field, filter dialog and chips.
- `res/layout/dialog_filters.xml`: the dialog layout.

### Likely instructor questions (with short answers)
- **Q:** What does `LIKE '%' || :text || '%'` do?
  **A:** `||` joins texts, so "vision" becomes `%vision%`. `%` means any text, so the word can be anywhere. Upper and lower case do not matter for English letters.
- **Q:** What happens when the search field is empty?
  **A:** The pattern is `%%`, which matches every paper.
- **Q:** How do the three filters work together?
  **A:** They are joined with `AND`, so a paper must match all of them.
- **Q:** How can the user choose no date?
  **A:** Then we search from 0 to `Long.MAX_VALUE`, which includes every date.
- **Q:** Why do the filters survive a rotation?
  **A:** The Activity is created again, but the ViewModel is not destroyed.
- **Q:** Why `position - 1` for the Spinner?
  **A:** Position 0 is "All", so the first area is at position 1.
- **Q:** What does `flatMapLatest` do?
  **A:** When the filter changes, it stops listening to the old query and starts the new one.

### Live change I could make on request
- Also search by arXiv ID: add `OR arxivId LIKE '%' || :text || '%'` inside the first brackets of `PaperDao.search`.
- Oldest papers first: change `DESC` to `ASC` in `PaperDao.search`.
- Search only in titles: remove the two `OR` lines in `PaperDao.search`.
