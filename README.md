# StrykerOSS EXTENDED — Mobile Pentest Suite for Android

> **An enhanced, actively-maintained fork of [StrykerOSS](https://github.com/zalexdev/strykerapp)** —
> the free and open-source mobile penetration-testing suite for Android by **zalexdev**.
> Upstream was archived on 2026-02-25; this fork carries the final code forward and adds new
> tooling that is **equally powerful on rooted and rootless devices**.
> Authorized testing, education and research only.

[![Fork version](https://img.shields.io/badge/fork%20version-6.1--EXT-blue)](CHANGELOG.md)
[![Base](https://img.shields.io/badge/upstream%20base-6.0.1-lightgrey)](https://github.com/zalexdev/strykerapp)
[![Platform](https://img.shields.io/badge/platform-Android%207.0%2B-brightgreen)](docs/requirements.md)
[![ABI](https://img.shields.io/badge/ABI-arm64--v8a-orange)](docs/requirements.md)
[![License](https://img.shields.io/badge/license-GPL--3.0-lightgrey)](LICENSE)

---

## What is this repository?

| Part | What it is |
|---|---|
| `app/`, `terminal/`, `NeoLang`, `NeoTermBridge`, `Xorg`, `chrome-tabs` | **Full application source** — upstream `zalexdev/strykerapp` at 6.0.1 **plus the EXTENDED modules below** |
| `releases/StrykerOSS-6.0.apk` | The official, unmodified upstream 6.0 release APK (installable today, see `SHA256SUMS`) |
| `docs/` | Installation, requirements, module guide, building, FAQ |

- **Package:** `com.zalexdev.stryker`
- **Fork version:** `6.1-EXT` (versionCode 610, above upstream 6.0.1)
- **Min SDK:** 24 (Android 7.0) · **Target SDK:** 28 · **ABI:** arm64-v8a
- **License:** [GNU GPL v3.0](LICENSE) — see [NOTICE](NOTICE) for upstream attribution

## ✨ What the EXTENDED fork adds

Three new drawer modules under **EXTENDED · NO ROOT NEEDED** — pure-Java implementations that run
identically on rooted chroot devices, the rootless QEMU VM, and fully unrooted installs with no
engine started at all:

| New module | What it does | Root? |
|---|---|---|
| **Net Toolkit** | Multi-threaded TCP **port scanner** (Top-100 / Web-DB / custom ranges) with **banner grab** and CSV/TXT export · **raw UDP DNS resolver** (A / AAAA / MX / TXT / PTR, custom resolver) · **Whois** with IANA referral chain · **HTTP/TLS inspector** (status, headers, redirect chain, certificate subject/issuer/expiry) · **subnet calculator** (CIDR math, wildcard, host ranges) | ❌ none |
| **Payload Lab** | **Reverse-shell generator** — 13 payloads (bash, bash-udp, nc, nc-mkfifo, python3, python-win, perl, php, ruby, powershell, awk, openssl, telnet) + msfvenom commands with listener · **encoders** (Base64 / URL / Hex) · **digests** (MD5 / SHA-1 / SHA-256 / SHA-512) · **wordlist generator** (mask-based, prefix/suffix, 4 charsets, 300k cap) with copy/share/save | ❌ none |
| **Device Recon** | No-root host intelligence: build/SELinux profile, interface + MAC + MTU enumeration, `/proc/net/arp`, route table decode, listening TCP sockets parsed from `/proc/net/tcp[6]` · **Root deep-dive** (when `su` is present): iptables rules, mounts, full getprop, third-party package list, raw socket tables · one-tap full report export | ✅ both |

Plus, for rooted/gadget users:

- **3 new bundled DuckyScript payloads** (`assets/hid/payloads/`):
  `win_wifi_key_dump.ducky`, `linux_sysinfo_grab.ducky`, `macos_sysinfo_grab.ducky`

Everything upstream had is still there — see the capabilities table below.

## Upstream capabilities (kept)

| Module | Description |
|---|---|
| **Dashboard** | Live overview of the engine (chroot / VM), USB adapters, mounted state and quick actions. |
| **Rootless QEMU engine** | Full toolset without root: arm64 VM with SLIRP networking, QMP control, 9p share and USB passthrough. |
| **WiFi networks** | Scan, deauth, handshake capture, WPS attacks (Pixie Dust, common pins, custom pins) via monitor-mode adapters. |
| **Handshakes** | Local storage, rename, share, OnlineHashCrack export, on-device Hashcat cracking. |
| **MAC changer** | Inline + dedicated MAC randomizer with persistent profiles. |
| **WhisperPair (BLE)** | Fast Pair discovery, CVE-2025-36911 check and exploit chain, account-key write, HFP audio capture. |
| **Local network** | Host discovery, port scans, OS fingerprinting, exploit dispatch with live terminal. |
| **Nmap** | Direct Nmap interface with custom scripts, NSE, exported reports. |
| **Web scanner (Nuclei)** | Multi-target scans with severity-grouped findings and evidence. |
| **Cameradar** | RTSP camera discovery. |
| **Arsenal** | Custom exploit/scanner database with `{IP}`, `{PORT}`, `{MAC}`, `{GW}`, `{MASK}` templates. |
| **HID Attacks** | DuckyScript (Hak5 v1+v3) USB HID injection, 7 keyboard layouts. |
| **USB Arsenal** | USB-gadget profiles: HID, mass-storage, RNDIS/ECM/ACM, custom VID/PID, `.img`/`.iso` mount. |
| **Metasploit** | Native MSF console with sessions, payload generation, module browser. |
| **GeoMac** | OSM map of captured BSSIDs/handshakes, KML/CSV export, Apple WLOC lookup. |
| **VNC desktop** | In-chroot XFCE + x11vnc, viewed in-app. |
| **Terminal** | Built-in terminal straight into the chroot/VM with in-band PTY resize. |
| **Core manager** | Mount/unmount/repair the environment, manage components. |

## Install (prebuilt)

The only prebuilt binary in this repo is the **official upstream 6.0 APK** (this fork does not
publish signed APKs yet — build your own, see below):

```bash
cd releases
sha256sum -c SHA256SUMS        # verify integrity first
adb install StrykerOSS-6.0.apk
```

```
SHA-256: d57a4c36d8efb24ba51f4ec4d6459097061dea93a383fef02a2dd89368573752
```

## Build the EXTENDED fork

```bash
./gradlew assembleDebug        # debug APK → app/build/outputs/apk/debug/
./gradlew assembleRelease      # minified release (sign per docs/building.md)
```

Requires JDK 17, Android SDK (compileSdk 33), NDK (ndk-build) and ~2 GB disk.
Full walkthrough → [docs/building.md](docs/building.md)

> Note: a self-built APK is signed with *your* key, so it can't update the official install
> in place — uninstall the upstream app first (back up `/sdcard/Stryker`).

## Documentation

| Document | Contents |
|---|---|
| [docs/building.md](docs/building.md) | How to build the fork (toolchain, signing, CI notes) |
| [docs/installation.md](docs/installation.md) | Install, verify, first-run setup, upgrading |
| [docs/requirements.md](docs/requirements.md) | Device, kernel and hardware requirements |
| [docs/modules.md](docs/modules.md) | Per-module usage guide (incl. the new EXTENDED modules) |
| [docs/faq.md](docs/faq.md) | Troubleshooting and frequently asked questions |
| [CHANGELOG.md](CHANGELOG.md) | 6.1-EXT changes + upstream 6.0/6.0.1 notes |

## Roadmap ideas

- [ ] Publish signed 6.1-EXT APK builds + `SHA256SUMS` in `releases/`
- [ ] Net Toolkit: UDP scan mode, service fingerprint DB, scan profiles persisted in SQLite
- [ ] Payload Lab: staged payloads, listener cheat-sheet, HTTPS/SMB delivery snippets
- [ ] Device Recon: diff two reports, background scheduled recon
- [ ] Wire EXTENDED exports into the Handshakes/Arsenal file pickers

## License & attribution

StrykerOSS is © 2021–2026 **zalexdev**, licensed
[GNU GPL v3.0](LICENSE). This fork redistributes the upstream source and the unmodified upstream
6.0 release APK with full attribution — see [NOTICE](NOTICE). EXTENDED additions are © fork
contributors, same license.

## ⚠️ Disclaimer

StrykerOSS (and this fork) is provided **for authorized security testing, education and research
only**. You are responsible for complying with all applicable laws and for obtaining explicit
permission before testing any system or device you do not own. The upstream authors and fork
maintainers accept no liability for misuse.
