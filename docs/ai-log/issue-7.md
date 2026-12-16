# Issue #7: FR-06 Background sync: periodic WorkManager job that refreshes the cache

Owner: Arda Sarıtaş · Branch: `issue-7-workmanager-sync`

## AI prompts

<!-- Agents: append one block per prompt below, oldest first. Never edit or delete earlier prompts. -->

### Prompt 1

- **Tool:** Claude Code (Claude Opus 5.5), project thread on the Mac
- **By:** Arda Sarıtaş
- **Time:** 2026-12-16 17:20 (added by the agent: the hook logged this prompt in `general.md` as Prompts 5-6, because the branch was still `main`)

> let's work on my next issue, please leave emulatıor testing to me and work on my mac local

**Result:** Pulled `main` and checked the #6 merge: `./gradlew assembleDebug testDebugUnitTest` passed, nothing to fix. Picked #7 (next stage-2 issue in order, unblocked by #5, blocks Başak's #11). Added WorkManager: `worker/PaperSyncWorker.kt`, `worker/SyncScheduler.kt`, `worker/PaperTrackerApp.kt`, `data/prefs/SyncPreferences.kt`, a "Last updated" line and a debug "Sync now" toolbar item on Discover, and the unit test `PaperSyncWorkerTest`. Owner: test on the emulator with the steps in the issue (Background Task Inspector).

### Prompt 2

- **Tool:** Claude Code
- **By:** ardasaritas
- **Time:** 2026-12-16 17:27

> <wake reason="mention" current-time="2026-12-16T14:27:50Z">
>   <project id="chan_01BwVnDyNH7wXLYgxQ7fXWPR" type="project">
>     <thread ts="cmsg_01BwVnDyNH7wXLYgxQ7fXWPRWwUFy8rvi9oNNnvTQyw6oA">
>       <message trigger="true" from="human" trust="principal" author-id="user_01GhYmjS3gLyK2gfqrL6brCx" id="cmsg_01BwVnDyNH7wXLYgxQ7fXWPRMGiaPyZuCou7tJvmG4JZKB" sent-at="2026-12-16T14:27:50Z" mention="true">can you look at week 14 I&#39;ve just added</message>
>     </thread>
>   </project>
>   <system-note>If one quick read gets you the answer, just answer. Otherwise, before any other tool, instead of a reaction, send one `reply` of at most 20 words saying your first step without restating the message, so the person is not left waiting.</system-note>
> </wake>

**Result:** Read the new WEEK14_RoomRetrofitOrders example (Retrofit download saved into Room, UI observes Room with LiveData). It has no WorkManager, but it matches the data flow the worker reuses, so I added it to the match report's lecture match. No code change.

### Prompt 3

- **Tool:** Claude Code
- **By:** ardasaritas
- **Time:** 2026-12-16 17:29

> <wake reason="mention" current-time="2026-12-16T14:29:06Z">
>   <project id="chan_01BwVnDyNH7wXLYgxQ7fXWPR" type="project">
>     <thread ts="cmsg_01BwVnDyNH7wXLYgxQ7fXWPRWwUFy8rvi9oNNnvTQyw6oA">
>       <message trigger="true" from="human" trust="principal" author-id="user_01GhYmjS3gLyK2gfqrL6brCx" id="cmsg_01BwVnDyNH7wXLYgxQ7fXWPRStk1N3dbCJEGT1z9zwEtus" sent-at="2026-12-16T14:29:06Z" mention="true">no ok , just push the issue 7</message>
>     </thread>
>   </project>
>   <system-note>If one quick read gets you the answer, just answer. Otherwise, before any other tool, instead of a reaction, send one `reply` of at most 20 words saying your first step without restating the message, so the person is not left waiting.</system-note>
> </wake>

**Result:** No live-API test added (declined). Pushed branch `issue-7-workmanager-sync` with the user's yes; no PR opened.

### Prompt 4

- **Tool:** Claude Code
- **By:** ardasaritas
- **Time:** 2026-12-16 17:30

> <wake reason="mention" current-time="2026-12-16T14:30:14Z">
>   <project id="chan_01BwVnDyNH7wXLYgxQ7fXWPR" type="project">
>     <thread ts="cmsg_01BwVnDyNH7wXLYgxQ7fXWPRWwUFy8rvi9oNNnvTQyw6oA">
>       <message trigger="true" from="human" trust="principal" author-id="user_01GhYmjS3gLyK2gfqrL6brCx" id="cmsg_01BwVnDyNH7wXLYgxQ7fXWPRWF5WdzMXRdXqUMAYnQraHD" sent-at="2026-12-16T14:30:14Z" mention="true">open pr then merge</message>
>     </thread>
>   </project>
>   <system-note>If one quick read gets you the answer, just answer. Otherwise, before any other tool, instead of a reaction, send one `reply` of at most 20 words saying your first step without restating the message, so the person is not left waiting.</system-note>
> </wake>

**Result:** Opened the PR for `issue-7-workmanager-sync` (Closes #7) and squash-merged it into `main` at the user's request. Emulator checks from the issue were not run before the merge; owner: run them on `main`.

## Match report

_Last updated 2026-12-16, branch `issue-7-workmanager-sync`._

### 1. Lecture / lab match

- **WorkManager, CoroutineWorker, Application class, SharedPreferences:** no example in `~/ctis487` (searched the lecture examples and LabGuide 1-10 PDFs; none mention WorkManager, workers, services or SharedPreferences). The code follows the official Android "Schedule tasks with WorkManager" guide instead, and is written in the same style as the rest of the project (plain classes, a singleton `object`, comments in plain language).
- **Retrofit → Room → observed UI (WEEK14_RoomRetrofitOrders):** the course example downloads JSON with Retrofit, inserts it into Room, and the screen updates because it observes Room (`LiveData`). The worker does the same through `PaperRepository.refresh()`: write to Room, never to the UI. Like the example's "skip orders already saved" check, our upsert keeps existing user data (bookmarks, read state). Differences, on purpose: the example uses `Call.enqueue` callbacks, `allowMainThreadQueries()` and `!!` on the response; we use `suspend` + `Dispatchers.IO` and null-safe mapping, because AGENTS.md forbids blocking the main thread and `!!` on network data.
- **Repository + Room Flow (WEEK12_RoomDB_LiveData):** the worker does not talk to Room or Retrofit itself. It calls the same `PaperRepository.refresh()` from #5, and the screens keep observing Room, as in the course's repository pattern. Difference: the course example uses LiveData, this project uses `Flow` / `StateFlow` (already chosen in #2).

### 2. Requirements match

| Requirement | How this change satisfies it | Where (file) |
|---|---|---|
| FR-06, rubric "Worker service [5]" | `PaperSyncWorker` is a `CoroutineWorker`; a periodic request every 6 h, unique work `paper_sync` | `worker/PaperSyncWorker.kt`, `worker/SyncScheduler.kt` |
| AC: reuses `PaperRepository.refresh()` | `doWork()` only calls `refresh()` | `worker/PaperSyncWorker.kt` |
| AC: enqueued once, network constraint, not duplicated | `enqueueUniquePeriodicWork(..., KEEP, ...)` from `PaperTrackerApp.onCreate`, `NetworkType.CONNECTED` + battery not low | `worker/SyncScheduler.kt`, `worker/PaperTrackerApp.kt`, `AndroidManifest.xml` |
| AC: failed network runs retry | `IOException` → `Result.retry()` with exponential backoff; other errors → `failure()` (unit tested) | `worker/PaperSyncWorker.kt`, `test/.../PaperSyncWorkerTest.kt` |
| AC: "Last updated" on Discover, updates after sync | `refresh()` saves the time in `SyncPreferences`; a `callbackFlow` on the prefs listener updates the text; also re-rendered once a minute | `data/prefs/SyncPreferences.kt`, `ui/papers/DiscoverFragment.kt`, `util/PaperFormatter.kt` |
| AC: "Sync now" runs a one-time sync, papers appear without restart | Debug-only toolbar item enqueues a unique `OneTimeWorkRequest`; Room `Flow` updates the list | `res/menu/discover_actions.xml`, `ui/papers/PapersViewModel.kt` |
| AC: doesn't reset bookmarks / read / downloads | Same `upsertAll(PaperMetadata)` as #5, which only writes metadata columns | `data/repository/PaperRepository.kt` |
| NFR-04: no network / DB on main thread | `CoroutineWorker` runs off the main thread; `refresh()` uses `Dispatchers.IO` | `worker/PaperSyncWorker.kt` |
| AC: tested on emulator | **Not done yet**: Arda tests on the emulator | n/a |

### 3. Graded-constraint check

- No `findViewById` (0 in `app/src/main/java`); the toolbar is reached through `MainActivity.binding`.
- New classes are in sub-packages (`worker/`, `data/prefs/`). `PaperTrackerApp` is in `worker/` instead of the root package, because AGENTS.md forbids new root-package classes.
- WorkManager `CoroutineWorker` (not a Service, AlarmManager or coroutine loop).
- Strings in `strings.xml`, sizes from `dimens.xml`, colors from theme attributes.
- New dependency `androidx.work:work-runtime-ktx:2.12.0` in `libs.versions.toml`.

### 4. Build and test status

- `./gradlew assembleDebug testDebugUnitTest` on `main` before starting: **passed** (the #6 merge is fine).
- `./gradlew assembleDebug testDebugUnitTest` on this branch: **BUILD SUCCESSFUL**, 11 unit tests, 0 failures (4 new in `PaperSyncWorkerTest`). No new compiler warnings (the remaining ones are from earlier issues).
- Emulator: **not run** (Arda tests on the emulator).

## What I must be able to explain in the demo

### How it works
- When the app process starts, `PaperTrackerApp.onCreate` calls `SyncScheduler.schedulePeriodicSync`. It asks WorkManager for a periodic job named `paper_sync` that runs `PaperSyncWorker` every 6 hours, only with internet and when the battery is not low. Because it's unique work with `KEEP`, calling it on every start doesn't create a second job.
- WorkManager stores the job in its own database, so it runs even when the app is closed and after a reboot.
- `PaperSyncWorker.doWork()` calls `PaperRepository.refresh()`, the same function pull to refresh uses. That function downloads the JSON with Retrofit and writes only the metadata columns into Room, so bookmarks, read state and PDFs are kept.
- On success `refresh()` saves the time in SharedPreferences (`SyncPreferences`). Discover observes it with a `Flow` and shows "Last updated 2 hours ago". Since Discover observes Room, new papers appear by themselves.
- No internet (`IOException`) → `Result.retry()`: WorkManager tries again after 1, 2, 4 … minutes. Other errors (bad JSON, server error) → `Result.failure()`, and the periodic job simply runs again next period.
- Debug builds show "Sync now" in the Discover toolbar. It enqueues a one-time request for the same worker, for the demo.

### Key files
- `worker/PaperSyncWorker.kt`: the `CoroutineWorker`; maps the refresh result to success / retry / failure.
- `worker/SyncScheduler.kt`: builds the periodic and one-time requests (constraints, backoff, unique names).
- `worker/PaperTrackerApp.kt`: custom `Application`, schedules the periodic sync at app start (registered in `AndroidManifest.xml`).
- `data/prefs/SyncPreferences.kt`: saves and observes `lastSyncedAt` in SharedPreferences.
- `data/repository/PaperRepository.kt`: `refresh()` now also saves the sync time; `observeLastSyncedAt()`.
- `ui/papers/PapersViewModel.kt`: `lastSyncedAt` StateFlow and `syncNow()`.
- `ui/papers/DiscoverFragment.kt`: "Last updated" text and the "Sync now" `MenuProvider`.
- `util/PaperFormatter.kt`: `lastUpdated()` builds the "2 hours ago" text with `DateUtils`.
- `test/.../worker/PaperSyncWorkerTest.kt`: unit tests for the result mapping.

### Likely instructor questions (with short answers)
- **Q:** Why WorkManager and not a coroutine loop or a Service?
  **A:** A coroutine dies when the app process is killed, and a background Service is stopped by Android. WorkManager saves the job, respects battery and network constraints, and runs it even after the app is closed or the phone restarts.
- **Q:** `CoroutineWorker` vs `Worker`?
  **A:** `Worker.doWork()` is a blocking function on a background thread. `CoroutineWorker.doWork()` is a `suspend` function, so it can call our suspend `refresh()` directly and is cancelled cleanly when constraints stop being met.
- **Q:** What do `success`, `retry` and `failure` do?
  **A:** `success`: done, wait for the next period. `retry`: run again later using the backoff policy (exponential, starting at 1 minute). `failure`: give up this run. We retry only on `IOException` (no internet or timeout), because a bad JSON file would fail the same way again.
- **Q:** Why does the job not get duplicated on every launch?
  **A:** `enqueueUniquePeriodicWork` with the name `paper_sync` and `ExistingPeriodicWorkPolicy.KEEP`: if a job with that name exists, the new request is ignored. `UPDATE` would replace its settings but keep its timing.
- **Q:** Why 6 hours, and what's the minimum?
  **A:** Papers on arXiv change daily, so 6 hours is fresh enough without wasting battery. The minimum periodic interval is 15 minutes.
- **Q:** Why is `lastSyncedAt` in SharedPreferences and not in Room?
  **A:** It's a single value, not a table of data. SharedPreferences is the simple key-value store for small settings like this.
- **Q:** How does the Discover screen know the worker finished?
  **A:** It doesn't need to. The worker writes into Room and SharedPreferences, and the screen observes both with `Flow`s, so it updates by itself.
- **Q:** How do you show the job is scheduled?
  **A:** Android Studio → App Inspection → Background Task Inspector shows `paper_sync` as ENQUEUED with its constraints; "Sync now" shows RUNNING → SUCCEEDED.

### Live change I could make on request
- Change the interval to 12 hours: `SYNC_INTERVAL_HOURS = 12L` in `worker/SyncScheduler.kt`. Because of `KEEP`, uninstall the app (or switch to `ExistingPeriodicWorkPolicy.UPDATE`) so the new interval is used.
- Sync only while charging: add `requiresCharging = true` to `constraints` in `worker/SyncScheduler.kt`.
