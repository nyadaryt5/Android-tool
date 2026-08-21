# Contributing

Thanks for helping make the EXTENDED fork better!

## Scope of this repository

This is a **GPL-3.0 source fork** of the archived upstream
[zalexdev/strykerapp](https://github.com/zalexdev/strykerapp) (base 6.0.1),
plus a documentation/distribution hub. Upstream no longer accepts changes, so
all new work happens here.

## What we accept

- New modules and improvements to the EXTENDED toolset (`netkit`, `payloadlab`, `recon`)
- Bug fixes against the forked source
- Documentation fixes and additions (`README.md`, `docs/`)
- Release-metadata corrections (checksums, links, changelog)

## Conventions

- Keep modules self-contained under `com.zalexdev.stryker.<module>`
  (matches upstream structure; see upstream contributing notes).
- Reuse `Core.java` helpers (SharedPreferences, SQLite, root execution via
  `generateSuProcess()`) rather than re-rolling them.
- New UI should match the Material 3 look used throughout: `MaterialCardView`
  with 20dp corners + 1dp `light_lite_contrast` stroke, 14dp input corners,
  52dp primary buttons, monospace output views.
- **Rootless-first:** anything new should work without root whenever possible —
  register engine-independent drawer items in `VM_INDEPENDENT_IDS`.
- Java 8 source level; minSdk 24 — avoid APIs added after Android 7.0 unless
  guarded by `Build.VERSION.SDK_INT` checks.
- No new third-party dependencies for EXTENDED modules (keep them auditable).

## What we don't accept

- **Modified or re-signed APKs in `releases/`.** That directory keeps the
  byte-identical upstream artifact. If you believe it is tampered with, open
  an issue with the SHA-256 mismatch — not a PR replacing the binary.
- Anything that facilitates attacking systems without authorization. This
  project is for authorized security testing, education and research only.

## Pull request process

1. Open an issue first for anything non-trivial.
2. One concern per PR; keep diffs minimal.
3. State how you tested (device, Android version, engine: chroot / VM / none).
4. If you touch `releases/SHA256SUMS`, include the exact `sha256sum` output
   in the PR description and explain the discrepancy.

## Commit style

- Imperative subject ≤ 72 chars, prefixed by area:
  `netkit: add UDP scan mode`, `docs: clarify adapter chipsets`, `payloadlab: fix b64 decode`.
