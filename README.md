# StrykerOSS — Mobile Pentest Suite for Android

> **App served by this repository:** [StrykerOSS](https://github.com/zalexdev/strykerapp) **v6.0** — a free and open-source mobile penetration-testing suite for Android, by **zalexdev**.
> Authorized testing, education and research only.

[![Release](https://img.shields.io/badge/release-6.0-blue)](releases/StrykerOSS-6.0.apk)
[![Platform](https://img.shields.io/badge/platform-Android%207.0%2B-brightgreen)](docs/requirements.md)
[![ABI](https://img.shields.io/badge/ABI-arm64--v8a-orange)](docs/requirements.md)
[![License](https://img.shields.io/badge/license-GPL--3.0-lightgrey)](LICENSE)

---

## What is this repository?

The upstream project [`zalexdev/strykerapp`](https://github.com/zalexdev/strykerapp) was
**archived (read-only) on 2026-02-25** and its servers were shut down. This repository keeps the
final **StrykerOSS 6.0** release available together with proper documentation, integrity checksums
and licensing, so the app stays usable and auditable.

```
Android-tool/
├── releases/
│   ├── StrykerOSS-6.0.apk     # The app (built by upstream zalexdev)
│   └── SHA256SUMS             # Integrity checksum for the APK
├── docs/                      # Installation, requirements, module guide, FAQ
│   ├── installation.md
│   ├── requirements.md
│   ├── modules.md
│   └── faq.md
├── LICENSE                    # GNU GPL v3.0 (the app's license)
├── NOTICE                     # Upstream attribution
├── CHANGELOG.md               # 6.0 release notes
├── SECURITY.md                # Vulnerability handling policy
└── CONTRIBUTING.md            # How to contribute to this repo
```

## What is StrykerOSS?

StrykerOSS bundles a curated set of network, wireless and web security tools into a single
Android application with a unified Material UI. It runs a **Debian trixie (arm64) chroot** under
`/data/local/stryker/release` so heavyweight tools (Nmap, Metasploit, Nuclei, Hydra, SearchSploit,
…) execute natively on the device — the same rootfs the **rootless QEMU VM** boots when root is
unavailable. A built-in terminal drops straight into that environment.

- **Package:** `com.zalexdev.stryker`
- **Version:** 6.0 (final upstream release)
- **Min SDK:** 24 (Android 7.0) · **Target SDK:** 28
- **ABI:** arm64-v8a only
- **Upstream source:** [github.com/zalexdev/strykerapp](https://github.com/zalexdev/strykerapp) (archived)

## Capabilities

| Module | Description |
|---|---|
| **Dashboard** | Live overview of the engine (chroot / VM), USB adapters, mounted state and quick actions. |
| **Rootless QEMU engine** | New in 6.0: full toolset without root — arm64 VM with SLIRP networking, QMP control, 9p share and USB passthrough. |
| **WiFi networks** | Scan, deauth, handshake capture, WPS attacks (Pixie Dust, common pins, custom pins) via external monitor-mode adapters. |
| **Handshakes** | Local handshake storage with rename, share, export to OnlineHashCrack and on-device cracking via Hashcat. |
| **MAC changer** | Inline + dedicated MAC randomizer with persistent profiles. |
| **WhisperPair (BLE)** | Fast Pair device discovery, CVE-2025-36911 vulnerability check and exploit chain, account-key write, HFP audio capture. |
| **Local network** | Host discovery, port scans, OS fingerprinting, per-device exploit dispatch with a live terminal. |
| **Root-free network scanner** | mDNS, SSDP, NetBIOS, SNMP, rDNS, Cast and TCP-connect probes with device classification (no root needed). |
| **Nmap** | Direct Nmap interface with custom scripts, NSE, and exported reports. |
| **Web scanner (Nuclei)** | Multi-target Nuclei scans with severity-grouped findings and per-finding evidence. |
| **Cameradar** | RTSP camera discovery (new in 6.0). |
| **Arsenal** | Custom exploit / scanner database with template arguments (`{IP}`, `{PORT}`, `{MAC}`, `{GW}`, `{MASK}`). |
| **HID Attacks** | DuckyScript-compatible USB HID injection (Hak5 v1 + v3 superset), 7 keyboard layouts (US/GB/DE/FR/ES/IT/RU). |
| **USB Arsenal** | USB-gadget profile manager — HID keyboard/mouse, mass-storage, RNDIS/ECM/ACM, custom VID/PID, mount `.img`/`.iso`. |
| **Metasploit** | Native MSF console inside the chroot with sessions, payload generation and module browser. |
| **GeoMac** | OSM-based map of captured BSSIDs / handshakes with WiGLE-style export (KML/CSV); Apple WLOC lookup. |
| **VNC desktop** | Stand up an in-chroot XFCE/Xfce-VNC session and view it locally. |
| **Terminal** | Built-in terminal straight into the chroot/VM, with proper in-band PTY resizing. |
| **Core manager** | Mount / unmount / repair the environment, manage installed components. |

## Requirements

- **Rooted Android device** (Magisk / KernelSU recommended) for the chroot engine — or use the
  new **rootless QEMU engine** on unrooted devices.
- **Android 7.0+**, **arm64-v8a** device, **~1 GB free storage**.
- **External monitor-mode USB Wi-Fi adapter** (AR9271 / RTL88XXAU recommended) for handshake
  capture and deauthentication.
- **Gadget-capable kernel** (optional) for HID Attacks / USB Arsenal — see
  [docs/requirements.md](docs/requirements.md).

## Install

1. Verify the APK checksum (recommended):

   ```bash
   cd releases
   sha256sum -c SHA256SUMS
   # expected: StrykerOSS-6.0.apk: OK
   ```

   ```
   SHA-256: d57a4c36d8efb24ba51f4ec4d6459097061dea93a383fef02a2dd89368573752
   Size:    20,892,858 bytes
   ```

2. Install on your device:

   ```bash
   adb install releases/StrykerOSS-6.0.apk
   ```

3. First launch walks you through the installer: root grant, permissions, engine selection
   (chroot vs. rootless VM), Debian core download and optional components
   (Metasploit, Nuclei, Hydra, SearchSploit).

Full walkthrough → [docs/installation.md](docs/installation.md)

## Documentation

| Document | Contents |
|---|---|
| [docs/installation.md](docs/installation.md) | Step-by-step install, first-run setup, engine selection |
| [docs/requirements.md](docs/requirements.md) | Device, kernel and hardware requirements |
| [docs/modules.md](docs/modules.md) | Per-module usage guide |
| [docs/faq.md](docs/faq.md) | Troubleshooting and frequently asked questions |
| [CHANGELOG.md](CHANGELOG.md) | What changed in 6.0 |

## Upstream history

Upstream also published a **6.0.1 hotfix** (2026-08-13) fixing, among other things, a data-loss
bug when upgrading from pre-4.5R installs. This repository ships the **6.0** APK; if you are
upgrading from a very old Stryker install, review the 6.0.1 notes in
[docs/faq.md](docs/faq.md) before installing. All upstream releases are listed at
[zalexdev/strykerapp releases](https://github.com/zalexdev/strykerapp/releases).

## License & attribution

StrykerOSS is © 2021–2026 **zalexdev**, licensed under the
[GNU General Public License v3.0](LICENSE). This repository redistributes the official upstream
release APK unmodified; see [NOTICE](NOTICE) for full attribution. Bundled third-party components
keep their own GPL-compatible licenses (see the in-app *About → Open-source licenses* screen).

## ⚠️ Disclaimer

StrykerOSS is provided **for authorized security testing, education and research only**. You are
responsible for complying with all applicable laws and for obtaining explicit written permission
before testing any system or device you do not own. The upstream authors and the maintainers of
this mirror accept no liability for misuse.
