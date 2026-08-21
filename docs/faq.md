# FAQ & Troubleshooting

## What exactly is this repository now?

Two things:

1. A **GPL-3.0 source fork** of the archived upstream StrykerOSS (base 6.0.1),
   extended with three new modules — Net Toolkit, Payload Lab and Device
   Recon — that work on **both rooted and rootless devices**. See
   [CHANGELOG.md](../CHANGELOG.md).
2. A distribution hub that still carries the **official upstream 6.0 APK**
   (verified via `releases/SHA256SUMS`) for users who just want the
   original prebuilt release.

## How do I get the new EXTENDED features?

Build the fork yourself — this repo does not yet publish signed fork APKs:

```bash
./gradlew assembleDebug   # see docs/building.md for toolchain
```

A self-built APK has a different signature than the official one, so
uninstall the upstream app first (back up `/sdcard/Stryker`).

## Do the new modules need root, the chroot, or the VM?

**No.** Net Toolkit, Payload Lab and the no-root half of Device Recon are pure
Java and are registered as VM-independent in the drawer — they run on a
completely stock, unrooted device with no engine installed. Device Recon
gains extra root-only dumps automatically when `su` is present.

## Is this app malware? Is it safe to install?

StrykerOSS is a legitimate, open-source penetration-testing suite published by
zalexdev under GPL-3.0; the upstream source code was public at
[github.com/zalexdev/strykerapp](https://github.com/zalexdev/strykerapp). The
APK in this repository is the official upstream 6.0 release artifact — verify
it against `releases/SHA256SUMS` before installing:

```text
d57a4c36d8efb24ba51f4ec4d6459097061dea93a383fef02a2dd89368573752  StrykerOSS-6.0.apk
```

Security tools are dual-use: only use StrykerOSS on systems you own or are
explicitly authorized to test.

## Is this repo affiliated with zalexdev?

No. This is an independent community mirror/documentation repo. Upstream
development ended when the project was archived; we distribute the unmodified
official APK with attribution (see [NOTICE](../NOTICE)).

## Why did upstream shut down?

The upstream repository was archived (read-only) on **2026-02-25** with an
end-of-life announcement: no further updates, servers permanently shut down,
no support. Offline/local functionality remains fully working, which is why
this mirror exists.

## The app downloads nothing on first launch — why?

Core downloads (Debian rootfs, Metasploit, Nuclei templates…) came from
upstream servers, which are now offline. Check whether the app falls back to
its bundled assets; otherwise components that need a network fetch may be
unavailable. Core modules that work from bundled assets (terminal, HID, USB
Arsenal, MAC changer, root-free scanners) are unaffected.

## I am upgrading from a very old (4.0 / pre-4.5R) install

⚠️ **Read before installing 6.0.** Upstream 6.0 contained a bug where, when
upgrading from pre-4.5R installs with a partly detached chroot, the installer's
recursive cleanup could follow a live bind mount **into internal storage and
delete user data**. Upstream fixed this in the **6.0.1 hotfix** (2026-08-13):

- Mount detection is now layout-agnostic; recursive deletes fail closed when
  `/proc/mounts` cannot be read.
- `killroot` detaches both bind layouts plus anything left under the chroot.
- Install no longer proceeds after a failed cleanup.

The 6.0.1 hotfix also fixed: "no usable tar" mis-reporting missing root on
unrooted devices; captured handshakes not reaching the `captured` folder;
wordlists not being listed; terminal crash
(`Cannot create component config directory`).

**Guidance:** back up `/sdcard/Stryker` (handshakes, wordlists, exports) and
the app data before upgrading, or obtain upstream 6.0.1 from the
[upstream releases page](https://github.com/zalexdev/strykerapp/releases).

## Does it work without root?

Yes — 6.0 introduced a **rootless QEMU engine**: the same Debian trixie rootfs
boots as an arm64 VM with SLIRP networking and a 9p storage share. Select it in
the installer. Expect VM overhead compared to the chroot engine.

## Which Wi-Fi adapter do I need?

Any adapter whose chipset supports monitor mode with mainline Linux drivers on
Android; the commonly recommended ones are **Atheros AR9271** and
**Realtek RTL88XXAU** (e.g. Alfa AWUS036NHA / AWUS036ACH). The internal radio
rarely supports injection.

## HID Attacks says my kernel is unsupported?

Your kernel needs USB gadget configfs support (`CONFIG_USB_CONFIGFS=y`,
`CONFIG_USB_CONFIGFS_F_HID=y`) and `/sys/class/udc/` populated. Most OEM
kernels disable this. NetHunter or KernelSU-Next kernels usually provide it.

## Where is my data stored?

- Chroot/VM rootfs: `/data/local/stryker/release`
- App files (handshakes, wordlists, exports): `/sdcard/Stryker`
- App settings: app-private SharedPreferences/SQLite

## Can I build it from source?

The upstream archive contains the Java 8 sources, JNI code and Gradle build
(`./gradlew assembleRelease`; arm64-v8a, minSdk 24, targetSdk 28). Note the
release was signed with the author's key — a build you produce yourself will
have a different signature and will not install as an *update* over the
official APK without uninstalling first.

## How do I report a problem?

Upstream is archived and no longer accepts issues. For problems specific to
**this repository** (broken checksum, documentation errors, release hosting),
open an issue here using the bug report template. For app bugs, consult
[docs/modules.md](modules.md) and this FAQ first.
