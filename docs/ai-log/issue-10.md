# Issue #10: FR-07 Offline reading: download, open in a PDF viewer library, delete

Owner: Başak Uran · Branch: `issue-10-offline-pdf`

## AI prompts

<!-- Agents: append one block per prompt below, oldest first. Never edit or delete earlier prompts. -->

### Prompt 1

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:19 (added by the agent: the hook did not run in this session)

> tamamdır yaptım benim diğer tamamlanması gereken issue ya geçelim

**Result:** Implemented issue #10: `PdfDownloader`, download / read / delete on the details screen, the Downloads tab, and `PdfReaderActivity` with the Pdf-Viewer library. Owner: sync, build and try it on the emulator; none of that could run in the agent's environment.

### Prompt 2

- **Tool:** Claude (Claude Opus 5.5)
- **By:** Başak Uran
- **Time:** 2026-12-19 23:26

> @"/mnt/user-data/uploads/f45a4da6-CTIS487_Syllabus_v2-2.pdf" sana syllabusu atmayı unutmusum, projedeki kısımlarımı dersin scopuna uygun yapman gerekiyor, advanced şeylerden kaçın, kodu anlaşılır ve simple tut. şimdi bu branchin kodunu buna göre tekrar baştan yaz

**Result:** Rewrote the branch with topics from the syllabus. Removed `PdfDownloader`, `DownloadedPaper`, `DeletePdfDialog` and the percent progress. The download now uses Retrofit, the adapter is a plain `RecyclerView.Adapter`, and the dialogs are normal alert dialogs. Owner: build and test again.

## Match report

_Last updated 2026-12-19, branch `issue-10-offline-pdf`._

### 1. Lecture / lab match

The agent had the syllabus and Lab Guide 1, not the other lab guides, so this compares topics and not code.

| Course topic (syllabus) | Where it is used |
|---|---|
| Week 3, 6: alert dialog, Snackbar, View Binding | delete question, "file is missing" message, all screens |
| Week 7: Activities and Intents | `PdfReaderActivity.newIntent` with extras |
| Week 9: RecyclerView and adapter | `DownloadAdapter` |
| Week 10-11: database | `PaperDao.observeDownloaded`, `setLocalPath` |
| Week 12: Retrofit | `ArxivApi.downloadPdf` |

Not in the syllabus by name: ViewModel, coroutines and `Flow` (already used in the whole project) and the PDF library (needed for the external library points).

### 2. Requirements match

| Requirement | How this change satisfies it | Where (file) |
|---|---|---|
| Rubric "External library [5]" | `io.github.afreakyelf:Pdf-Viewer:2.4.0` shows the PDF inside the app | `libs.versions.toml`, `app/build.gradle.kts`, `PdfReaderActivity.kt` |
| FR-07 / AC: download with visible progress, UI not blocked | Retrofit on `Dispatchers.IO`, moving progress bar (no percent) | `ArxivApi.kt`, `PaperRepository.kt`, `PaperDetailActivity.kt` |
| AC: opens in the app with scroll, zoom, page indicator | `PdfRendererView`; "Page 2 of 14" in the toolbar | `PdfReaderActivity.kt` |
| AC: opens in airplane mode | The reader only opens the local file | `PdfReaderActivity.kt` |
| AC: Downloads tab with file size | `DownloadAdapter` | `ui/downloads/` |
| AC: delete with confirmation | Alert dialog, then the file and its path are removed | `DownloadsFragment.kt`, `PaperDetailActivity.kt` |
| NFR-03 / AC: survives restart, missing file is cleaned up | Path in Room; the file is checked before opening | `PaperDao.kt`, `DownloadsFragment.kt`, `PaperDetailActivity.kt` |
| AC: portrait / landscape / small and large screen | **Not tested yet** | n/a |

Different from the issue text: the Downloads tab has its own simple adapter, because its rows show a file size and a delete button. `PaperAdapter` with its two layouts is unchanged.

Code of other stages that changed: one new function in `ArxivApi` (#5), and new buttons and a progress bar on the details screen (#4).

### 3. Graded-constraint check

- No `findViewById`, no new class in the root package, texts in `strings.xml`. The library is not Volley, Picasso, Glide, Retrofit or Gson.
- The library also brings Compose as its own dependency. Our code does not use Compose.

### 4. Build and test status

- Build and emulator: **not run yet** for this version.
- Checked by the agent: Kotlin syntax (no type check), XML files, resource names, and that the branch merges with `issue-9-search` without conflicts.

## What I must be able to explain in the demo

### How it works
1. "Download PDF" calls `PaperDetailViewModel.downloadPdf()`, which calls `PaperRepository.downloadPdf()`.
2. Retrofit downloads the file from arxiv.org. `copyTo` writes it to the app's own folder (`filesDir`).
3. The path of the file is saved in Room (`localPdfPath`).
4. Room sends the changed paper to the screen, so "Read offline" and "Delete download" appear.
5. "Read offline" starts `PdfReaderActivity` with the title and the path in the Intent.
6. The Downloads tab lists the papers whose `localPdfPath` is not null.

### Key files
- `data/remote/ArxivApi.kt`: `downloadPdf`, the Retrofit request.
- `data/repository/PaperRepository.kt`: `downloadPdf`, `deletePdf`, `observeDownloaded`.
- `ui/details/PaperDetailActivity.kt` and `PaperDetailViewModel.kt`: buttons and download status.
- `ui/downloads/DownloadsFragment.kt` and `DownloadAdapter.kt`: the list.
- `ui/reader/PdfReaderActivity.kt`: shows the PDF.

### Likely instructor questions (with short answers)
- **Q:** Which external library do you use and why?
  **A:** Pdf-Viewer. Android has no ready view that shows a whole PDF with scrolling and zoom. The library gives us one, `PdfRendererView`.
- **Q:** How is the library added?
  **A:** Its name and version are in `libs.versions.toml`, and `app/build.gradle.kts` has `implementation(libs.pdf.viewer)`.
- **Q:** Where is the PDF saved, and why is no permission needed?
  **A:** In `filesDir`, the app's internal storage. Only our app can read it.
- **Q:** Why do you save only the path in Room?
  **A:** The database is for small data. A PDF is a big file, so it stays in storage.
- **Q:** Why `@Url` and `ResponseBody` in Retrofit?
  **A:** The PDF is on another website than our JSON, so we pass the full address. `ResponseBody` gives the file as it is, without JSON parsing.
- **Q:** Why `Dispatchers.IO`?
  **A:** Downloading and writing a file is slow. On the main thread the screen would freeze.
- **Q:** What happens without internet?
  **A:** Retrofit throws an exception, `catch` deletes the half file and returns false, and the button shows "Download failed. Try again".

### Live change I could make on request
- Newest papers first: change `ORDER BY title` to `ORDER BY publishedDate DESC` in `PaperDao.observeDownloaded`.
- Show the date in a row: in `DownloadAdapter.onBindViewHolder`, use `PaperFormatter.date(paper.publishedDate)`.
- Show a Toast after deleting: in `DownloadsFragment.onDeleteClick`, inside the positive button.
