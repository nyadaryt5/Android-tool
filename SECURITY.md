# Security Policy

## Supported scope

This repository hosts:

1. **Source code** of the EXTENDED fork (`app/` and sibling modules).
2. **One binary artifact** (`releases/StrykerOSS-6.0.apk`) — the official
   upstream release, kept unmodified.
3. Documentation. There is no running service.

## Reporting an issue

| Problem | What to do |
|---|---|
| Vulnerability in the forked source (EXTENDED modules or elsewhere) | Open an issue here (or a draft advisory PR). Prefer issues for anything reproducible without privileged setup. |
| APK checksum mismatch / suspected tampering | Open an issue **immediately** with the computed `sha256sum` output |
| Vulnerability in upstream StrykerOSS itself | Upstream is archived; notify the upstream author (zalexdev) and/or document it in an issue here for community awareness |
| Documentation that leads to unsafe setup | Open an issue or PR |

## Integrity controls

- `releases/SHA256SUMS` pins the APK hash
  (`d57a4c36d8efb24ba51f4ec4d6459097061dea93a383fef02a2dd89368573752`).
- The APK is the official upstream release asset (same name and size as the
  `v6.0` asset on the upstream Releases page); it is never re-signed or
  modified here.
- Always verify before installing: `cd releases && sha256sum -c SHA256SUMS`.
- Fork APKs you build yourself are signed with your own key — verify with
  `apksigner verify --print-certs` and distribute hashes alongside.

## Responsible use

StrykerOSS is a dual-use security toolkit. Use it only against systems you own
or have explicit written permission to test. Misuse is the user's sole
responsibility.
