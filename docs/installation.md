# Installation Guide

> StrykerOSS 6.0 · package `com.zalexdev.stryker` · arm64-v8a
>
> **Want the EXTENDED fork features (6.1-EXT)?** This page covers installing the
> official prebuilt APK. The fork is built from source — see
> [building.md](building.md). Remember: a self-built fork APK has a different
> signature, so uninstall the official app first (back up `/sdcard/Stryker`).

## 1. Verify the APK

Always verify the checksum before installing an APK from any mirror, including this one:

```bash
cd releases
sha256sum -c SHA256SUMS
# StrykerOSS-6.0.apk: OK
```

Expected values:

| Property | Value |
|---|---|
| SHA-256 | `d57a4c36d8efb24ba51f4ec4d6459097061dea93a383fef02a2dd89368573752` |
| Size | 20,892,858 bytes |
| Upstream release | [`zalexdev/strykerapp` tag `v6.0`](https://github.com/zalexdev/strykerapp/releases/tag/v6.0) |

The file in this repo is byte-identical to the official upstream release asset
(same name, same size, taken from the upstream Releases page).

## 2. Install

With a device connected via ADB (USB debugging enabled):

```bash
adb install releases/StrykerOSS-6.0.apk
```

or copy the APK to the device and install it with any file manager
(allow "install unknown apps" for that app).

## 3. First launch (in-app installer)

On first launch the installer (`AppIntroActivity`) walks you through:

1. **Root grant** — grant `su` when Magisk/KernelSU prompts
   *(rooted devices only; unrooted devices skip to step 3)*.
2. **Runtime permissions** — storage, location, notifications, Bluetooth, audio.
3. **Engine selection** *(new in 6.0)*:
   - **Chroot** — Debian trixie arm64 rootfs mounted at `/data/local/stryker/release`.
     Requires root. Best performance, full tool compatibility.
   - **Rootless QEMU VM** — the same rootfs booted as an arm64 VM. No root needed;
     SLIRP networking, 9p storage share, USB passthrough.
4. **Core download** — the Debian core image (`chroot64-debian.tar.gz`) is
   downloaded and unpacked. ~1 GB of free space required.
5. **Optional components** — Metasploit, Nuclei, Hydra, SearchSploit, Cameradar
   can be installed now or later from the Core manager.

## 4. Post-install

- **Terminal:** drawer → *Terminal* (or the separate **Stryker Terminal** launcher
  icon) drops you straight into the chroot/VM shell.
- **Wi-Fi attacks:** plug in a supported monitor-mode USB adapter
  (AR9271 / RTL88XXAU recommended); it appears on the Dashboard.
- **HID / USB Arsenal:** requires a gadget-capable kernel — see
  [requirements.md](requirements.md).

## Upgrading

- From **4.5R or 5.x**: 6.0 moves the chroot from Alpine to Debian trixie. The
  installer migrates the layout; your handshakes, wordlists and Arsenal entries
  live in app storage and survive the upgrade.
- From **pre-4.5R (e.g. 4.0)**: ⚠️ upstream 6.0 had a data-loss bug on exactly
  this upgrade path, fixed in the 6.0.1 hotfix. **Back up `/sdcard/Stryker`
  and the app's data first**, or install upstream 6.0.1 instead. See
  [faq.md](faq.md#i-am-upgrading-from-a-very-old-40-pre-45r-install).

## Uninstall

1. In-app: Core manager → unmount the chroot first.
2. Then uninstall the app normally. Leftover environment files can be removed
   with `/data/local/stryker` cleanup as root (the bundled `killroot` script
   performs this during uninstall flows).
