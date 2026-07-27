# Commit hygiene

This skill exists to prevent AI.md drift and bundled commits: earlier in this project, entries were logged before commits were made, and multiple logical steps were sometimes committed together without separate logging.

- Before starting any new prompt that will produce commit-worthy changes, run `git status` and confirm the working tree is clean. If it is not, stop and flag that the previous step was not committed yet.
- After any commit-worthy change is made, commit it immediately before starting the next prompt.
- Only after a commit is made, write or update the AI.md entry.
- Confirm the commit message used in the AI.md entry by checking `git log --oneline -1` rather than recalling or guessing it.
