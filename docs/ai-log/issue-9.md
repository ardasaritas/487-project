# Issue #9: FR-02 Search and filtering by keyword, category and date

Owner: Başak Uran · Branch: `issue-9-search`

## AI prompts

<!-- Agents: append one block per prompt below, oldest first. Never edit or delete earlier prompts. -->

_Prompts 1-16 were added by the agent: the hook did not run in this session._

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

## Match report

_Last updated 2026-12-19, branch `issue-9-search`._

### 1. Lecture / lab match

- Only **Lab Guide 1** (Kotlin basics) was available to the agent. What matches: functions with default parameters, nullable types and `if` expressions.
- Room, RecyclerView, dialog and chip code follows the code already in this repo (#2, #3, #6). **Still to compare** with the Room and dialog lab guides.

### 2. Requirements match

| Requirement | How this change satisfies it | Where (file) |
|---|---|---|
| FR-02 / AC: search title, abstract or author, ~300 ms debounce | `LIKE` on three columns; `debounce` on the text | `PaperDao.kt`, `LikePattern.kt`, `PapersViewModel.kt` |
| AC: sheet with category and date range | `BottomSheetDialogFragment`, area chips, `MaterialDatePicker` | `ui/search/FilterBottomSheet.kt` |
| AC: filters combine | One query with `AND`; `combine` of three flows | `PaperDao.kt`, `PapersViewModel.kt` |
| AC: active filters as chips, cleared one by one or all | Two closable chips and "Clear all". The search text has its own clear icon | `fragment_discover.xml`, `DiscoverFragment.kt` |
| AC: works in airplane mode | Only Room is read | `PaperRepository.search` |
| AC: empty state | "No papers match your search…" | `DiscoverFragment.showPapers` |
| AC: survives rotation | State is in the activity's ViewModel; the date picker listener is added again | `PapersViewModel.kt`, `FilterBottomSheet.kt` |
| NFR-04: nothing on the main thread | Room runs `Flow` queries on its own threads | `PaperDao.kt` |
| AC: portrait / landscape / small and large screen | **Not tested yet** | n/a |

Different from the issue text: the search field is above the list, not in the toolbar, because `MainActivity` rebuilds the toolbar menu and that would close an open search.

Code of other stages that changed: `PapersViewModel`, `DiscoverFragment` and `fragment_discover.xml` (#4-#7). The header now scrolls away with the list. `PaperDao.observeAll` and `observeByCategories` stay, but Discover uses `search` instead.

### 3. Graded-constraint check

- No `findViewById`, no Compose, no new dependency. New classes are in sub-packages. Texts are in `strings.xml`.

### 4. Build and test status

- Build: **BUILD SUCCESSFUL** in Android Studio on Başak's Mac (2026-12-19 23:05).
- Checked by the agent: the SQL on a SQLite database with three sample papers, Kotlin syntax (no type check), XML files and resource names.
- `LikePatternTest` and the new `PaperDaoTest` tests: written, **not run**.
- Emulator: Başak confirmed that the filters work (2026-12-19 23:13). Rotation, landscape, large screen and airplane mode are **not confirmed yet**.

## What I must be able to explain in the demo

### How it works
- Typing calls `PapersViewModel.setQuery()`. `debounce` waits until there is no new letter for 300 ms.
- The filter sheet uses the same ViewModel (`activityViewModels`) and sets the area and the dates.
- `combine` joins the text, the area codes and the dates. `flatMapLatest` stops the old Room query and starts a new one.
- `PaperDao.search` filters in SQL and returns a `Flow`, so the list also updates after a sync.

### Key files
- `data/local/dao/PaperDao.kt`: the `search` query.
- `data/local/LikePattern.kt`: "vision" becomes "%vision%"; escapes `%` and `_`.
- `data/model/DateRange.kt`: first and last day.
- `ui/papers/PapersViewModel.kt`: filter state and the `papers` flow.
- `ui/papers/DiscoverFragment.kt`: search field, active chips, empty message.
- `ui/search/FilterBottomSheet.kt`: area chips and the date picker.

### Likely instructor questions (with short answers)
- **Q:** What does `LIKE '%vision%'` do?
  **A:** `%` stands for any text, so it finds "vision" anywhere. `LIKE` ignores upper and lower case for English letters.
- **Q:** How can a filter be optional in one query?
  **A:** `:fromDate IS NULL OR publishedDate >= :fromDate`. When the date is null the first part is true, so the filter does nothing.
- **Q:** Why `debounce`?
  **A:** Without it every letter starts a database query. With it there is one query after a 300 ms pause.
- **Q:** `combine` and `flatMapLatest`?
  **A:** `combine` gives a new value when any filter changes. `flatMapLatest` switches to the new query and cancels the old one, so old results cannot arrive late.
- **Q:** How are dates stored and compared?
  **A:** As milliseconds at midnight UTC. `MaterialDatePicker` returns the same form, so they are compared directly and both days are included.
- **Q:** Why do the filters survive a rotation?
  **A:** The ViewModel is not destroyed when the Activity is recreated.
- **Q:** Why does search work offline?
  **A:** It only reads the papers saved in Room.

### Live change I could make on request
- Also search by arXiv ID: add `OR arxivId LIKE :pattern ESCAPE '!'` inside the first brackets of `PaperDao.search`.
- Change the waiting time: `SEARCH_DELAY_MS` in `PapersViewModel`.
