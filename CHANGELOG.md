# Changelog

## [6.1-EXT] — EXTENDED fork (this repository)

Base: upstream `6.0.1` (archived). Version bumped to `6.1-EXT` / versionCode `610`.

### Added — new modules (root **and** rootless, no engine required)
- **Net Toolkit** (`com.zalexdev.stryker.netkit`)
  - Multi-threaded TCP connect **port scanner** (32-thread pool, Top-100 / Web-DB /
    custom ranges up to 4096 ports) with **banner grabbing** and clipboard/file export.
  - **Raw UDP DNS resolver** implemented in-app (RFC 1035, compression-aware):
    A, AAAA, MX, TXT, PTR queries against any resolver you choose.
  - **Whois** with automatic IANA referral chain (port 43).
  - **HTTP/TLS inspector**: status codes, full headers, redirect chain (≤6 hops),
    X.509 certificate subject/issuer/validity.
  - **Subnet calculator**: network, netmask, wildcard, broadcast, host ranges, RFC 3021 handling.
- **Payload Lab** (`com.zalexdev.stryker.payloadlab`)
  - **Reverse-shell generator** — 13 payload families: `bash`, `bashudp`, `nc`, `ncb`
    (mkfifo), `python`, `pythonw`, `perl`, `php`, `ruby`, `powershell`, `awk`,
    `openssl`, `telnet`, plus ready-to-run `msfvenom` commands and handler one-liner.
  - **Encoders**: Base64, URL, Hex (encode; Base64/URL decode).
  - **Digests**: MD5, SHA-1, SHA-256, SHA-512.
  - **Wordlist generator**: prefix/suffix, a-z/A-Z/0-9/symbol charsets, length 1–6,
    300k-entry safety cap, saves into the Stryker share dir for the WiFi wordlist picker.
  - Copy / share / save for every generated artifact.
- **Device Recon** (`com.zalexdev.stryker.recon`)
  - *No root:* build/fingerprint/ABI/SELinux profile, network interfaces with MAC + MTU +
    addresses, ARP table (`/proc/net/arp`), route table decode (`/proc/net/route`),
    listening TCP sockets parsed from `/proc/net/tcp` and `tcp6` (little-endian hex decode).
  - *With root:* one-tap `iptables -L -n -v`, `/proc/mounts`, full `getprop`,
    third-party package list, raw tcp/udp socket tables via `su`.
  - Full timestamped report export.
- **New HID payloads** bundled in `app/src/main/assets/hid/payloads/`:
  `win_wifi_key_dump.ducky`, `linux_sysinfo_grab.ducky`, `macos_sysinfo_grab.ducky`.
- Drawer section **EXTENDED · NO ROOT NEEDED** with the three modules; all registered as
  VM-independent so they unlock instantly on any engine (or none).
- `docs/building.md` — how to build the fork.

### Changed
- `app/build.gradle`: `versionCode 601 → 610`, `versionName "6.0.1" → "6.1-EXT"`.
- Repository restructured from APK-mirror to **source fork**: upstream 6.0.1 tree vendored
  with original releases preserved under `releases/`.

### Compatibility notes
- New modules are additive; no upstream class behavior changed except drawer wiring
  (MainActivity specs/routing) and layout additions.
- Self-built APKs carry a different signature than the official release: uninstall the
  upstream app first (back up `/sdcard/Stryker`).

---

## Upstream history (reproduced from official release notes)

### 6.0.1 hotfix (2026-08-13) — *the base of this fork*

#### Fixed
- **Data loss when upgrading from pre-4.5R installs.** The guard before deleting the old
  chroot required all four of its mounts to be present, so a partly detached chroot — and
  the pre-4.5R layout, which binds the whole `/sdcard` at `<root>/sdcard` instead of
  `<root>/sdcard/Stryker` — read as "nothing mounted". The delete then followed the live
  bind into internal storage. Mount detection is now layout-agnostic, every recursive
  delete is gated on it and fails closed when `/proc/mounts` cannot be read, and `killroot`
  detaches both bind layouts plus anything else left under the chroot.
- **Install no longer proceeds after a failed cleanup**, instead of extracting the rootfs
  over a live mount.
- **"no usable tar" on devices without root.** Missing root is now named as the cause, and
  the pre-check no longer starts a chroot install without root — it offers the rootless
  engine instead of a dead end.
- **Captured handshakes never reached the `captured` folder.** Falls back to a mount-master
  root shell.
- **Wordlists were not listed.** Now listed by the app in both engines.
- **Terminal crashed on launch** with `Cannot create component config directory`. Repaired,
  with a fallback to built-in defaults.

#### Changed
- CI builds again: lint no longer aborts the library modules (thanks @kylefmohr, #40).

### 6.0 — Rootless engine & Debian (2026-08-09)

#### Added
- **Rootless QEMU engine** — full toolset without root: arm64 VM (SLIRP networking, QMP
  control, 9p share, USB passthrough). New `engine/` package with VM probe, boot stages,
  live stats and benchmark.
- **Root-free network scanner** — mDNS, SSDP, NetBIOS, SNMP, rDNS, Cast and TCP-connect
  probes with device classification; ARP table via a new `neigh.c` JNI helper.
- **Cameradar** — RTSP camera discovery.
- **Apple WLOC** geolocation lookup for BSSIDs.
- Engine-select and QEMU-install steps in the intro; VM settings screen; reworked dashboard.

#### Changed
- **Chroot moved from Alpine to Debian trixie** — same rootfs the rootless VM boots.
- Version 4.5R → 6.0; ABI narrowed to **arm64-v8a**.
- Reworked Wi-Fi dialog, local-network list, installer service and VNC install flow.
- Terminal resizes properly via in-band resize frames through `stryker-ptyd`.

#### Removed
- **RouterScan module**, VNC desktop wallpapers, Alpine-era assets.

### Older versions

Upstream release history (4.0, 3.0, 2.x, 1.x):
<https://github.com/zalexdev/strykerapp/releases>.
