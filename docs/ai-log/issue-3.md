# Issue #3: Personal library: bookmarks, collections, read/unread, swipe gesture and sound

Owner: Işık Dönger · Branch: `issue-3-personal-library`

## AI prompts

### Prompt 1

- **Tool:** Claude Code (Claude Sonnet 5.5)
- **By:** Işık Dönger
- **Time:** 2026-12-14 20:32

> Can you start working on FR-05

**Result:** Added the parts of #3 that do not need #4: the Library tabs, creating/renaming/deleting collections, `SoundPlayer` with two generated sounds, and `SwipeToBookmarkCallback` (the last two are not connected yet). Build, lint and the DAO test pass; collections checked on a Pixel 5 emulator. Added this block by hand because the prompt hook did not run on this machine.

### Prompt 2

- **Tool:** Claude Code (Claude Sonnet 5.5)
- **By:** Işık Dönger
- **Time:** 2026-12-14 20:34

> Yes, build issue 4 on a new chat/session under 487-project not as a child of this chat.

**Result:** Started a separate top-level session for #4 (paper list and details). No code changed here; finish #3 after #4 is merged.

### Prompt 3

- **Tool:** Claude Code (Claude Sonnet 5.5)
- **By:** Işık Dönger
- **Time:** 2026-12-14 21:07

> You can take ownership of changes made in claude/agitated-mclaren-25e5d0 branch and bring it to your side. Path is correct. Issue 4 is now merged. So you can continue the work.

**Result:** Brought the prompt-hook fix into this branch, merged `main` (with #4) and finished #3: swipe with sound and Undo, bookmarks list, read/unread, add to collection, collection screen. Changed #4 files: `PaperAdapter`, `PaperViewHolder`, `item_paper_list.xml`, `DiscoverFragment`, `PaperDetailViewModel`. Please listen to the two sounds; the test emulator had audio off.

### Prompt 4

- **Tool:** Claude Code (Claude Sonnet 5.5)
- **By:** Işık Dönger
- **Time:** 2026-12-14 21:08

> <create-pr-command>
> ## Overview
> 
> Create a pull request for the changes in this session, ready for review (not a draft).
> 
> ## Steps
> 
> 1. Check for uncommitted changes. If any exist, stage and commit them with a message that describes what changed and why.
> 2. Push the branch to the remote.
> 3. Open the PR with `gh pr create`. Do not pass `--draft`: the user chose “Create PR”, not “Create draft PR”, for this request, and that explicit choice overrides any saved memory, standing instruction, or earlier plan to open it as a draft. When the target below names a base branch and that branch exists on origin (`git ls-remote --heads origin <base>`), pass it with `--base`; otherwise leave `--base` off and let gh infer it. Write a title that summarizes the change and a body that covers what changed, why, and anything a reviewer should know. If the repo has a PR template, follow it.
> 4. Report the PR URL when done. Wrap the URL in a `<pr-created>` tag on its own line so the UI can render a live status card, like this: `<pr-created>https://github.com/owner/repo/pull/123</pr-created>`
> 
> If an open PR already exists for this branch, push any new commits and report the existing URL wrapped in the same `<pr-created>` tag instead of creating a duplicate, and leave that PR's draft or ready state as it is.
> 
> ## Target
> 
> Repository: ardasaritas/487-project
> Branch: issue-3-personal-library
> Base branch: main
> Working directory: E:\StaringLight\Documents\School\CTIS\CTIS-487\487-project\.claude\worktrees\silly-lovelace-4df1b1
> </create-pr-command>

**Result:** Pushed `issue-3-personal-library` and opened the PR into `main`. No app code changed.

## Match report

**Lecture / lab match** (course folder: CTIS-487)

| Part | Course example | Same | Different, and why |
|---|---|---|---|
| Adapters | `WEEK12_RoomDB_LiveData/.../CustomerRecyclerViewAdapter.kt`, `RecyclerView_InterfaceEx` | ViewHolder with View Binding, click interface | `ListAdapter` + `DiffUtil`, so only changed rows redraw |
| Dialogs | `HW2` `MainActivity.kt` | AlertDialog builder, positive/negative buttons | Material builder inside a `DialogFragment`, so it survives rotation |
| Snackbar | `HW2` `MainActivity.kt` | `Snackbar.make(...).show()` | Adds an Undo action |
| Room `Flow`, `StateFlow` | None found (the course uses LiveData) | | Follows AGENTS.md |
| `SoundPool`, `ItemTouchHelper`, `TabLayout` | None found | | Standard Android APIs |

**Requirements**

| Requirement | How it is met | Where |
|---|---|---|
| FR-05 bookmark / unbookmark | Swipe, and the button on details | `ui/common/PaperListActions.kt` |
| FR-05 read / unread | Row menu and details; unread titles are bold, read rows show "Read" | `PaperViewHolder.kt` |
| FR-05 collections | Create, rename, delete, open; add/remove papers; several per paper | `ui/library/`, `AddToCollectionDialog.kt` |
| NFR-03 persistence | Room; checked after a force-stop | `data/local/` |
| Rubric Gesture [3] | `ItemTouchHelper` on Discover, Bookmarks and collections | `SwipeToBookmarkCallback.kt` |
| Rubric Sound [5] | `SoundPool`, sounds in `res/raw/` | `util/SoundPlayer.kt` |
| Snackbar with Undo | Restores the old state and bookmark time | `PaperListActions.kt` |

**Constraint check:** View Binding only, no `findViewById`; new classes in sub-packages; database work in coroutines; text, colors and sizes in resources; no new libraries.

**Build and test:** `assembleDebug`, `test`, `lintDebug` pass; `connectedDebugAndroidTest` passed. Pixel 5 emulator, plus its screen resized to 720x1280 and 1600x2560: swipe both ways, Undo, quick swipes, collections, read state, restart, landscape, dark mode. **Not verified:** that the sounds are audible (emulator audio was off).

The sounds are two short tones generated by a script for this project, so they have no license restrictions.

**Choice to check:** a paper can be added to a collection without being bookmarked.

## What I must be able to explain in the demo

### How it works
- **Swipe:** `ItemTouchHelper` reports a finished swipe to `onSwiped`. `PaperListActions` puts the row back, writes the bookmark through the ViewModel, plays a sound and shows a Snackbar with Undo.
- **Undo:** the paper as it was before the swipe is kept; Undo writes its old `isBookmarked` and `bookmarkedAt` back.
- **Live lists:** Room returns a `Flow`; the ViewModel turns it into a `StateFlow`; the fragment collects it inside `repeatOnLifecycle`.
- **Collections:** a cross-ref table links papers and collections (many-to-many). The dialog has one check box per collection; Save adds or removes the links.

### Key files
- `ui/common/PaperListActions.kt`: click, row menu and swipe for every paper list
- `ui/common/SwipeToBookmarkCallback.kt`: swipe directions and background drawing
- `ui/common/PaperActionsViewModel.kt`: bookmark, read, collections, sound; shared by the Activity
- `ui/common/AddToCollectionDialog.kt`: the check boxes
- `ui/library/LibraryPapersFragment.kt` + `LibraryPapersViewModel.kt`: bookmarks, or one collection
- `ui/library/CollectionActivity.kt`: screen for one collection
- `ui/library/CollectionsFragment.kt`, `CollectionAdapter.kt`, the two dialogs: managing collections
- `util/SoundPlayer.kt`: the two sounds

### Likely instructor questions (with short answers)
- **Q:** Why attach the `ItemTouchHelper` again after a swipe?
  **A:** It keeps a swiped row off screen, expecting it to be removed. Here the row often stays, so attaching again resets it.
- **Q:** Why `SimpleCallback(0, LEFT or RIGHT)`?
  **A:** The first value is the drag directions (none), the second the swipe directions. It implements `getMovementFlags` from them.
- **Q:** What does `onChildDraw` do?
  **A:** It draws the colored background and icon in the space the moving row leaves.
- **Q:** Why `SoundPool` and not `MediaPlayer`?
  **A:** It keeps short clips decoded in memory, so they start quickly. It is released in `onCleared`.
- **Q:** Why do sounds not overlap on quick swipes?
  **A:** `setMaxStreams(1)`: a new sound stops the previous one.
- **Q:** How does the Library update when a paper is bookmarked elsewhere?
  **A:** Its query returns a `Flow`, which Room runs again when the table changes.
- **Q:** How does the collections query work?
  **A:** `@Relation` with a `Junction` reads each collection's papers through the cross-ref table, inside a `@Transaction`.

### Live change I could make on request
- Swap the swipe directions: swap the two lambdas in the `swiped(...)` calls and the two icons/colors in `SwipeToBookmarkCallback`.
- Play a sound only on bookmark: remove `else soundPlayer.playBookmarkRemoved()` in `PaperActionsViewModel.setBookmarked`.
- Show the newest collection first: add `DESC` in `CollectionDao`.
