# Issue #5: FR-01 Paper retrieval: arXiv JSON on jsonbin, Retrofit with coroutines, cached in Room

Owner: Arda Sarıtaş · Branch: `issue-5-retrofit`

## AI prompts

### Prompt 1

- **Tool:** Claude Code (Claude Opus 5.5), project thread
- **By:** Arda Sarıtaş
- **Time:** 2026-12-16 11:39 UTC (added by the agent: the prompt hook does not run in the cloud thread)

> lets work one of my issues

**Result:** Listed the open issues assigned to Arda (#5, #6, #7, #8, all stage 2 and unblocked) and recommended #5 because it blocks #6, #7, #9 and #11. No code changed.

### Prompt 2

- **Tool:** Claude Code (Claude Opus 5.5), project thread
- **By:** Arda Sarıtaş
- **Time:** 2026-12-16 11:41 UTC

> Chose "#5 Retrofit + jsonbin" (decision card: "Which issue should we start: #5 Retrofit or #8 grid layout?")

**Result:** _pending_

## Match report

_pending: written after the build_

## What I must be able to explain in the demo

### How it works
- When the app starts, `PapersViewModel` (shared by `MainActivity`) calls `PaperRepository.refresh()` once. Pulling down on Discover calls it again.
- `refresh()` switches to `Dispatchers.IO` and calls `RetrofitClient.api.getPapers(binId)`, a `suspend` function. Retrofit sends `GET https://api.jsonbin.io/v3/b/<binId>/latest` with the header `X-Bin-Meta: false`, so jsonbin returns our JSON without its own wrapper.
- `GsonConverterFactory` turns the JSON text into `PapersResponse` → `List<PaperDto>`.
- Each `PaperDto` is mapped by `toMetadata()` to a `PaperMetadata` (dates become epoch millis, missing links are built from the id, papers without id or title are skipped).
- `paperDao.upsertAll()` writes only the metadata columns, so `isBookmarked`, `isRead`, `localPdfPath` and `bookmarkedAt` are never reset.
- Discover never reads the network result. It observes Room's `Flow`, so the list updates itself when the rows change. Offline, the old rows stay and a Snackbar with Retry is shown.
- The data originally comes from the arXiv API (Atom XML). `tools/arxiv_to_json.py` converts it once to our JSON, which is uploaded to a public jsonbin bin.

### Key files
- `data/remote/ApiConstants.kt`: base URL and bin ID (like `Constants.kt` in the course examples).
- `data/remote/ArxivApi.kt`: the Retrofit interface (`@GET`, `@Path`, `@Header`).
- `data/remote/RetrofitClient.kt`: one `Retrofit` + `OkHttpClient` (timeouts, Logcat logging in debug).
- `data/remote/dto/PapersResponse.kt`, `PaperDto.kt`: classes shaped like the JSON, with `@SerializedName`.
- `data/remote/dto/PaperMapper.kt`: DTO → `PaperMetadata`.
- `data/repository/PaperRepository.kt`: `refresh(): Result<Int>`.
- `ui/papers/PapersViewModel.kt`, `DiscoverFragment.kt`, `res/layout/fragment_discover.xml`: start-up refresh, pull-to-refresh, Snackbar.
- `tools/arxiv_to_json.py`: arXiv XML → our JSON.
- `app/src/test/.../PaperMapperTest.kt`: parses a JSON sample with Gson and checks the mapping.

### Likely instructor questions (with short answers)
- **Q:** What does Retrofit do?
  **A:** We write an interface with annotations (`@GET`, `@Path`, `@Header`). Retrofit generates the class that builds the HTTP request, sends it with OkHttp and gives back a Kotlin object.
- **Q:** What does the converter do?
  **A:** `GsonConverterFactory` reads the JSON text and fills our classes by the names in `@SerializedName`.
- **Q:** Why is `getPapers` a `suspend` function, and what if it ran on the main thread?
  **A:** It pauses the coroutine without blocking a thread. `refresh()` runs it inside `withContext(Dispatchers.IO)`. A plain blocking call on the main thread throws `NetworkOnMainThreadException` and would freeze the UI.
- **Q:** The course examples use `enqueue` with a `Callback`. Why not here?
  **A:** Both keep the network off the main thread. A `suspend` function lets us write the call, the mapping and the database write in order inside one coroutine, and it is cancelled with `viewModelScope`.
- **Q:** Why a DTO and an Entity instead of one class?
  **A:** The DTO matches the JSON (nullable fields, a date string). The Entity matches the table (epoch millis, user fields). A change in one does not break the other.
- **Q:** Why does the UI read from Room and not from the network?
  **A:** Room is the single source of truth. The list works offline and survives restarts (NFR-03, NFR-05), and a refresh just updates the table.
- **Q:** Why doesn't a refresh remove my bookmarks?
  **A:** `upsertAll` takes `PaperMetadata`, which has no user columns, so Room's upsert only writes the metadata columns.
- **Q:** Why is the jsonbin bin public?
  **A:** A private bin needs the `X-Master-Key`. Anything inside an APK can be extracted, so we keep the bin public and ship no key.
- **Q:** What happens in airplane mode?
  **A:** Retrofit throws an `IOException`, `refresh()` returns `Result.failure`, the Snackbar appears, and the saved papers stay on screen.

### Live change I could make on request
- Add a field (for example `comment`) to the JSON: add it to `PaperDto` with `@SerializedName("comment")`, to `PaperMetadata` and `PaperEntity` (Room version + migration), map it in `PaperMapper.kt`, and show it in `activity_paper_detail.xml`.
- Change the timeout: `TIMEOUT_SECONDS` in `RetrofitClient.kt`.
