# Issue #6: FR-03 Classification: group papers by research area with category chips

Owner: Arda Sarıtaş · Branch: `issue-6-classification`

## AI prompts

### Prompt 1

- **Tool:** Claude Code (Claude Opus 5.5), project thread
- **By:** Arda Sarıtaş
- **Time:** 2026-12-16 13:55 UTC (added by the agent: the prompt hook does not run in the cloud thread)

> let's work on the next issue

**Result:** Picked #6 (next stage-2 issue after #5, unblocked, and it blocks Başak's #9). Added `data/model/ResearchArea.kt` (arXiv code → readable area + top-level group), two Room queries in `PaperDao` (papers by category, paper count per category), a chip row on Discover (`PapersViewModel` uses `flatMapLatest`), and readable area names on list rows and details. Unit test `ResearchAreaTest`. Owner: review the area names in `strings.xml`.

## Match report

_pending: written after the build and emulator test_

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
