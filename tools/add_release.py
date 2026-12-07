#!/usr/bin/env python3
# Copyright (C) 2026 ProjectZest
# SPDX-License-Identifier: Apache-2.0
"""Append a release entry to updates/a23.json from a ROM ZIP.

Reads build_info.txt from inside the ZIP (device, version, timestamp, security_patch_version,
incremental) exactly like UN1CA's scripts/generate_ota_manifest.sh, computes size and SHA-256,
and writes the entry. Nothing is invented: if build_info.txt lacks a field, pass it as a flag.

Example:
  python3 tools/add_release.py --zip ProjectZest-7.2.0-a23.zip \
      --url https://pixeldrain.com/api/file/XXXXXXXX --changelog-file CHANGELOG.txt
"""
import argparse, hashlib, json, os, sys, time, zipfile


def sha256_file(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def read_build_info(path):
    info = {}
    with zipfile.ZipFile(path) as z:
        if "build_info.txt" not in z.namelist():
            return info
        for line in z.read("build_info.txt").decode().splitlines():
            if "=" in line:
                k, v = line.split("=", 1)
                info[k.strip()] = v.strip()
    return info


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--zip", required=True)
    ap.add_argument("--url", action="append", required=True, help="https URL (repeat for mirrors)")
    ap.add_argument("--manifest", default="updates/a23.json")
    ap.add_argument("--changelog", default="")
    ap.add_argument("--changelog-file")
    ap.add_argument("--device"); ap.add_argument("--version")
    ap.add_argument("--datetime", type=int); ap.add_argument("--patch")
    ap.add_argument("--incremental")
    a = ap.parse_args()

    info = read_build_info(a.zip)
    def pick(flag, key):
        v = flag if flag not in (None, "") else info.get(key)
        if v in (None, ""):
            sys.exit(f"Missing '{key}': not in build_info.txt, pass it as a flag")
        return v

    file_hash = sha256_file(a.zip)
    now = str(int(time.time()))
    # Same recipe as UN1CA: sha256("<filehash> <date>\n")
    entry_id = hashlib.sha256(f"{file_hash} {now}\n".encode()).hexdigest()
    changelog = open(a.changelog_file).read().strip() if a.changelog_file else a.changelog

    inc = a.incremental if a.incremental is not None else info.get("incremental", "0")
    entry = {
        "datetime": int(pick(a.datetime, "timestamp")),
        "device": pick(a.device, "device"),
        "filename": os.path.basename(a.zip),
        "id": entry_id,
        "patch": pick(a.patch, "security_patch_version"),
        "size": os.path.getsize(a.zip),
        "urls": a.url,
        "version": pick(a.version, "version"),
        "incremental": int(inc) if str(inc).isdigit() else inc,
        "sha256": file_hash,
        "changelog": changelog,
    }
    for u in entry["urls"]:
        if not u.startswith("https://"):
            sys.exit(f"URL must be https: {u}")

    data = {"response": []}
    if os.path.exists(a.manifest):
        data = json.load(open(a.manifest))
    data["response"] = [e for e in data["response"] if e.get("filename") != entry["filename"]]
    data["response"].append(entry)
    with open(a.manifest, "w") as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write("\n")
    print(f"Added {entry['filename']} ({entry['size']} bytes, sha256 {file_hash}) to {a.manifest}")


if __name__ == "__main__":
    main()
