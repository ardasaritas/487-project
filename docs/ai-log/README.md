# AI log

The course requires every AI prompt to be shown in the demo, and every member to be able to explain any part of the project. This folder is that record. **AI agents fill it in automatically; nobody writes it by hand.**

- One file per issue: `issue-<number>.md` (e.g. `issue-5.md`), created from [`TEMPLATE.md`](TEMPLATE.md).
- The issue number comes from the branch name `issue-<number>-<short-name>`. Work not on an issue branch goes to `general.md`.
- Files are committed with the code, so each PR carries its own prompts and demo notes.

How it is filled:

| What | Who writes it | When |
|---|---|---|
| Prompt (verbatim) | Claude Code: the `UserPromptSubmit` hook in `.claude/settings.json`. Other agents: the agent itself, per `AGENTS.md` | At the start of every prompt |
| Result under each prompt | The agent | At the end of every prompt |
| Demo notes | The agent | Updated after every change, finalised before the PR |

On Sunday, `docs/ai-log/` is the prompt list we show in the presentation and the question bank for rehearsal.
