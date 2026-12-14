# General: work outside an issue branch

## AI prompts

### Prompt 1

- **Tool:** Claude Code (Claude Sonnet 5.5)
- **By:** Işık Dönger
- **Time:** 2026-12-14 20:30

> Background (from the session that started this one):
> This is a CTIS487 Android project. AGENTS.md says every AI prompt must be logged for the demo, and relies on this hook for Claude Code. While working on issue 3 on Windows, the hook appended nothing and the block had to be added by hand. The fix is separate from the issue 3 branch.
>
> Task:
> Fix `.claude/hooks/log-prompt.sh` so it logs prompts on Windows Git Bash. It has no `jq` there, and `command -v python3` finds the Microsoft Store stub, which exists but fails to run, so the prompt comes out empty and the script exits silently. Make it fall back to a Python that actually runs (for example test `python3 -c 'pass'`, then try `python`, and `py -3`), and read the JSON as UTF-8 so non-ASCII names and prompts survive. Done: piping a sample `{"prompt":"ışık test"}` into the script appends a correct block to the branch's file under `docs/ai-log/`, and the test block is removed afterwards. Do not commit or push without the user's permission.
>
> Shared notes folder for this group of sessions (outside the repo; read siblings' notes there, leave hand-over notes or large findings there instead of pasting them into messages): C:\Users\isikd\AppData\Local\Claude-Data\claude_pzs8sxrjxfjjc\side-session-notes\local_1a2a119e-37a1-4053-a280-ad085fd712db

**Result:** Changed `.claude/hooks/log-prompt.sh`: it now picks a Python that really runs, passes the prompt through as UTF-8, and no longer breaks the template on branch names with `/`. This block was added by hand because the hook was still broken when the prompt arrived.

## Match report

- **Lecture / lab match:** none. This is team tooling (a Bash hook), not Android code.
- **Requirements:** no FR / NFR or rubric item. It serves the course's AI usage rule that every prompt is shown in the demo.
- **Graded constraints:** no app code changed.
- **Build and test:** `assembleDebug` not run (no app or Gradle change). The hook was tested on Windows Git Bash with `ışık test`, and in a temporary repo on an `issue-99-…` branch with two prompts, including a multi-line one with quotes and an emoji. Not tested on macOS or Linux.

## What I must be able to explain in the demo

### How it works
Claude Code runs the `UserPromptSubmit` hook on every prompt and sends it JSON on standard input. The script takes the `prompt` field (with `jq`, or else Python), picks the log file from the branch name and inserts a numbered block.

### Key files
- `.claude/hooks/log-prompt.sh`: the hook script.
- `.claude/settings.json`: tells Claude Code to run it on each prompt.
- `docs/ai-log/TEMPLATE.md`: copied when a branch has no log file yet.

### Likely instructor questions (with short answers)
- **Q:** Why did nothing get logged on Windows? **A:** `python3` was the Microsoft Store placeholder. It exists but fails to run, so the prompt was empty and the script exited.
- **Q:** How is that fixed? **A:** The script runs `python3`, `python` and `py -3` in turn and uses the first that works and is Python 3.
- **Q:** Why read and write bytes? **A:** Windows Python otherwise uses the system code page, which breaks characters such as `ş`.
- **Q:** Why did `sed` fail? **A:** `/` separated the parts of the command, and the branch name contains `/`. It now uses `|`.
- **Q:** Can the hook block a prompt? **A:** It is written not to: when it can't log, it exits with status 0.

### Live change I could make on request
- Add another Python command to the candidate list in the `for` loop.
- Change the `**Tool:**` text in the `block=` line.
