# Issue #4: Paper list and details screens, arXiv link and custom app icon

Owner: Işık Dönger · Branch: `issue-4-paper-list`

## AI prompts

<!-- Agents: append one block per prompt below, oldest first. Never edit or delete earlier prompts. -->

### Prompt 1

- **Tool:** Claude Code (Claude Sonnet 5.5)
- **By:** Işık Dönger
- **Time:** 2026-12-14 20:30 (added by the agent: the hook logs nothing on this machine)

This prompt was written by another Claude Code session that handed the task over. The one local folder path at the end is replaced with `[local path]`.

> Background (from the session that started this one):
> Android (Kotlin, View Binding, Room) course project; the user, Işık, owns issues 3 and 4. Issue 3 (personal library) is half done and blocked on issue 4's `PaperAdapter`. Its work is UNCOMMITTED in another worktree on branch `issue-3-personal-library`, so you will not see it: do not implement swipe, sound or collections. It adds `ui/common/UiState.kt`, `ui/common/SwipeToBookmarkCallback.kt`, `util/SoundPlayer.kt`, drawables `ic_add`, `ic_more`, `ic_bookmark_add`, `ic_bookmark_remove`, and entries in `strings.xml`, `dimens.xml` (`item_spacing`, `touch_target`, etc.) and `colors.xml`. To limit merge conflicts, avoid those file and resource names for different content, and append your resources in separate blocks. Issue 3 will reuse `PaperAdapter` (a `ListAdapter<PaperEntity, ...>`) in its Bookmarks tab, so keep it independent of `DiscoverFragment`.
>
> Machine notes: the course materials path is in `.agent-local.md` at the root of the main checkout (not copied into worktrees). Set `JAVA_HOME` to `C:\Program Files\Android\Android Studio\jbr` and `ANDROID_HOME` to `%LOCALAPPDATA%\Android\Sdk`; the emulator AVD is `Pixel_5`. The `UserPromptSubmit` logging hook currently logs nothing on this Windows machine (being fixed in a separate session), so add prompt blocks to the AI log yourself if they are missing.
>
> Task:
> Build GitHub issue #4 (FR-04: paper list and details screens, arXiv/PDF links, custom app icon). Read `AGENTS.md` fully first, then `gh issue view 4`, which is the spec. Work on a branch named `issue-4-paper-list` cut from an up-to-date `origin/main`.
>
> Done means the issue's acceptance criteria are met, `./gradlew assembleDebug` passes, the screens are checked on the emulator (portrait, landscape, light, dark), and `docs/ai-log/issue-4.md` has this prompt, its result, the demo notes and the match report. Do not push or open a PR without the user's permission.
>
> Shared notes folder for this group of sessions (outside the repo; read siblings' notes there, leave hand-over notes or large findings there instead of pasting them into messages): [local path]

**Result:** Added `PaperAdapter`/`PaperViewHolder`, `PapersViewModel`, the Discover list, `PaperDetailActivity` with arXiv / PDF / bookmark / read / share buttons, and a new adaptive app icon with WebP fallbacks. Build, tests and emulator checks passed. Owner should review the code and the notes below before pushing.

### Prompt 2

- **Tool:** Claude Code (Claude Sonnet 5.5)
- **By:** Işık Dönger
- **Time:** 2026-12-14 (added by the agent: the hook logs nothing on this machine)

> What is arXiv

**Result:** No files changed. Explained what arXiv is, its paper IDs and categories, and how the app uses them.

### Prompt 3

- **Tool:** Claude Code (Claude Sonnet 5.5)
- **By:** Işık Dönger
- **Time:** 2026-12-14 (added by the agent: the hook logs nothing on this machine)

> Change the app name then push and create the pr.

**Result:** Changed `app_name` in `strings.xml` to "Research Paper Tracker", rebuilt, then pushed `issue-4-paper-list` and opened the PR. Owner should review the PR and tick the issue checklists before merging.

## Match report

**1. Lecture / lab match**

| Part | Course example | Same | Different, and why |
|---|---|---|---|
| Adapter and ViewHolder | `RecyclerView_FirstEx` (`CustomRecyclerAdapter`) | ViewHolder wraps the item binding; `onCreateViewHolder` inflates it; `onBindViewHolder` fills it | `ListAdapter` + `DiffUtil` instead of `RecyclerView.Adapter` + `ArrayList` (required by the issue; no course example uses it). ViewHolder is in its own file, not `inner` |
| Row click | `WEEK10_2_RecyclerView_InterfaceEx` | the adapter reports clicks through an interface | the listener is a constructor parameter, not `con as ...`, so any screen can use the adapter |
| Second layout later (#8) | `RecyclerViewMultipleLayout_Ex` | not used yet; #8 adds `getItemViewType` | only the list layout here |
| Opening the details screen | `MoviesApplication` (`Intent` + `putExtra` to `MovieDetails`) | explicit intent with an extra | the extra is only the arXiv id and the data is read from Room |
| Loading data | `WEEK12_RoomDB_LiveData` (screen observes Room) | the screen updates itself when the table changes | `ViewModel` + `Flow` instead of `LiveData` (`AGENTS.md`) |
| Open link, share, app icon | none found in the course materials | standard Android `ACTION_VIEW`, `ACTION_SEND`, adaptive icon | required by the issue |

**2. Requirements match**

| Requirement / acceptance criterion | How it is satisfied | Where |
|---|---|---|
| All papers in a RecyclerView with `ListAdapter` + `DiffUtil` | list from `observeAll()`, newest first | `ui/papers/PaperAdapter.kt`, `DiscoverFragment.kt` |
| Row shows title, authors, date, category chip; View Binding | `ItemPaperListBinding` | `item_paper_list.xml`, `PaperViewHolder.kt` |
| Tap opens details with all metadata and PDF link (FR-04) | explicit intent with `arxivId` | `ui/details/`, `activity_paper_detail.xml` |
| Open on arXiv, Open PDF, Share | `ACTION_VIEW`, `ACTION_SEND` | `PaperDetailActivity.kt` |
| Bookmark / read update Room and the list | ViewModel calls the repository; the `Flow` updates both screens | `PaperDetailViewModel.kt` |
| Custom adaptive icon, round / squircle / themed | background, foreground and monochrome vectors | `drawable/ic_launcher_*.xml`, `mipmap-anydpi/` |
| `mipmap-mdpi` … `xxxhdpi` contain the new icon | 48 to 192 px WebP, square and round | `mipmap-*/` |
| Two or more Material components | `MaterialCardView`, `Chip`, `MaterialToolbar`, `MaterialButton`, progress indicator | layouts |
| Recognisable name on the home screen | app name is "Research Paper Tracker" (the launcher shortens it under the icon) | `values/strings.xml` |
| Portrait, landscape, small and large screens | scrolling details, wider margins from `sw600dp` | `values-sw600dp/dimens.xml` |
| No database work on the main thread (NFR-04) | `Flow` reads, `suspend` writes | ViewModels |

Not covered: only the light and dark colors of this stage; a squircle launcher was not selectable on the emulator (the art stays inside the adaptive safe circle). No `UiState` class: it is added by #3, so the list uses `null` for loading and #11 can switch over.

**3. Graded constraints:** no `findViewById`; no new classes in the root package; nothing blocking on the main thread; no new library; UI text, colors and sizes are in resources (the vector icons use a placeholder fill that is always tinted).

**4. Build and test**

- `./gradlew clean assembleDebug`: passed. An incremental rebuild sometimes fails in `kspDebugKotlin` with "Number of loaded files in snapshots differs"; `clean` fixes it.
- `lintDebug`: 2 warnings. A newer AGP is available (old), and `UseCompoundDrawables` on the title row (kept: the bookmark icon has its own description).
- `testDebugUnitTest` and `connectedDebugAndroidTest`: passed.
- Emulator (Pixel 5, API 34): list, details, bookmark and read reflected in the list and kept after force-stop, both URLs (logged temporarily), share sheet text, portrait, landscape, light, dark, launcher icon, themed icon.
- Small and large screens: simulated by changing size and density (720x1280, 1600x2560), not on separate devices.
- The page itself was not loaded in Chrome (it stopped at Chrome's first-run terms screen).

## What I must be able to explain in the demo

### How it works
- `DiscoverFragment` collects `PapersViewModel.papers`, a `StateFlow` over `repository.observeAll()`, and hands each new list to `PaperAdapter.submitList()`.
- `ListAdapter` compares old and new lists with `DiffUtil` and redraws only the changed rows.
- Tapping a row starts `PaperDetailActivity` with the arXiv id as an Intent extra.
- `PaperDetailViewModel` reads the id from `SavedStateHandle` and observes that one paper.
- Bookmark / Mark read write to Room. Room emits again, so the details screen and the list both update; nothing is refreshed by hand.

### Key files
- `ui/papers/PaperAdapter.kt`: creates rows, `DiffUtil`, click interface.
- `ui/papers/PaperViewHolder.kt`: puts one paper into one row.
- `ui/papers/PapersViewModel.kt`, `DiscoverFragment.kt`: the list screen.
- `ui/details/PaperDetailActivity.kt`, `PaperDetailViewModel.kt`: the details screen and its intents.
- `util/PaperFormatter.kt`: date and "A, B, C et al.".
- `res/layout/item_paper_list.xml`, `activity_paper_detail.xml`, `view_category_chip.xml`.
- `res/drawable/ic_launcher_*.xml`, `res/mipmap-*/`: the icon.

### Likely instructor questions (with short answers)
- **Q:** What are RecyclerView's three parts?
  **A:** The Adapter creates and fills rows, the ViewHolder keeps one row's views, the LayoutManager places them. Rows that scroll off screen are reused for new data.
- **Q:** Why `ListAdapter` + `DiffUtil` instead of `notifyDataSetChanged()`?
  **A:** It finds what changed (same `arxivId`? same contents?) on a background thread and redraws only those rows, with animations.
- **Q:** Why does `bind` set every view, even the "Read" label?
  **A:** A recycled row still shows the previous paper.
- **Q:** How does the details screen get its data?
  **A:** Intent extra (`arxivId`) → `SavedStateHandle` → ViewModel → repository → DAO `Flow`.
- **Q:** Why does the data survive rotation?
  **A:** The Activity is recreated but the ViewModel is kept.
- **Q:** Explicit vs implicit intent?
  **A:** Explicit names the class (`PaperDetailActivity`). Implicit names an action (`ACTION_VIEW`, `ACTION_SEND`) and Android picks the app.
- **Q:** Why `repeatOnLifecycle(STARTED)`?
  **A:** Collection stops while the screen is hidden and restarts when it is visible again.
- **Q:** What is an adaptive icon, and why the density folders?
  **A:** Separate background and foreground layers that each launcher cuts into its own shape; the monochrome layer is used for themed icons. mdpi to xxxhdpi are the same icon at 48 to 192 px so no screen has to scale a bitmap badly.

### Live change I could make on request
- Show 2 authors instead of 3: change `MAX_LIST_AUTHORS` in `util/PaperFormatter.kt`.
- Show the arXiv id under the title: add a `TextView` to `item_paper_list.xml` and set it to `paper.arxivId` in `PaperViewHolder.bind`.
