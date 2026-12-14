# Issue #2: Project setup, architecture, View Binding, theme and Room database

Owner: Işık Dönger · Branch: `issue-2-setup`

## AI prompts

<!-- Agents: append one block per prompt below, oldest first. Never edit or delete earlier prompts. -->

### Prompt 1

- **Tool:** Claude Code
- **By:** Işık Dönger
- **Time:** 2026-12-14 (added by the agent: the session was opened outside the repo, so the hook did not run)

> Can you start working on issue#2.

**Result:** Added the Room database (entities, DAOs, `AppDatabase`, `PaperRepository`), 6 sample papers, View Binding, a light/dark Material 3 theme, bottom navigation with three placeholder fragments and a DAO test. Build, tests and emulator checks passed. Owner should review the code and the notes below before pushing.

### Prompt 2

- **Tool:** Claude Code
- **By:** Işık Dönger
- **Time:** 2026-12-14 20:11 (added by the agent: the hook did not run)

> Yes, push and open PR

**Result:** Committed the work in small commits, pushed `issue-2-setup` and opened the pull request for issue #2. No code changes. Owner should review the PR and tick the issue's checklists before merging.

### Prompt 3

- **Tool:** Claude Code
- **By:** Işık Dönger
- **Time:** 2026-12-14 (added by the agent: the hook did not run)

> Yes, do both

**Result:** Ticked the 12 verified items on issue #2 and updated the testing note in PR #17 (a fresh clone builds). No code changes. Owner still has to check Database Inspector, try a real small and large screen, and tell the team.

### Prompt 4

- **Tool:** Claude Code
- **By:** Işık Dönger
- **Time:** 2026-12-14 (added by the agent: the hook did not run)

> Why did we used Flow instead of LiveData and KSP instead of kapt. What is the differences and our reason to choose?

**Result:** Explained both choices and added two questions to the demo notes. No code changes.

### Prompt 5

- **Tool:** Claude Code
- **By:** Işık Dönger
- **Time:** 2026-12-14 (added by the agent: the hook did not run)

> What does suspend do?

**Result:** Explained `suspend` with examples from the repository and added a demo answer. No code changes.

## Match report

**1. Lecture / lab match**

| Part | Course example | Same | Different, and why |
|---|---|---|---|
| Entity, DAO, Database | `WEEK12_RoomDB_LiveData` (`Customer`, `CustDAO`, `CustDB`), `RoomDB_Ex1` | `@Entity`, `@Dao`, `@Database`, `db/dao` split, `companion object` singleton | `Flow` instead of `LiveData`, `suspend` writes instead of `allowMainThreadQueries()` (NFR-04), KSP instead of kapt (AGP 9), folder is `data/local` (`AGENTS.md`) |
| View Binding | `WEEK12_RoomDB_LiveData/MainActivity` | `lateinit var binding`, `inflate(layoutInflater)`, `setContentView(binding.root)` | none |
| Fragments, bottom navigation | none found in the course materials | standard AndroidX / Material pattern | required by the issue |

**2. Requirements match**

| Requirement | How this change satisfies it | Where |
|---|---|---|
| NFR-06, rubric "Extra package" | code split into `data.local`, `data.repository`, `ui.*` | `app/src/main/java/...` |
| NFR-03, rubric "Room" | papers, collections and links stored in Room | `data/local/` |
| NFR-04 | `suspend` writes, `Flow` reads, seeding on `Dispatchers.IO` | `dao/`, `PaperRepository.kt` |
| Rubric "View Binding" | `viewBinding = true`, no `findViewById` | `MainActivity.kt`, fragments |
| Rubric "Material Design" | `MaterialToolbar`, `BottomNavigationView`, Material 3 theme | `activity_main.xml`, `themes.xml` |
| `upsertAll` keeps user fields | partial entity `PaperMetadata` with `@Upsert` | `PaperDao.kt`, `PaperDaoTest.kt` |
| `.gitignore` cleanup | already done before this issue (PR #14) | `.gitignore` |

Not covered: a fresh clone was not re-tested.

**3. Graded constraints:** no `findViewById`; no new classes in the root package; no database work on the main thread; no banned library added; no hard-coded UI text in layouts.

**4. Build and test**

- `./gradlew assembleDebug`: passed.
- `test`, `connectedDebugAndroidTest`, `lintDebug`: passed (Pixel 5, API 34). Lint: a newer AGP version is available.
- Emulator: tabs, portrait and landscape, light and dark, 6 sample rows, a bookmark flag set by hand survived force-stop.
- Small and large screens: simulated on the same emulator by changing size and density (720x1280, 1600x2560), not on separate devices.
- Checked the database by reading its file, not with Android Studio's Database Inspector.

## What I must be able to explain in the demo

### How it works
- `MainActivity` shows one fragment at a time; the bottom navigation swaps it with `supportFragmentManager`.
- On start, `MainViewModel` asks `PaperRepository` to seed the database. If the `papers` table is empty, it reads `assets/sample_papers.json` and upserts the rows.
- UI → `PaperRepository` → DAO → Room (SQLite). The screens only talk to the repository.

### Key files
- `data/local/entity/PaperEntity.kt`: the `papers` table.
- `data/local/entity/PaperMetadata.kt`: the arXiv columns only; used for upserts (Retrofit in #5 should map to this).
- `data/local/entity/PaperCollectionCrossRef.kt`, `CollectionWithPapers.kt`: many-to-many.
- `data/local/dao/PaperDao.kt`, `CollectionDao.kt`: queries.
- `data/local/AppDatabase.kt`: the singleton database. `Converters.kt`: list to text.
- `data/repository/PaperRepository.kt`: single entry point and seeding.
- `ui/MainViewModel.kt`, `MainActivity.kt`: start-up and navigation.

### Likely instructor questions (with short answers)
- **Q:** What does View Binding give you over `findViewById`?
  **A:** A class generated per layout with a typed field per view id, so no wrong-type casts and no missing-id crashes.
- **Q:** What are Room's three parts, and what does KSP do?
  **A:** `@Entity` (table), `@Dao` (queries), `@Database` (ties them together). KSP generates the implementation at build time and checks the SQL.
- **Q:** Why is the database a singleton?
  **A:** Opening it is expensive, and one instance means every `Flow` sees every change.
- **Q:** Why `Flow` for reads and `suspend` for writes?
  **A:** A `Flow` emits again when the table changes; `suspend` functions run off the main thread.
- **Q:** How does a sync avoid wiping bookmarks?
  **A:** `upsertAll` takes `PaperMetadata`, which has no user columns, so the update cannot touch them. New rows get the default values.
- **Q:** How does many-to-many work?
  **A:** Each row of `paper_collection_cross_ref` links one paper to one collection; `@Relation` with `Junction` collects the papers. `CASCADE` removes links on delete.
- **Q:** Why a `TypeConverter`?
  **A:** SQLite has no list type, so authors and categories are saved as one text, one item per line.
- **Q:** Why call `setOnApplyWindowInsetsListener`?
  **A:** The app draws edge to edge, so padding keeps content out from under the system bars.

- **Q:** Why `Flow` and not `LiveData` as in the lecture?
  **A:** Both update the screen when the table changes. `Flow` is plain Kotlin, has operators such as `combine` and `map` (useful for search), and fits coroutines. It is not lifecycle-aware by itself, so screens collect it inside `repeatOnLifecycle`.
- **Q:** Why KSP and not kapt as in the lecture?
  **A:** Both generate Room's code. kapt first turns Kotlin into Java stubs; KSP reads Kotlin directly, so it is faster. AGP 9's built-in Kotlin also does not accept the old `kotlin-kapt` plugin.

- **Q:** What does `suspend` do?
  **A:** It marks a function that can pause without blocking its thread and continue later. It can only be called from a coroutine or another `suspend` function. It does not by itself move work to a background thread; Room's `suspend` DAO functions do that for us.

### Live change I could make on request
- **Add `notes: String?` to `PaperEntity`:** add `val notes: String? = null`, raise `version` to 2 in `AppDatabase`, and either add a `Migration(1, 2)` with `ALTER TABLE papers ADD COLUMN notes TEXT` or use `fallbackToDestructiveMigration` (which erases the data). Without one, the app crashes on opening the old database.
- **Sort papers by title:** change `ORDER BY publishedDate DESC` in `PaperDao.observeAll()` to `ORDER BY title`.
