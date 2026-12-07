# Manifest format

Location (configured in the app): `updates/a23.json` in this repository, served from
`https://raw.githubusercontent.com/muhamadFawaz/ProjectZest-OTA/main/updates/a23.json`
(GitHub may cache raw files for a few minutes after a commit).

## Schema
Taken from UN1CA's `scripts/generate_ota_manifest.sh`:

```
{ "response": [ { datetime, device, filename, id, patch, size, urls, version, incremental } ] }
```

| Field | Type | Source in UN1CA's script | Used by this app |
|---|---|---|---|
| datetime | number | `timestamp` in the ZIP's `build_info.txt` | build date; same-version "newer" check |
| device | string | `device` in build_info.txt | warning if it differs from `ro.unica.device` |
| filename | string | ZIP file name | required; must end in `.zip`, no path separators |
| id | string | sha256 of "(file sha256) (unix date)" | stored only |
| patch | string | `security_patch_version` | shown |
| size | number | bytes | free-space check and size verification |
| urls | string[] | script writes the placeholder `INSERTURLHERE` | required; https only; tried in order |
| version | string | `version` in build_info.txt | compared with `ro.unica.version` (dotted numbers) |
| incremental | number | `incremental` in build_info.txt | see below |

**ProjectZest extensions** (UN1CA's script does not emit them; extra fields are harmless):

| Field | Type | Purpose |
|---|---|---|
| sha256 | 64 lowercase hex | download verification. If absent the app warns the file is UNVERIFIED |
| changelog | string | plain text shown in the app |

`incremental`: from `PRINT_BUILD_INFO` in `scripts/utils/install_utils.sh`, it is the timestamp of the
source build for an incremental package and `0` for a full package (inferred from the script, not tested).
The app only enables download of an incremental entry when it equals `ro.unica.timestamp`.

Entries with no usable https URL (including the `INSERTURLHERE` placeholder) or with a malformed
`sha256` are skipped and the app tells you how many were skipped.

## Adding a release
1. Build the ROM ZIP elsewhere and upload it to PixelDrain. Use the direct file URL form
   `https://pixeldrain.com/api/file/<FILE_ID>` (not the `/u/<ID>` page URL). Whether PixelDrain
   serves large files to DownloadManager without limits or captchas is **not verified**.
2. Run: `python3 tools/add_release.py --zip <rom>.zip --url https://pixeldrain.com/api/file/<FILE_ID> --changelog-file CHANGELOG.txt`
   This reads `build_info.txt` inside the ZIP, computes size and SHA-256, and updates `updates/a23.json`.
3. Commit and push. `updates/a23.example.json` is a placeholder template and is never read by the app.

## Known quirk to verify
`generate_ota_manifest.sh` prints `incremental` as a raw value; if a ZIP's `build_info.txt` lacks it, the
script's output would be invalid JSON. `add_release.py` always writes a valid value.
