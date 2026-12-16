# Issue #6: FR-03 Classification: group papers by research area with category chips

Owner: Arda Sarıtaş · Branch: `issue-6-classification`

## AI prompts

### Prompt 1

- **Tool:** Claude Code (Claude Opus 5.5), project thread
- **By:** Arda Sarıtaş
- **Time:** 2026-12-16 13:55 UTC (added by the agent: the prompt hook does not run in the cloud thread)

> let's work on the next issue

**Result:** Picked #6 (next stage-2 issue after #5, unblocked, and it blocks Başak's #9). Added `data/model/ResearchArea.kt` (arXiv code → readable area + top-level group), two Room queries in `PaperDao` (papers by category, paper count per category), a chip row on Discover (`PapersViewModel` uses `flatMapLatest`), and readable area names on list rows and details. Unit test `ResearchAreaTest`. Owner: review the area names in `strings.xml`.

### Prompt 2

- **Tool:** Claude Code (Claude Opus 5.5), project thread
- **By:** Arda Sarıtaş
- **Time:** 2026-12-16 14:05 UTC

> Chose "Push branch issue-6-classification" (decision card: "Approve one of these so your Mac can get the #6 code?")

**Result:** Pushed `issue-6-classification` (commit 9fd886c, no PR) so the Mac could fetch it, and started a build and emulator test run on the Mac. The prompt hook on the Mac had logged the test request in `issue-5.md` as Prompts 21-22. Those entries belong here, so they're summarized in this prompt.

### Prompt 3

- **Tool:** Claude Code (Claude Opus 5.5), project thread
- **By:** Arda Sarıtaş
- **Time:** 2026-12-16 14:11 UTC

> ok enough testing

**Result:** Stopped the Mac test run before it reported anything. Wrote the match report and marked the build and emulator checks as **not run**. Owner: run `./gradlew assembleDebug testDebugUnitTest` before the PR.

## Match report

_Last updated 2026-12-16, branch `issue-6-classification`._

**1. Lecture / lab match** (`/Users/ardasaritas/ctis487`)
- Room queries follow WEEK12_RoomDB_LiveData (`CustDAO`): an `@Dao` interface with `@Query` methods that return an observable list. Difference: we return `Flow` instead of `LiveData`, as in #2–#5, and add a `GROUP BY` / `COUNT(*)` query with a result class (`CategoryCount`).
- The screen observes the database and redraws (`observe` in `MainActivity` of WEEK12). Here `repeatOnLifecycle` + `collect` does the same job.
- No course example covers `Chip`/`ChipGroup` or `flatMapLatest`. Those follow the Material 3 and Kotlin Flow docs.

**2. Requirements match**

| Requirement | How this change satisfies it | Where (file) |
|---|---|---|
| FR-03 classification | Each arXiv code maps to a readable area and a top-level group. Unknown codes map to "Other" | `data/model/ResearchArea.kt` |
| AC: every dataset code maps, unknown = Other | Unit test lists all 41 codes in `tools/papers.json` | `ResearchAreaTest.kt` (**not run yet**) |
| AC: chip row with counts + "All" | `observeCategoryCounts()` → `observeResearchAreas()` → chips "Name (count)" | `PaperDao.kt`, `PaperRepository.kt`, `DiscoverFragment.kt` |
| AC: chip filters, "All" shows everything | `selectedArea` + `flatMapLatest` → `observeByCategories(codes)` / `observeAll()` | `PapersViewModel.kt` |
| AC: selection kept on rotation | Selection lives in the Activity-scoped ViewModel | `PapersViewModel.kt` (**not tested on emulator**) |
| AC: rows and details show readable name | Row chip, detail chips and a "Field" line | `PaperViewHolder.kt`, `PaperDetailActivity.kt`, `activity_paper_detail.xml` |
| AC: Material Chip/ChipGroup with theme; rubric "Material Design [2]" | `Widget.Material3.Chip.Filter` in a `ChipGroup` | `view_area_filter_chip.xml`, `fragment_discover.xml` |
| AC: portrait/landscape, small and large screen | `HorizontalScrollView` with a single-line chip row | **Not tested** |
| AC / NFR-04: no DB work on main thread | Room runs `Flow` queries off the main thread. No new blocking calls | DAO, repository |
| NFR-01 consistent UI | Same theme, dimens and string resources as #4 | layouts, `strings.xml` |

Differences from the issue: the issue suggests `observeByCategory(code)`, but this uses `observeByCategories(codes)` with `IN`, so one "Other" chip can cover several unknown codes. It also uses `selectionRequired = true`, so "All" or one area is always checked.

**3. Graded-constraint check**
- No `findViewById`. Chips are inflated with `ViewAreaFilterChipBinding`.
- New classes are in sub-packages (`data/model`, `data/local/entity`).
- Nothing blocks the main thread. Room `Flow`s run in the background.
- No new library.
- All text is in `strings.xml`, and spacing uses existing dimens. No hard-coded colors.
- No Room schema change, so no migration is needed.

**4. Build and test status**
- `./gradlew assembleDebug`, `testDebugUnitTest`, `lintDebug`: **not run**. arda stopped the Mac test run before it finished.
- Emulator checks (filtering, rotation, dark mode, refresh, swipe): **not run**.

**5. Question:** Do you want me to push this (branch `issue-6-classification`)?

## What I must be able to explain in the demo

### How it works
- arXiv gives each paper a code such as `cs.CV`. `ResearchArea` is an `enum class`: each entry holds the code, a string resource with the readable name ("Computer Vision") and a top-level `ResearchGroup` ("Computer Science"). `ResearchArea.fromCode()` looks the code up in a map; an unknown code returns `OTHER`.
- `PaperDao.observeCategoryCounts()` runs `SELECT primaryCategory, COUNT(*) AS paperCount FROM papers GROUP BY primaryCategory` and returns a `Flow<List<CategoryCount>>`. `CategoryCount` is not a table, just the two columns of the result.
- `PaperRepository.observeResearchAreas()` turns those rows into `ResearchAreaCount` (area, its codes, count), adds up codes that land in the same area (only "Other" can have several), and sorts biggest first.
- `PapersViewModel` keeps the tapped chip in `selectedArea: MutableStateFlow<ResearchArea?>` (null = All). `papers` = `combine(selectedArea, areas)` → codes → `flatMapLatest` → `observeAll()` or `observeByCategories(codes)`. `flatMapLatest` cancels the old Room query when a new chip is chosen.
- `DiscoverFragment` builds one Material filter `Chip` per area in a horizontally scrolling `ChipGroup` (`singleSelection`, `selectionRequired`, `singleLine`), "All" first, each labelled "Name (count)". Tapping a chip only calls `viewModel.selectArea()`; the list changes because the papers Flow emits.
- The ViewModel is shared with the Activity and survives rotation, so the same chip stays selected. After a refresh the counts update by themselves because the count query is a Room `Flow`.
- List rows and the details screen show the readable name; details also show the field (group). Room is still the single source of truth; no schema change, so no migration.

### Key files
- `data/model/ResearchArea.kt`: `ResearchArea` and `ResearchGroup` enums, `fromCode()`
- `data/model/ResearchAreaCount.kt`: one chip's data (area, codes, count)
- `data/local/entity/CategoryCount.kt`: result row of the GROUP BY query
- `data/local/dao/PaperDao.kt`: `observeByCategories(codes)`, `observeCategoryCounts()`
- `data/repository/PaperRepository.kt`: `observeResearchAreas()`, `observeByCategories()`
- `ui/papers/PapersViewModel.kt`: `areas`, `selectedArea`, `papers` with `flatMapLatest`
- `ui/papers/DiscoverFragment.kt`: `showAreaChips()`, `addAreaChip()`
- `res/layout/fragment_discover.xml`: `HorizontalScrollView` + `ChipGroup` above the list
- `res/layout/view_area_filter_chip.xml`: one filter chip (`Widget.Material3.Chip.Filter`)
- `ui/papers/PaperViewHolder.kt`, `ui/details/PaperDetailActivity.kt`, `activity_paper_detail.xml`: readable names, "Field" line
- `res/values/strings.xml`: all area and group names
- `app/src/test/.../data/model/ResearchAreaTest.kt`: every dataset code maps to an area, unknown → Other

### Likely instructor questions (with short answers)
- **Q:** Where does the mapping from `cs.CV` to "Computer Vision" happen?
  **A:** In the `ResearchArea` enum. `fromCode()` looks the code up in a map built once from `entries.associateBy { it.code }`; if it is not there it returns `OTHER`.
- **Q:** Why are the names string resources and not Kotlin strings?
  **A:** The rubric forbids hard-coded user-visible text, and resources can be translated. The enum stores the `@StringRes` id and the UI calls `getString()` / `setText(id)`.
- **Q:** How do the chips get their counts?
  **A:** A Room `@Query` with `GROUP BY primaryCategory` and `COUNT(*) AS paperCount`. Room maps the two columns to `CategoryCount` by name. Because it returns a `Flow`, the counts update after every refresh.
- **Q:** What does `flatMapLatest` do here?
  **A:** Every time the selected area changes it switches to a new Room query (`observeAll` or `observeByCategories`) and cancels the previous one, so only one query is observed.
- **Q:** Why is the selected chip kept on rotation?
  **A:** It is stored in the ViewModel (`MutableStateFlow`), which survives configuration changes. After rotation the fragment rebuilds the chips and checks the one in `selectedArea`.
- **Q:** Why `IN (:codes)` instead of `= :code`?
  **A:** The "Other" chip can stand for several unknown codes. Room expands a `List` parameter into `IN (?, ?, …)`.
- **Q:** Is any of this on the main thread?
  **A:** No. Room runs `Flow` queries on its own background executor; the grouping in the repository is a small in-memory step on the result.
- **Q:** What do `singleSelection` and `selectionRequired` do?
  **A:** Only one chip can be checked, and the checked chip cannot be unchecked by tapping it again, so "All" or one area is always selected.

### Live change I could make on request
- Add a new area name: add an entry in `ResearchArea.kt` (e.g. `DATABASES("cs.DB", R.string.area_cs_db, ResearchGroup.COMPUTER_SCIENCE)`) and the string in `strings.xml`.
- Sort chips by name instead of count: in `PaperRepository.observeResearchAreas()` replace the `sortedWith(...)` line, or hide the counts by changing `area_chip_label` to `%1$s`.
