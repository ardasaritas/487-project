# Issue #8: FR-08 Display preferences: grid layout and a remembered list/grid toggle

Owner: Arda Sarıtaş · Branch: `issue-8-grid-toggle`

## AI prompts

<!-- Agents: append one block per prompt below, oldest first. Never edit or delete earlier prompts. -->

### Prompt 1

- **Tool:** Claude Code (Claude Opus 5.5), project thread on the Mac
- **By:** Arda Sarıtaş
- **Time:** 2026-12-16 17:32 (added by the agent: the hook logged this prompt in `general.md` as Prompt 7, because the branch was still `main`)

> lets work on the next issue

**Result:** Added the grid layout `item_paper_grid.xml` (with the same ⋮ options button as the list row) and a second view type in `PaperAdapter` (`PaperListViewHolder` / `PaperGridViewHolder`). Added a list/grid toolbar button in `MainActivity`, the choice saved in `data/prefs/DisplayPreferences.kt`, `PaperLayout` to switch `LinearLayoutManager` ↔ `GridLayoutManager`, and span counts in `values*/integers.xml`. Discover and Library use the same choice. Unit test `ViewModeTest`. Owner: check the grid card on the emulator in portrait, landscape, and on a tablet.

### Prompt 2

- **Tool:** Claude Code
- **By:** ardasaritas
- **Time:** 2026-12-16 17:39

> <wake reason="mention" current-time="2026-12-16T14:39:02Z">
>   <project id="chan_01BwVnDyNH7wXLYgxQ7fXWPR" type="project">
>     <thread ts="cmsg_01BwVnDyNH7wXLYgxQ7fXWPRWwUFy8rvi9oNNnvTQyw6oA">
>       <message trigger="true" from="human" trust="principal" author-id="user_01GhYmjS3gLyK2gfqrL6brCx" id="cmsg_01BwVnDyNH7wXLYgxQ7fXWPR5y7RPk74QYiXUEQ6qN6YwJ" sent-at="2026-12-16T14:39:02Z" mention="true">push open pr then you can merge</message>
>     </thread>
>   </project>
>   <system-note>If one quick read gets you the answer, just answer. Otherwise, before any other tool, instead of a reaction, send one `reply` of at most 20 words saying your first step without restating the message, so the person is not left waiting.</system-note>
> </wake>

**Result:** Pushed `issue-8-grid-toggle`, opened the PR (Closes #8) and squash-merged it into `main` at the user's request. Emulator checks were not run before the merge; owner: run them on `main`.

## Match report

_Last updated 2026-12-16, branch `issue-8-grid-toggle`._

### 1. Lecture / lab match

- **Two layouts in one adapter (WEEK11_RecyclerViewMultipleLayout_Ex, `CustomRecycleAdapter`):** same structure: `getItemViewType()` returns a type number, `onCreateViewHolder()` inflates a different `*Binding` per type, there is one ViewHolder class per layout, and `onBindViewHolder()` checks the holder's type before binding. Differences: the course example picks the layout by position (even / odd rows), while we pick it from the user's choice (all rows list or all rows grid). We use `ListAdapter` + `DiffUtil` (from #4) instead of `RecyclerView.Adapter` + `ArrayList`, the ViewHolders are separate classes instead of `inner class`, and `when (holder) { is … }` replaces the `as` cast. The type numbers are named constants (`VIEW_LIST`, `VIEW_GRID`) instead of 12 and 3.
- **GridLayoutManager, resource qualifiers, SharedPreferences:** no course example in `~/ctis487` (lecture examples and LabGuide 1-10). We followed the Android docs. The course example's `LinearLayoutManager` setup is the starting point, and `PaperLayout` swaps it for a `GridLayoutManager`.

### 2. Requirements match

| Requirement | How this change satisfies it | Where (file) |
|---|---|---|
| FR-08, rubric "RecyclerView with two layouts [15]" | One `PaperAdapter`, two view types: `item_paper_list.xml` and `item_paper_grid.xml` via `getItemViewType` | `ui/papers/PaperAdapter.kt`, `PaperListViewHolder.kt`, `PaperGridViewHolder.kt`, `res/layout/item_paper_grid.xml` |
| AC: grid of Material cards next to the list | `MaterialCardView` with research-area strip, 3-line title, first author, date, bookmark icon, "Read" and the ⋮ button | `res/layout/item_paper_grid.xml` |
| AC: toolbar button toggles with the correct icon | `MainActivity` `MenuProvider`; icon shows the mode you switch to (`ic_view_grid` / `ic_view_list`); hidden on Downloads | `MainActivity.kt`, `res/menu/main_actions.xml` |
| AC: choice restored after restart | Saved in SharedPreferences; the StateFlow starts from the saved value | `data/prefs/DisplayPreferences.kt`, `ui/common/DisplayModeViewModel.kt` |
| AC: 2 columns on phones, 3+ in landscape / tablets | `R.integer.grid_span`: 2, `values-land` 3, `values-sw600dp` 3, `values-sw600dp-land` 4 | `res/values*/integers.xml`, `ui/papers/PaperLayout.kt` |
| AC: Library uses the same preference | `LibraryPapersFragment` (Bookmarks tab and collection screen) observes the same Flow | `ui/library/LibraryPapersFragment.kt` |
| AC: swipe behaviour in grid defined | Swipe **works** in grid: the same `ItemTouchHelper` (left/right) is attached, and a card swipes horizontally like a row | `ui/common/PaperListActions.kt` (unchanged) |
| NFR-01: consistent Material UI | Same card style, colors from theme attributes, sizes from `dimens.xml` | `item_paper_grid.xml`, `dimens.xml` |
| NFR-04: no network / DB on main thread | No new network or DB work. The preference is a tiny SharedPreferences read; writes use `apply()` (background) | `data/prefs/DisplayPreferences.kt` |
| AC: portrait / landscape / small and large screen | **Not tested yet**: Arda tests on the emulator | n/a |

### 3. Graded-constraint check

- View Binding everywhere (`ItemPaperGridBinding`, `ItemPaperListBinding`); no `findViewById` (0 in `app/src/main/java`).
- Still RecyclerView (no Compose / ListView). The adapter is unchanged as the single adapter for both screens.
- New classes in sub-packages: `data/model/ViewMode.kt`, `data/prefs/DisplayPreferences.kt`, `ui/common/DisplayModeViewModel.kt`, `ui/papers/PaperGridViewHolder.kt`, `ui/papers/PaperLayout.kt`. `PaperViewHolder` was renamed to `PaperListViewHolder`.
- Vector icons for the toggle; strings, dimensions and integers in resources; colors from the theme (works in dark mode).
- No new dependency.

### 4. Build and test status

- `./gradlew assembleDebug testDebugUnitTest lintDebug`: **BUILD SUCCESSFUL**, 14 unit tests, 0 failures (3 new in `ViewModeTest`). No new compiler warnings. Lint: only "newer version available" notes for existing dependencies; the one `RtlSymmetry` note on the grid card is intentionally ignored (see the comment in the layout).
- Emulator: **not run** (Arda tests on the emulator).

## What I must be able to explain in the demo

### How it works
- The toolbar button in `MainActivity` calls `DisplayModeViewModel.toggle()`, which saves the other mode (`LIST` / `GRID`) in SharedPreferences through `PaperRepository` → `DisplayPreferences`.
- `DisplayPreferences.observeViewMode()` is a `Flow` built with `callbackFlow` around a SharedPreferences listener. The ViewModel turns it into a `StateFlow` whose first value is the saved mode.
- Discover and Library collect that StateFlow. On each value, `PaperLayout.apply()` sets a `LinearLayoutManager` (list) or a `GridLayoutManager` with `R.integer.grid_span` columns, and sets `adapter.viewMode`.
- Setting `viewMode` calls `notifyItemRangeChanged`. RecyclerView asks `getItemViewType()` again, gets the other type, and `onCreateViewHolder()` inflates the other layout's binding.
- The column count comes from resources: Android picks `values-land` or `values-sw600dp` automatically, depending on the screen.
- The toolbar icon is redrawn (`invalidateMenu`) when the mode or the tab changes. It shows the mode you switch to, and is hidden on Downloads.

### Key files
- `ui/papers/PaperAdapter.kt`: one adapter, two view types (`VIEW_LIST`, `VIEW_GRID`), `viewMode` property.
- `ui/papers/PaperListViewHolder.kt` / `PaperGridViewHolder.kt`: bind a paper to each layout.
- `res/layout/item_paper_grid.xml`: the grid card.
- `ui/papers/PaperLayout.kt`: switches the layout manager and keeps the scroll position.
- `data/model/ViewMode.kt`: the two modes, `toggled()`, `fromName()`.
- `data/prefs/DisplayPreferences.kt`: saves and observes the mode.
- `ui/common/DisplayModeViewModel.kt`: activity-scoped StateFlow + `toggle()`.
- `MainActivity.kt`: the toolbar toggle (`MenuProvider`).
- `res/values*/integers.xml`: grid columns per screen type.

### Likely instructor questions (with short answers)
- **Q:** How does one adapter show two layouts?
  **A:** `getItemViewType()` returns `VIEW_LIST` or `VIEW_GRID`. RecyclerView passes that number to `onCreateViewHolder()`, which inflates `ItemPaperListBinding` or `ItemPaperGridBinding` and wraps it in the matching ViewHolder. RecyclerView keeps a separate recycle pool per view type.
- **Q:** What is the difference from the course's multiple-layout example?
  **A:** The course chose the layout by position (even / odd rows). We choose it from a setting, so all rows use the same type, and we use `ListAdapter` with `DiffUtil` instead of an `ArrayList` and `notifyDataSetChanged`.
- **Q:** `LinearLayoutManager` vs `GridLayoutManager`?
  **A:** The layout manager decides where rows go. Linear puts one item per row; Grid puts `spanCount` items per row. The adapter doesn't change, only the layout manager and the view type.
- **Q:** How does the column count change on tablets and in landscape?
  **A:** `R.integer.grid_span` has different values in `values`, `values-land`, `values-sw600dp` and `values-sw600dp-land`. Android picks the folder matching the current screen, so no `if` in code.
- **Q:** Where is the choice saved, and why not in Room?
  **A:** In SharedPreferences (`display_prefs`, key `view_mode`). It's one setting, not app data, so a key-value store is enough. Room is for papers and collections.
- **Q:** Why does the Library change when I toggle on Discover?
  **A:** Both screens observe the same SharedPreferences value through a `Flow`, so a change from either screen reaches both.
- **Q:** Does the swipe gesture work in grid mode?
  **A:** Yes. The same `ItemTouchHelper` is attached in both modes, and a grid card swipes left / right like a list row.

### Live change I could make on request
- 3 columns on phones: change `grid_span` to 3 in `res/values/integers.xml`.
- Staggered grid (cards of different heights): in `PaperLayout.apply()`, use `StaggeredGridLayoutManager(span, StaggeredGridLayoutManager.VERTICAL)` instead of `GridLayoutManager`, and remove `android:minLines="3"` from the grid title.
