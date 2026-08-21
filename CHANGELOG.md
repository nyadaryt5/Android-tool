# Changelog

This file documents the release shipped in this repository. StrykerOSS is
developed upstream at [zalexdev/strykerapp](https://github.com/zalexdev/strykerapp)
(now archived); the notes below are reproduced from the official upstream
release notes.

## [6.0] — Rootless engine & Debian  *(shipped here as `releases/StrykerOSS-6.0.apk`)*

Released upstream on 2026-08-09 (tag `v6.0`).

### Added
- **Rootless QEMU engine** — full toolset without root: the app boots an arm64 VM
  (SLIRP networking, QMP control, 9p share, USB passthrough) and routes tools into
  the guest. New `engine/` package with VM probe, boot stages, live stats and benchmark.
- **Root-free network scanner** — mDNS, SSDP, NetBIOS, SNMP, rDNS, Cast and TCP-connect
  probes with device classification; ARP table read via a new `neigh.c` JNI helper.
- **Cameradar** — RTSP camera discovery with its own install stage.
- **Apple WLOC** geolocation lookup for BSSIDs.
- Engine-select and QEMU-install steps in the intro; VM settings screen; reworked
  dashboard with sparkline and ring widgets.

### Changed
- **Chroot moved from Alpine to Debian trixie** — same rootfs the rootless VM boots.
  Builds below 6 keep reading the legacy manifest keys, which are never repointed.
- Version 4.5R → 6.0; ABI narrowed to **arm64-v8a**.
- Reworked Wi-Fi dialog, local-network list, installer service and VNC install flow.
- Terminal now resizes properly: in-band resize frames through `stryker-ptyd`, so
  full-screen programs reflow on rotate.

### Removed
- **RouterScan module** — scanner, adapter, service, terminal and layouts.
- VNC desktop wallpapers.
- Alpine-era assets: `busybox32`, `boot_bash`, `bootroot_login`, `ash_exec`,
  `adaps.sqlite`, auth wordlists.

---

### Upstream hotfix: 6.0.1 (2026-08-13)

Upstream followed up with a 6.0.1 hotfix. It is **not** included in this
repository but matters if you upgrade from a very old install — most notably it
fixes a **data-loss bug when upgrading from pre-4.5R installs** (a partly
detached chroot could cause the installer's recursive delete to follow a live
bind mount into internal storage). See [docs/faq.md](docs/faq.md) for the full
list and guidance.

## Older versions

Upstream release history (4.0, 3.0, 2.x, 1.x) is available at
<https://github.com/zalexdev/strykerapp/releases>. Those builds use the legacy
Alpine chroot and are not distributed here.
