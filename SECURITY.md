# Security Policy

## Supported scope

This repository hosts **one binary artifact** (`releases/StrykerOSS-6.0.apk`)
and documentation. There is no running service and no source built here.

## Reporting an issue

| Problem | What to do |
|---|---|
| APK checksum mismatch / suspected tampering | Open an issue **immediately** with the computed `sha256sum` output |
| Documentation that leads to unsafe setup | Open an issue or PR |
| Vulnerability in the StrykerOSS app itself | Upstream is archived; disclose to the upstream author (zalexdev) per their channels, or document it in an issue here for community awareness |

## Integrity controls

- `releases/SHA256SUMS` pins the APK hash
  (`d57a4c36d8efb24ba51f4ec4d6459097061dea93a383fef02a2dd89368573752`).
- The APK is the official upstream release asset (same name and size as the
  `v6.0` asset on the upstream Releases page); it is never re-signed or
  modified here.
- Always verify before installing: `cd releases && sha256sum -c SHA256SUMS`.

## Responsible use

StrykerOSS is a dual-use security toolkit. Use it only against systems you own
or have explicit written permission to test. Misuse is the user's sole
responsibility.
