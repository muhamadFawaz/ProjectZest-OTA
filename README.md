<div align="center">

# ProjectZest-OTA

**ProjectZest Android OTA Updater**

An independent Android OTA updater application for the ProjectZest custom ROM.

![Platform](https://img.shields.io/badge/Platform-Android_17-3DDC84?style=flat-square&logo=android&logoColor=white)
![Device](https://img.shields.io/badge/Device-Galaxy_A23_(SM--A235F)-1428A0?style=flat-square&logo=samsung&logoColor=white)
![Base](https://img.shields.io/badge/Base-UN1CA-orange?style=flat-square)
![Build](https://img.shields.io/badge/CI-GitHub_Actions-2088FF?style=flat-square&logo=github-actions&logoColor=white)

</div>

---

## 🎯 Project Objective

Create a standalone Android APK based on the original **UN1CA** OTA updater implementation. The application should be adapted for **ProjectZest** while preserving the original updater functionality wherever possible.

### Main Goals
- [x] Reuse the original UN1CA OTA updater source code.
- [ ] Build the updater APK independently without building the entire ROM.
- [ ] Replace UN1CA branding with ProjectZest branding.
- [ ] Configure ProjectZest update metadata and download sources.
- [ ] Display available ROM versions and changelogs.
- [ ] Download OTA packages.
- [ ] Verify downloaded packages using SHA-256.
- [ ] Support installation using a method compatible with ProjectZest and the target device.
- [ ] Automate APK compilation using GitHub Actions.

---

## 📱 Device & Hosting Details

| Component | Details |
| :--- | :--- |
| **Target Device** | Samsung Galaxy A23 (`SM-A235F`) |
| **OS / Base** | ProjectZest (Android 17) with UN1CA structure |
| **System Properties** | Stored in [`device_info/`](./device_info/) |
| **ROM Distribution** | Hosted via **PixelDrain** *(decoupled from updater & metadata)* |

---

## 🛠️ Development Strategy

1. **Inspect** the original UN1CA OTA updater source.
2. **Identify** the minimum files and dependencies needed.
3. **Create** an independent Android application project.
4. **Adapt** the application for ProjectZest.
5. **Configure** GitHub Actions to build the APK.
6. **Test** update detection, downloads, and installation compatibility.

---

> [!IMPORTANT]
> **Project Restrictions & Guidelines**
> * **Do not** build the entire Android ROM.
> * **Do not** include ROM ZIP files in this repository.
> * **Do not** assume A/B update support.
> * **Do not** assume recovery installation support.
> * **Do not** remove original license notices.
> * **Verify** all dependencies before modifying the application.

---

## 📌 Current Status

* ✅ **Completed:** Research and device information collection.
* ⏳ **Pending:** Standalone application extraction and adaptation.
