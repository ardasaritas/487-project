# AGENTS.md

Guidance for AI coding agents (Claude, Copilot, Cursor, Codex, Gemini …) working on this repository. Read this file fully before changing code.

## First: course materials (every session)

Each teammate keeps the CTIS487 lab guides and lecture examples in a local folder. Agents use them so the code matches what the course teaches.

1. Look for **`.agent-local.md`** at the repo root. It's per-person and gitignored, so it's never committed.
2. **If it's missing** (first session on this machine), ask the user before doing anything else:
   > "Where is your folder with the CTIS487 lab guides and lecture examples? (absolute path, e.g. `~/ctis487`)"

   Check that the path exists, then create `.agent-local.md`:
   ```markdown
   # Local agent settings (not committed)
   course_materials: /absolute/path/to/ctis487
   ```
   If the user has no such folder, write `course_materials: none` and don't ask again.
3. **If it exists,** read `course_materials` and briefly scan that folder's structure (lab and lecture names) at the start of the session. In Claude Code, if reading outside the repo is blocked, ask the user to run `/add-dir <path>`.
4. **When implementing,** look in that folder first for an example of the same thing (View Binding, RecyclerView adapter, Room DAO, Retrofit service, WorkManager, SoundPool, gestures …) and follow its structure, naming and APIs, so the code looks like what was taught. Tell the user which example you based the code on, and log it in the prompt's **Result**.
5. **Don't copy lab code or UI verbatim.** The rubric requires the project to be "different than the lab guides", so reuse the patterns, not the screens or text.
6. Treat the folder as **read-only reference**. Never modify it, and never copy its files into this repo.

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
4. **One PR per issue** into `main`, with `Closes #<number>` in the description. Don't push directly to `main`. Before any push, show the match report and get the user's permission (see below).
5. **Don't change another stage's code** without saying so in the PR. If a contract another issue relies on changes (an entity field, a DAO method, the JSON schema), update that issue too.
6. **Tick the acceptance criteria and the Definition of done** in the issue before merging. The PR must include `docs/ai-log/issue-<number>.md` with no `_pending_` results.
7. New issues use the **Feature / task** template (`.github/ISSUE_TEMPLATE/`), with `stage-*`, `FR-*` / `NFR-*` and `rubric:*` labels.

## AI usage rules (course requirement)

AI tools are allowed, but **every prompt must be shown in the demo**, and **every member is questioned on any part of the project** and may be asked to change code live.

Agents must therefore:
- **Explain every change.** After editing, summarize in plain language what changed, why, which Android concept it uses (e.g. "DiffUtil compares old and new lists so only changed rows redraw"), and how to test it. A teammate must be able to answer questions on it without the agent.
- **Prefer simple, standard, readable code** over clever abstractions. No Hilt / Dagger, no multi-module setup, no Compose, no extra architecture layers beyond the ones above. Plain constructors or a simple singleton are fine.
- **Don't generate large unexplained blocks.** Work in steps the owner can follow and review.
- **Keep the AI log** (next section) without being asked. The team doesn't fill it in by hand.
- **Never fabricate** test results, device lists or report data for the Device Farm report.
- Point out anything that could cost rubric points (see the table above) before making the change.

## AI log (automatic, mandatory)

Every prompt and the demo notes for each issue live in **`docs/ai-log/issue-<number>.md`**, committed with the code. The issue number comes from the current branch (`issue-<number>-<short-name>`). If the branch has no issue number, use `docs/ai-log/general.md`. Format and examples: [`docs/ai-log/README.md`](docs/ai-log/README.md), [`docs/ai-log/TEMPLATE.md`](docs/ai-log/TEMPLATE.md).

For **every** prompt you receive, do the following:

1. **Log the prompt.**
   - **Claude Code:** the `UserPromptSubmit` hook (`.claude/hooks/log-prompt.sh`) has already appended it. Don't add it again.
   - **Every other agent** (Copilot, Cursor, Codex, Gemini …): before doing anything else, create the file from `TEMPLATE.md` if it's missing. Then append a block to the end of the `## AI prompts` section, before `## Match report`:
     ```markdown
     ### Prompt <n>

     - **Tool:** <your tool and model>
     - **By:** <git user.name>
     - **Time:** <YYYY-MM-DD HH:MM>

     > <the user's prompt, verbatim, every line prefixed with "> ">

     **Result:** _pending_
     ```
2. **Fill in the result.** When you finish, replace the latest `**Result:** _pending_` with 1–3 lines saying which files you changed and what you did, and whether the owner should review or change anything. Never edit or delete earlier prompts.
3. **Update the demo notes.** Keep `## What I must be able to explain in the demo` current for the whole issue, not only the last prompt:
   - **How it works:** the flow in plain language
   - **Key files:** each one with its role
   - **Likely instructor questions:** at least 5 questions with short, correct answers
   - **Live change I could make on request:** one or two small changes, with where to make them
4. **Commit the log** with the code change, in the same commit or PR.

Before the PR is opened, there must be no `_pending_` result left, and the demo notes must cover everything the issue added. The PR description links the log file. The issue's **AI prompts used** and **demo** sections just point to it.

## Before every push: match report and permission (mandatory)

After implementing a feature, and **before any `git push` or PR**, ALWAYS stop and show the user a **match report**, then ask for permission. Never push, open a PR or merge without an explicit "yes" from the user in this session. A yes covers only that one push.

The match report contains:

1. **Lecture / lab match.** For each main part of the change, name the course example it follows from the `course_materials` folder in `.agent-local.md` (file or lab name), and say what matches (structure, APIs, naming) and what differs and why. If `course_materials` is `none` or nothing relevant exists, say so.
2. **Requirements match**, as a table:

   | Requirement | How this change satisfies it | Where (file) |
   |---|---|---|
   | e.g. FR-05, rubric "Gesture [3]" | Swipe right bookmarks via `ItemTouchHelper` | `ui/common/SwipeToBookmarkCallback.kt` |

   Cover the issue's FR / NFR IDs, rubric items and acceptance criteria. Mark any that are **not** met yet.
3. **Graded-constraint check:** no `findViewById`, code in sub-packages, nothing blocking the main thread, no banned "external library", no hard-coded strings.
4. **Build and test status:** the result of `./gradlew assembleDebug` and what was tested on an emulator. Don't claim tests you didn't run.
5. **The question:** "Do you want me to push this (branch `issue-<n>-…`) and open the PR?"

Also save the report under a `## Match report` heading in `docs/ai-log/issue-<number>.md` (replace the previous one, keep only the latest), so it's committed with the PR and available for the demo. If the user asks for changes, make them, then show an updated report and ask again.

## Style

- Kotlin official style. 4-space indent. Meaningful names. No `!!` on network or DB data.
- All user-visible text goes in `res/values/strings.xml`, colors in `colors.xml` / the theme, sizes in `dimens.xml`.
- Icons are vector drawables in `res/drawable/`. Raster images need every density bucket.
- Layout names: `activity_*`, `fragment_*`, `item_*`, `view_*`, `bottom_sheet_*`. View IDs are camelCase so bindings read naturally.
