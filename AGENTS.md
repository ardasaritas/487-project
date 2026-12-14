# AGENTS.md

Guidance for AI coding agents (Claude, Copilot, Cursor, Codex, Gemini …) working on this repository. Read this file fully before changing code.

## Project

**Research Paper Tracker**: a native Android app (Kotlin) for discovering, organizing and reading arXiv research papers.
CTIS487 Mobile Application Development, 2026–2027 Fall. Team: Arda Sarıtaş, Işık Dönger, Başak Uran.

**Deadline: 20.12.2026, 23:00** (Moodle closes; 20 point penalty if late). Code freeze on Sunday 20.12 except bug fixes.

### Requirements (from the proposal)

| ID | Requirement |
|----|-------------|
| FR-01 | Retrieve arXiv papers and metadata (title, authors, abstract, date, categories) |
| FR-02 | Search by keyword; filter by category and publication date |
| FR-03 | Classify papers into research areas by subject category |
| FR-04 | Paper details screen; open the arXiv page or PDF |
| FR-05 | Personal library: bookmark / unbookmark, collections, read / unread |
| FR-06 | Periodic background sync of paper metadata |
| FR-07 | Download PDFs for offline reading; open and delete them |
| FR-08 | Switch between list and grid views |
| NFR-01 | Usability: consistent Material Design UI |
| NFR-02 | Compatibility: different screen sizes and densities |
| NFR-03 | Persistence: library, reading state and downloads survive restarts |
| NFR-04 | Performance: network and sync never block the main thread |
| NFR-05 | Reliability: handle network failures, keep local data usable |
| NFR-06 | Maintainability: modular architecture (UI / data / network / background) |

## Graded constraints: never break these

The grade depends on these. Do not remove, replace or work around them, even if another approach looks simpler.

| Rubric item | Pts | Rule for agents |
|---|---|---|
| View Binding | 4 | `viewBinding = true`. **Never use `findViewById`**, Jetpack Compose or Kotlin synthetics. Every Activity, Fragment and ViewHolder uses its generated `*Binding` class. |
| RecyclerView with two layouts | 15 | One `PaperAdapter` serves **list** (`item_paper_list.xml`) and **grid** (`item_paper_grid.xml`) layouts via `getItemViewType`. Don't replace RecyclerView with Compose `LazyColumn` or a `ListView`. |
| Room | 15 | All local data (papers, bookmarks, collections, read state, local PDF paths) is stored with **Room**. Don't use SQLite directly, Realm or files for this data. |
| Retrofit parsing JSON | 15 | Paper metadata comes from a **JSON file hosted on jsonbin.io**, fetched with **Retrofit** and parsed by a converter. Don't call the arXiv XML API from the app. |
| Worker service | 5 | Background sync uses **WorkManager** (`CoroutineWorker`). Don't use a plain Service, AlarmManager or a coroutine loop. |
| Sound file | 5 | A sound in `res/raw/` plays on bookmark actions (`SoundPool`). |
| Gesture | 3 | Swipe to bookmark / remove (`ItemTouchHelper`). |
| Extra package | 3 | Code lives in sub-packages under the root package (see below). Never put new classes in the root package. |
| External library | 5 | At least one library that is **not** Volley, Picasso, Glide, Retrofit or Gson (planned: a PDF viewer). Never suggest one of those five to satisfy this item. |
| Material Design (2+ views) | 2 | Use Material 3 components (`MaterialToolbar`, `Chip`, `MaterialCardView`, `BottomNavigationView` …). |
| Custom app icon | 5 | Adaptive icon with `mipmap-mdpi`…`xxxhdpi` fallbacks. Don't revert to the default icon. |
| Multi-resolution images | required | Use vector drawables, or provide every density bucket. |
| Professional UI | 10 | Theme colors, `dimens.xml`, dark mode, loading / empty / error states. No hard-coded strings or colors. |
| Testing report | 5 | AWS Device Farm (or Firebase Test Lab) report in `docs/`. |
| Play Store steps | 5 | Documented in `docs/`; every member must know them. |

## Tech stack

- Kotlin, Android Views (XML layouts), **no Compose**
- AGP 9.x (Kotlin is built in, no separate `kotlin-android` plugin), Gradle 9.6 wrapper, version catalog in `gradle/libs.versions.toml`
- `minSdk 34`, `targetSdk` / `compileSdk 37`
- Room (via KSP), Retrofit + OkHttp, WorkManager, Coroutines + Flow, AndroidX Lifecycle (ViewModel), Material Components
- Add every new dependency to `libs.versions.toml` and reference it as `libs.…`. Don't hard-code versions in `build.gradle.kts`.

## Architecture and package layout

Root package: `com.example.paper_tracker_project_487`

```
data/
  local/        Room: AppDatabase, Converters, dao/, entity/
  remote/       Retrofit: ArxivApi, RetrofitClient, dto/ (+ mappers to entities)
  repository/   PaperRepository: the only class the UI talks to
  prefs/        SharedPreferences / DataStore (e.g. list vs grid)
  files/        PDF download / delete
  model/        Plain domain models (e.g. ResearchArea)
ui/
  papers/       Discover tab: list, adapter, ViewModel
  details/      Paper details
  library/      Bookmarks and collections
  downloads/    Downloaded PDFs
  search/       Search and filters
  reader/       In-app PDF reader (external library)
  common/       Shared UI: UiState, swipe callback, state views
worker/         WorkManager jobs and scheduling
util/           SoundPlayer, NetworkMonitor, helpers
```

Data flow: **jsonbin JSON → Retrofit (`data.remote`) → DTO → Entity → Room (`data.local`) → `PaperRepository` → ViewModel (`StateFlow`) → Fragment / Activity → RecyclerView.**

Rules:
- **Room is the single source of truth.** The UI observes Room `Flow`s. Network refreshes write into Room and never feed the UI directly. This is what makes offline mode (NFR-05) work.
- Network refreshes must **not** overwrite user fields (`isBookmarked`, `isRead`, `localPdfPath`).
- DAO reads return `Flow`. Writes and network calls are `suspend` and run on `Dispatchers.IO`, launched from `viewModelScope` or a `CoroutineWorker`. Nothing blocking runs on the main thread.
- Screens render a `UiState` (Loading / Success / Empty / Error).
- Keep the jsonbin bin **public** and never commit API keys, keystores or `local.properties`.

## Build and run

```bash
./gradlew assembleDebug          # build the debug APK
./gradlew installDebug           # install on a running emulator / device
./gradlew test                   # unit tests
./gradlew connectedAndroidTest   # instrumented tests (emulator required)
./gradlew lint                   # Android lint
```

Before opening a PR, `./gradlew assembleDebug` must pass with no errors. Test on an emulator in portrait and landscape, and in light and dark mode.

## Workflow

Work is split into stages, and each issue belongs to one stage and one owner:

| Stage | Days | Owner | Issues |
|---|---|---|---|
| 1: foundation | Mon–Tue | Işık | #2 setup and Room · #3 personal library · #4 list, details and icon |
| 2: data | Wed–Thu | Arda | #5 Retrofit · #6 classification · #7 WorkManager sync · #8 grid toggle |
| 3: features and quality | Fri–Sat | Başak | #9 search · #10 offline PDFs · #11 reliability · #12 UI polish and test report |
| Everyone | Sun | All | #13 Play Store steps, rehearsal, submission |

1. **Read the issue first.** Each issue's Technical approach, Acceptance criteria and Blocked by / Blocks sections are the spec. Stay within its scope. Respect "Out of scope".
2. **One branch per issue:** `issue-<number>-<short-name>`, e.g. `issue-5-retrofit`.
3. **Small commits** with clear messages. Never commit `build/`, `.gradle/`, `.idea/` or `local.properties` (see `.gitignore`).
4. **One PR per issue** into `main`, with `Closes #<number>` in the description. Don't push directly to `main`.
5. **Don't change another stage's code** without saying so in the PR. If a contract another issue relies on changes (an entity field, a DAO method, the JSON schema), update that issue too.
6. **Tick the acceptance criteria and the Definition of done** in the issue before merging.
7. New issues use the **Feature / task** template (`.github/ISSUE_TEMPLATE/`), with `stage-*`, `FR-*` / `NFR-*` and `rubric:*` labels.

## AI usage rules (course requirement)

AI tools are allowed, but **every prompt must be shown in the demo**, and **every member is questioned on any part of the project** and may be asked to change code live.

Agents must therefore:
- **Explain every change.** After editing, summarize in plain language what changed, why, which Android concept it uses (e.g. "DiffUtil compares old and new lists so only changed rows redraw"), and how to test it. A teammate must be able to answer questions on it without the agent.
- **Prefer simple, standard, readable code** over clever abstractions. No Hilt / Dagger, no multi-module setup, no Compose, no extra architecture layers beyond the ones above. Plain constructors or a simple singleton are fine.
- **Don't generate large unexplained blocks.** Work in steps the owner can follow and review.
- **Remind the owner to record the prompt** in the issue's **AI prompts used** table (tool, prompt, file, what was changed) and to fill in **What I must be able to explain in the demo**.
- **Never fabricate** test results, device lists or report data for the Device Farm report.
- Point out anything that could cost rubric points (see the table above) before making the change.

## Style

- Kotlin official style. 4-space indent. Meaningful names. No `!!` on network or DB data.
- All user-visible text goes in `res/values/strings.xml`, colors in `colors.xml` / the theme, sizes in `dimens.xml`.
- Icons are vector drawables in `res/drawable/`. Raster images need every density bucket.
- Layout names: `activity_*`, `fragment_*`, `item_*`, `view_*`, `bottom_sheet_*`. View IDs are camelCase so bindings read naturally.
