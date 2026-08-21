# Requirements

## Device

| Requirement | Details |
|---|---|
| OS | Android **7.0 (API 24)** or newer |
| ABI | **arm64-v8a only** (6.0 dropped 32-bit support) |
| Storage | **~1 GB** free internal space for the Debian core, tools and signatures |
| Root | **Chroot engine:** rooted device (Magisk or KernelSU recommended). **Rootless engine:** no root needed (QEMU VM) |
| Architecture notes | Heavy tools (Nmap, Metasploit, Nuclei, Hashcat, Hydra) run inside Debian trixie arm64, natively in chroot or inside the QEMU VM |

## Engine comparison (new in 6.0)

| | Chroot engine | Rootless QEMU engine |
|---|---|---|
| Root required | Yes (`su`) | No |
| Performance | Native | VM overhead |
| Networking | Host network stack | SLIRP (user-mode) |
| Storage | Bind mounts | 9p share |
| USB | Direct | Passthrough |

Choose **chroot** on rooted devices for best performance; choose **rootless** on
locked-down or stock devices.

## USB Wi-Fi adapter (wireless auditing)

Required for monitor mode, deauthentication and handshake capture. Recommended
chipsets:

- **Atheros AR9271** (e.g. Alfa AWUS036NHA)
- **Realtek RTL88XXAU** (e.g. Alfa AWUS036ACH)

The adapter is detected automatically and shown on the Dashboard. The internal
Wi-Fi radio can be used for scanning and WPS work where the driver allows it,
but monitor mode almost always needs an external adapter.

## USB gadget mode (HID Attacks / USB Arsenal)

Optional, for DuckyScript HID injection and USB-gadget profiles. Kernel must have:

```text
CONFIG_USB_CONFIGFS=y
CONFIG_USB_CONFIGFS_F_HID=y
CONFIG_USB_CONFIGFS_MASS_STORAGE=y   # mass-storage profiles
CONFIG_USB_CONFIGFS_RNDIS=y          # network profiles
CONFIG_USB_CONFIGFS_ECM=y            # network profiles
```

Plus kernel ≥ 3.19 and a populated `/sys/class/udc/`.
NetHunter kernels, KernelSU-Next kernels and most modern OEM kernels satisfy
this out of the box.

## Bluetooth (WhisperPair)

Bluetooth LE capable device; Android location permission is required for BLE
scanning. WhisperPair targets Fast Pair devices (CVE-2025-36911 research).

## Network requirements

First run downloads the Debian core (~1 GB) and optional components
(Metasploit, Nuclei templates, Hydra, SearchSploit, Cameradar) — a stable
internet connection is required during setup. After setup, most modules work
fully offline.
