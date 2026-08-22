# Module Guide

Overview of every module shipped in StrykerOSS 6.1-EXT and how to use it.
New fork modules are marked **EXTENDED** — they live in the drawer section
*EXTENDED · NO ROOT NEEDED* and run on any device: rooted chroot, rootless
VM, or no engine at all.

## Net Toolkit *(EXTENDED)*

Root-free network utilities, all pure Java:

- **TCP Port Scanner** — enter host + ports (or use the Top-100 / Web-DB /
  1-1024 presets). 32 parallel connect probes with banner grabbing; open
  ports stream into the result pane live. Copy or save the result to
  `/sdcard/Stryker/netkit-scan-*.txt`.
- **DNS Lookup** — raw UDP resolver (not the system resolver): pick A / AAAA /
  MX / TXT / PTR and optionally any resolver IP (default 8.8.8.8).
- **Whois** — follows the IANA referral chain automatically.
- **HTTP/TLS Inspector** — GETs a URL showing status, headers and the full
  redirect chain; for HTTPS also prints certificate subject, issuer and
  validity window.
- **Subnet Calculator** — CIDR in (e.g. `10.0.0.5/23`), network/mask/wildcard/
  broadcast/host-ranges out.

## Payload Lab *(EXTENDED)*

Offline payload generation:

- **Reverse Shell Generator** — LHOST/LPORT + type: `bash`, `bashudp`, `nc`,
  `ncb`, `python`, `pythonw`, `perl`, `php`, `ruby`, `powershell`, `awk`,
  `openssl`, `telnet`, `msfvenom`. Copy, share or save to
  `/sdcard/Stryker/payload-*.txt`.
- **Encoders & Hashes** — Base64 / URL / Hex encoders, Base64+URL decoders,
  and one-tap MD5/SHA1/SHA256/SHA512 digests (tap the result to copy).
- **Wordlist Generator** — mask-based: prefix, suffix, charsets
  (a-z/A-Z/0-9/symbols), lengths 1–6, capped at 300k entries. Saves to
  `/sdcard/Stryker/wordlist-*.txt`, ready for the WiFi wordlist picker or Hydra.

## Device Recon *(EXTENDED)*

Host intelligence with two tiers:

- **No root:** device/build fingerprint, ABIs, SELinux state, all network
  interfaces (MAC/MTU/addresses), ARP table, route table, and listening TCP
  sockets — read straight from `/proc/net/*`.
- **Root deep-dive** (when `su` exists): iptables rules, `/proc/mounts`,
  full `getprop`, third-party package list, raw TCP/UDP socket tables.
- **Export full report** — timestamped `.txt` into `/sdcard/Stryker/`.

## Dashboard

Live overview of the active engine (chroot mounted / VM running), attached USB
adapters and quick actions. 6.0 adds sparkline and ring status widgets.

## Terminal

Built-in terminal straight into the chroot or VM — drawer → **Terminal**, or the
separate **Stryker Terminal** launcher icon. Supports proper PTY resize (6.0),
color schemes (Dracula, Solarized, Material…), custom fonts and extra-key rows.

## WiFi networks

Scan nearby networks, then per-network actions:

- **Deauthentication** (requires monitor-mode adapter)
- **Handshake capture** → saved into the Handshakes module
- **WPS attacks**: Pixie Dust, common PINs, custom PIN lists
- Wordlist picker follows the active engine's storage view

## Handshakes

Browser for captured `.cap`/`.pcap` handshakes:

- Rename, share, delete
- Export to **OnlineHashCrack**
- On-device cracking with **Hashcat**

## MAC changer

Change/randomize the MAC of selected interfaces, with persistent profiles.
Works inline from the WiFi list or from the dedicated screen.

## WhisperPair (BLE)

Research module around Google Fast Pair over BLE:

- Discover Fast Pair devices
- Check **CVE-2025-36911**
- Exploit chains: RAW / RETROACTIVE / EXTENDED_RESPONSE
- Post-pair: account-key write, HFP audio capture/passthrough

## Local network

Pick a network, then:

- **Nmap host discovery** and port scans with OS fingerprinting
- Per-device actions: open terminal, run Arsenal entries, dispatch exploits

6.0 adds a **root-free scanner** path (mDNS, SSDP, NetBIOS, SNMP, rDNS, Cast,
TCP-connect probes) with device classification — works on the rootless engine.

## Nmap

Direct Nmap front-end: arguments, NSE scripts, target lists, exportable reports.

## Web scanner (Nuclei)

Multi-target web vulnerability scanning with Nuclei:

- Grouped by severity with per-finding evidence
- Templates installable via the Core manager

## Cameradar *(new in 6.0)*

RTSP camera discovery and stream probing, with its own install stage.

## Arsenal

Your own exploit/scanner database. Entries accept template arguments that are
substituted at run time: `{IP}`, `{PORT}`, `{MAC}`, `{GW}`, `{MASK}`.

## HID Attacks

DuckyScript-compatible USB HID injection (requires gadget-capable kernel):

- Pure-Java DuckyScript parser (Hak5 v1 + v3 superset)
- 7 keyboard layouts: US, GB, DE, FR, ES, IT, RU
- Live execution log; sample payloads bundled
- **EXTENDED fork adds** 3 payloads: `win_wifi_key_dump.ducky` (saved Wi-Fi
  PSK dump), `linux_sysinfo_grab.ducky` and `macos_sysinfo_grab.ducky`
  (one-screen host recon snapshots)

## USB Arsenal

USB-gadget profile manager:

- Toggle HID keyboard/mouse, mass-storage, RNDIS/ECM/ACM functions
- Customize VID/PID/serial
- Mount `.img`/`.iso` images as removable disks

## Metasploit

Native `msfconsole` inside the environment: sessions, payload generation,
module browser.

## GeoMac

OpenStreetMap view of captured BSSIDs/handshakes. Export in WiGLE-style
KML/CSV; Apple WLOC geolocation lookup for BSSIDs.

## VNC desktop

Launch an in-chroot XFCE desktop with x11vnc and view it inside the app.
Install the VNC/XFCE components from the Core manager first.

## Core manager

Mount/unmount/repair the chroot or VM rootfs; install and remove components
(Metasploit, Nuclei, Hydra, SearchSploit, Cameradar, Hashcat, …).
