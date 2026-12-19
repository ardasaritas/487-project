# Issue #11: NFR-05 Reliability: offline mode, error, empty and loading states

Owner: Başak Uran · Branch: `issue-11-offline-mode`

## AI prompts

<!-- Agents: append one block per prompt below, oldest first. Never edit or delete earlier prompts. -->

### Prompt 1

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:37 (added by the agent: the hook did not run in this session)

> şimdi diğer issuelarıma geçelim onalrı da aynı scope kuralı ve basitlikte yaparak bitirelim hemen

**Result:** Implemented issue #11 on top of #9 and #10: `NetworkMonitor`, the offline banner, refresh when the internet comes back, readable error messages and the shared `view_state.xml`. Owner: build and test on the emulator.

### Prompt 2

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:41

> 11 kodu var mı simdi onu neden yine pushlamıyoruz önce

**Result:** Explained that the code should be built once before the push. No code changed.

### Prompt 3

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:42

> kodu runlamak için olan yesil tuş gri olmus

**Result:** Explained the Gradle sync after changing the branch. No code changed.

### Prompt 4

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:45

> runladı sorun yok şimdi napıyım

**Result:** Recorded the successful run in the match report. No app code changed.

### Prompt 5

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:48

> githubtan repoya baksana bir. hiçkimse işini maine koymamış mı. sırayla koymak gerekmez mi

**Result:** Checked GitHub: #2-#8 are in `main`, #9-#11 still need pull requests. No code changed.

### Prompt 6

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:51

> simdi bir dk benim kaç tane issuem kaldı öncelikle

**Result:** Listed the open issues. No code changed.

## Match report

_Last updated 2026-12-19, branch `issue-11-offline-mode`._

### 1. Lecture / lab match

The agent had the syllabus and Lab Guide 1, not the other lab guides, so this compares topics and not code.

| Course topic (syllabus) | Where it is used |
|---|---|
| Week 5: Activity lifecycle | `onStart` / `onStop` in `MainActivity` |
| Week 6: Snackbar, View Binding | error message with Retry, `ViewStateBinding` |
| Week 12-13: Retrofit, networking | reading the type of error after a failed request |

Not in the syllabus by name: `ConnectivityManager`. The issue asks for it, and it is the normal Android way to know if the phone is online.

### 2. Requirements match

| Requirement | How this change satisfies it | Where (file) |
|---|---|---|
| AC: first start without internet shows a message with Retry | `showEmptyState()` with the error text | `DiscoverFragment.kt` |
| AC: cached data works offline, banner is shown | Screens read Room; banner above every tab | `MainActivity.kt`, `activity_main.xml` |
| AC: back online refreshes and hides the banner | `onNetworkChange()` | `MainActivity.kt`, `NetworkMonitor.kt` |
| AC: server / parse errors are readable, with Retry | `errorMessage()`, Snackbar or state view | `PapersViewModel.kt`, `DiscoverFragment.kt` |
| AC: list screens use the shared `view_state` | Included in Discover, Library, Collections and Downloads | `view_state.xml`, `StateView.kt` |
| AC: loading, empty and error on every list | Loading and empty on all four. **Downloads has no error state**: it only reads Room | `DownloadsFragment.kt` |
| AC: no crash when airplane mode changes | Errors are caught in `refresh()` and `downloadPdf()`. **Not tested yet** | `PaperRepository.kt` |
| NFR-04: nothing blocks the main thread | No new network or database call | n/a |
| AC: portrait / landscape / small and large screen | **Not tested yet** | n/a |

Code of other stages that changed: `MainActivity` (#2), `PapersViewModel` and `DiscoverFragment` (#5), `LibraryPapersFragment` and `CollectionsFragment` (#3).

### 3. Graded-constraint check

- No `findViewById`, no Compose, no new dependency, no new class in the root package, texts in `strings.xml`.

### 4. Build and test status

- Build: runs on the emulator (Başak, 2026-12-19 23:45), together with #9 and #10. The offline steps are **not confirmed yet**.
- Checked by the agent: Kotlin syntax (no type check), XML files, resource names and view ids.

## What I must be able to explain in the demo

### How it works
1. `NetworkMonitor` asks Android to tell us when the connection changes.
2. `MainActivity` starts it in `onStart` and stops it in `onStop`. It shows or hides the banner.
3. When the phone was offline and is online again, `refresh()` runs.
4. If a refresh fails, `errorMessage()` chooses the text. With papers on the screen it is a Snackbar, with an empty list it is in the middle of the screen. Both have Retry.
5. The saved papers still work offline, because the screens read Room and not the network.

### Key files
- `util/NetworkMonitor.kt`: online or offline.
- `MainActivity.kt`: banner and automatic refresh.
- `ui/papers/PapersViewModel.kt`: `refresh()` and `errorMessage()`.
- `res/layout/view_state.xml` and `ui/common/StateView.kt`: icon, message and Retry for all lists.

### Likely instructor questions (with short answers)
- **Q:** How does the app know it is offline?
  **A:** `ConnectivityManager` calls `onLost` when the connection is gone and `onAvailable` when it is back.
- **Q:** Why does the app still show papers offline?
  **A:** They are saved in Room. The network only updates Room.
- **Q:** Why start in `onStart` and stop in `onStop`?
  **A:** We need it only while the app is visible. Without stopping, the callback would keep running.
- **Q:** What is the difference between `IOException` and `HttpException`?
  **A:** `IOException`: no answer from the server. `HttpException`: an answer with an error code such as 404 or 500.
- **Q:** Why is `view_state.xml` a separate file?
  **A:** Four screens use it with `<include>`, so the layout is written once.
- **Q:** Why do you need `ACCESS_NETWORK_STATE`?
  **A:** Without this permission Android does not let us read the connection state.

### Live change I could make on request
- Change a message: `placeholder_library` or `offline_banner` in `strings.xml`.
- Change the banner color: `android:background` of `tvOffline` in `activity_main.xml`.
- Show a Toast when the internet is back: in `MainActivity.onNetworkChange`, inside the `if`.
