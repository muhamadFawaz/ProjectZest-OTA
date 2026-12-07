# Device notes and items needing your confirmation

## Identification discrepancy (please confirm)
| Source | Value |
|---|---|
| `ro.unica.device` | `a23` |
| `ro.unica.version` | `7.2.0` |
| `ro.unica.timestamp` | `1796248641` |
| `ro.product.device` / `ro.product.model` | `a36xq` / `SM-A366B` (firmware base) |
| README.md | Galaxy A23 `SM-A235F` |

The app never hard-codes a model. It reads `ro.unica.version`, `ro.unica.timestamp` and `ro.unica.device`
to decide what is newer, and shows (does not enforce) a warning when a manifest entry's `device` differs
from `ro.unica.device`. `ro.product.*` is displayed for information only.
Please confirm which device identity the ROM should officially declare (and that README.md is correct).

## Installation (not implemented)
Evidence in `device_info/`: a `recovery` partition and `super` (dynamic partitions) exist; no `_a`/`_b` slots and no
A/B properties were found. UN1CA builds recovery-flashable ZIPs. Nothing here proves which recovery works or how
the ZIP must be flashed on this device, so v1 does **not** flash. It downloads, verifies and copies the ZIP to
`Download/ProjectZest/` and shows manual instructions. Needed before any automation: which recovery you use,
how you flash ZIPs today, and a log of a successful manual flash.

## Not verified on a device
* That an unprivileged app can read `ro.unica.*` with `getprop` (SELinux). If not, the app shows a warning and still lists releases.
* PixelDrain direct downloads of multi-GB files through Android's DownloadManager.
* The APK has not been run on a device or compiled by me (see BUILD.md); it was only type-checked against API stubs.
