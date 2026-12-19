<div align="center">

# 📚 Research Paper Tracker

**Discover, organize and read academic research papers from arXiv, on Android.**

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-14%2B-3DDC84?logo=android&logoColor=white)
![Room](https://img.shields.io/badge/Room-database-4285F4)
![Retrofit](https://img.shields.io/badge/Retrofit-JSON-48B983)
![WorkManager](https://img.shields.io/badge/WorkManager-sync-FF6F00)
![Material](https://img.shields.io/badge/Material-Design%203-757575?logo=materialdesign&logoColor=white)

CTIS487 Mobile Application Development · 2026–2027 Fall · Bilkent University

</div>

---

## Overview

Research Paper Tracker is a native Android application designed to help users **discover, organize, and explore academic research papers**.

The application retrieves research papers from **arXiv** and categorizes them by research area. Users can search for papers, filter results, view publication details, and maintain a **personal library** of saved papers, with offline reading of downloaded PDFs.

## Features

### Paper discovery and classification
- Retrieve academic papers and their metadata from arXiv through an API
- Categorize papers by research field
- Search papers by keywords or titles
- Filter papers by category and publication date
- Browse papers and read their PDFs

### Paper details and personal library
- View paper details: title, authors, abstract, publication date and PDF link
- Bookmark papers and remove bookmarks, stored locally
- Mark papers as read or unread
- Organize saved papers into personal collections
- Download papers for offline access

### Additional features
- Swipe gestures for paper management
- Periodic background synchronization of paper metadata
- Sound feedback for selected user actions
- Responsive UI for different Android screen sizes
- List and grid (card) views

## Architecture

![Research Paper Tracker architecture](docs/images/architecture.png)

The application is developed natively for Android in **Kotlin**.

A lightweight backend retrieves research paper metadata from arXiv, processes and categorizes it, and serves it as **JSON** (hosted on jsonbin.io). The Android app communicates with this endpoint using **Retrofit**.

**Room** handles local persistence: saved papers, bookmarks, collections, reading statuses, PDF URLs and local file paths of downloaded papers. **WorkManager** runs periodic background synchronization to keep paper information up to date. **RecyclerView** shows paper listings in list and grid layouts, and an **external PDF viewer library** lets users read papers inside the app. Users can download PDFs for offline reading and remove them when no longer needed.

| Layer | Technology | Responsibility |
|---|---|---|
| UI | Activities / Fragments, View Binding, Material 3, RecyclerView | Discover, Library, Reader; list and card views |
| Network | Retrofit + Coroutines | Fetch paper JSON without blocking the UI |
| Local database | Room | Papers, bookmarks, collections, read status, PDF paths |
| Background work | WorkManager | Periodic sync that updates the cache |
| PDF viewer | External library | Display papers inside the app, offline too |

## Requirements

### Functional requirements

| ID | Requirement | Description |
|---|---|---|
| **FR-01** | Paper Retrieval | Retrieve academic research papers from arXiv and display their metadata: titles, authors, abstracts, publication dates and research categories. |
| **FR-02** | Paper Search and Filtering | Search papers using keywords and filter results by research category and publication date. |
| **FR-03** | Paper Classification | Organize retrieved papers into research areas based on their subject categories. |
| **FR-04** | Paper Details | View detailed information about individual papers and access their original arXiv pages or PDF documents. |
| **FR-05** | Personal Library | Bookmark papers, remove bookmarks, organize saved papers into collections, and mark papers as read or unread. |
| **FR-06** | Background Synchronization | Periodically retrieve new paper metadata and update locally cached information. |
| **FR-07** | Offline Paper Reading | Download papers as PDF files, open them without an internet connection, and remove them when no longer needed. |
| **FR-08** | Paper Display Preferences | Switch between list and grid views when browsing research papers. |

### Non-functional requirements

| ID | Requirement | Description |
|---|---|---|
| **NFR-01** | Usability | An intuitive and consistent interface following Android Material Design principles. |
| **NFR-02** | Compatibility | Support Android devices with different screen sizes and resolutions. |
| **NFR-03** | Data Persistence | Saved papers, collections, reading statuses and downloaded PDFs persist across sessions unless explicitly removed. |
| **NFR-04** | Performance | Network requests and data synchronization never block the main user interface. |
| **NFR-05** | Reliability | Handle network failures and unavailable data gracefully while preserving locally stored information. |
| **NFR-06** | Maintainability | A modular architecture separating UI components, data management, networking and background operations. |

## Project structure

```
app/src/main/java/com/example/paper_tracker_project_487/
├── data/
│   ├── local/        # Room: database, DAOs, entities
│   ├── remote/       # Retrofit: API interface, client, DTOs
│   ├── repository/   # PaperRepository (single entry point for the UI)
│   ├── prefs/        # Display preferences (list / grid)
│   └── model/        # Domain models (research areas)
├── ui/
│   ├── papers/       # Discover: paper list, search and filters
│   ├── details/      # Paper details
│   ├── library/      # Bookmarks and collections
│   ├── downloads/    # Downloaded PDFs
│   ├── reader/       # In-app PDF reader
│   └── common/       # Shared UI pieces
├── worker/           # WorkManager background sync
└── util/             # Sound player, network monitor
```

## Getting started

**Prerequisites:** Android Studio (latest stable), an Android 14+ (API 34) emulator or device.

```bash
git clone https://github.com/ardasaritas/487-project.git
cd 487-project
./gradlew assembleDebug     # build
./gradlew installDebug      # install on a running emulator / device
```

Or open the folder in Android Studio, let Gradle sync, and press **Run ▶**.

## Paper data (jsonbin.io)

The app does not call the arXiv API. Paper metadata is a JSON file hosted as a **public bin on jsonbin.io**, which the app downloads with Retrofit (`data/remote/`).

- **Bin ID:** `6b2296011b791d55a1f81815` (set in `app/src/main/java/.../data/remote/ApiConstants.kt`)
- **Request:** `GET https://api.jsonbin.io/v3/b/<binId>/latest` with header `X-Bin-Meta: false`

To regenerate the data:

```bash
python3 tools/arxiv_to_json.py                       # writes tools/papers.json (standard library only)
python3 tools/arxiv_to_json.py --per-category 12     # more papers per category
```

The script asks the arXiv API for the newest papers in several categories (one request every 20 seconds, within arXiv's [API terms](https://info.arxiv.org/help/api/tou.html); a category that keeps failing is skipped), converts the Atom XML to the format below, and removes duplicates. Upload `tools/papers.json` to jsonbin (Create Bin, set it to **public**) and put the bin ID above.

```json
{ "updatedAt": "2026-12-16T10:00:00Z",
  "papers": [ { "id": "2412.01234", "title": "…", "authors": ["A. Author"], "abstract": "…",
                "published": "2026-12-10", "primaryCategory": "cs.LG", "categories": ["cs.LG", "stat.ML"],
                "pdfUrl": "https://arxiv.org/pdf/2412.01234", "absUrl": "https://arxiv.org/abs/2412.01234" } ] }
```

**Only metadata is hosted.** The jsonbin file holds titles, authors, abstracts, dates, categories and links (arXiv metadata is CC0). We never store or serve PDFs or source files: when a user downloads a paper (FR-07), their own device fetches the PDF directly from arxiv.org and keeps it in the app's private storage.

## Team

| Member | Stage | Responsibilities |
|---|---|---|
| **Işık Dönger** | Stage 1: foundation | Project setup, View Binding, Room database, personal library (swipe and sound), paper list and details, app icon |
| **Arda Sarıtaş** | Stage 2: data | Retrofit and JSON, research-area classification, WorkManager sync, list / grid views |
| **Başak Uran** | Stage 3: features and quality | Search and filters, offline PDF reading, reliability, UI polish and device testing report |

### Device testing

Tested devices and results: [`docs/testing-report.md`](docs/testing-report.md).

### AI usage log

AI tools are allowed in this course, but every prompt must be shown in the demo. Coding agents log this automatically: every prompt (verbatim), what it changed, and demo notes for each issue go to [`docs/ai-log/`](docs/ai-log/), one file per issue, committed with the code. Claude Code does it through a hook in `.claude/`, and other agents (Copilot, Cursor, Codex, Gemini) follow the rules in [`AGENTS.md`](AGENTS.md).

Work is tracked in [GitHub Issues](https://github.com/ardasaritas/487-project/issues). See [`AGENTS.md`](AGENTS.md) for contribution rules and how AI tools are used in this project.

## License

Released under the [MIT License](LICENSE).
