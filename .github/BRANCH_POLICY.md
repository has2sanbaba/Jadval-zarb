# Branch policy

## Intended permanent topology

- `main` is the default and only long-lived branch.
- Repository changes should be committed to `main`; do not retain feature, deployment, or personal branches.
- Preserve ancestry. Do not force-push, rebase published history, or squash away useful commits.
- Before removing any non-main branch, verify that every legitimate commit on it is reachable from `main` and inspect its tree for changes not present in `main`.
- Keep useful tags; never move or delete a published release tag to retry a release.

Some hosted coding environments supply a fixed task branch that cannot be renamed or replaced. If such an environment requires a temporary remote ref to transfer work, merge it without squashing only after CI passes, verify its commits are ancestors of `main`, then delete that remote ref. Do not treat it as a permanent repository branch.

## CI and release refs

- Android CI runs on pushes to `main`, manual dispatch from `main`, and review changes targeting `main` while a hosted environment requires a transfer branch.
- Release automation accepts only a commit reachable from `main`; release tags are version refs, not branches.
- The Android release workflow must not create deployment or maintenance branches.

## Enforcement status

As of the 2026-12-20 repository audit, GitHub reports `main` as the default branch and the remote had only `main` after the already-merged application branch was deleted. The repository rulesets endpoint returned an empty list. The connected GitHub integration returned HTTP 403 for branch-protection administration/read access, so protection against deletion/force-push and a technical restriction on creating other branches could not be configured or verified in this session. This document describes policy; it is not proof that GitHub enforces it.

A repository administrator should configure and verify rules that prevent deletion and non-fast-forward updates to `main`, and restrict branch creation to `main`, if the repository plan and permissions support those rules. Do not claim that branch creation is technically blocked until the active ruleset is visible in GitHub settings/API and has been checked.
