# Contributing

Thanks for helping keep this mirror useful!

## Scope of this repository

This is a **documentation and distribution mirror** for the final upstream
StrykerOSS release. The upstream application code lives (archived) at
[zalexdev/strykerapp](https://github.com/zalexdev/strykerapp) and is not
developed here.

## What we accept

- Documentation fixes and improvements (`README.md`, `docs/`)
- Corrections to release metadata (`CHANGELOG.md`, checksums, links)
- Issue triage help and FAQ additions based on reproducible findings

## What we don't accept

- **Modified or re-signed APKs.** The artifact in `releases/` must remain the
  byte-identical upstream release. If you believe the file is corrupted or
  tampered with, open an issue with the SHA-256 mismatch — do not open a PR
  replacing the binary.
- Application source-code changes (upstream is archived; forks should live in
  their own repositories).
- Anything that helps attack systems without authorization. This project is
  for authorized security testing, education and research only.

## Pull request process

1. Open an issue first for anything non-trivial.
2. One concern per PR; keep diffs minimal.
3. If you touch `releases/SHA256SUMS`, include the exact `sha256sum` output in
   the PR description and explain the discrepancy.

## Commit style

- Imperative subject line, ≤ 72 characters (`docs: clarify adapter chipsets`)
- Prefix with area when useful: `docs:`, `release:`, `meta:`
