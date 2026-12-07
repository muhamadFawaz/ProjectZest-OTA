#ProjectZest-OTA

ProjectZest Android OTA Updater

An independent Android OTA updater application for the ProjectZest custom ROM.

#Project Objective

Create a standalone Android APK based on the original UN1CA OTA updater implementation.

The application should be adapted for ProjectZest while preserving the original updater functionality wherever possible.

#Main Goals
Reuse the original UN1CA OTA updater source code.
Build the updater APK independently without building the entire ROM.
Replace UN1CA branding with ProjectZest branding.
Configure ProjectZest update metadata and download sources.
Display available ROM versions and changelogs.
Download OTA packages.
Verify downloaded packages using SHA-256.
Support installation using a method compatible with ProjectZest and the target device.
Automate APK compilation using GitHub Actions.
Device Information

The target device is Samsung Galaxy A23 SM-A235F, running ProjectZest based on Android 17, with UN1CA structure.

Device properties and system information are stored in device_info/.

#Update Hosting

ProjectZest ROM packages are currently distributed through PixelDrain.

The updater application and update metadata will be developed separately from ROM package hosting.

#Development Strategy
Inspect the original UN1CA OTA updater source.
Identify the minimum files and dependencies needed.
Create an independent Android application project.
Adapt the application for ProjectZest.
Configure GitHub Actions to build the APK.
Test update detection, downloads and installation compatibility.
Important Restrictions
Do not build the entire Android ROM.
Do not include ROM ZIP files in this repository.
Do not assume A/B update support.
Do not assume recovery installation support.
Do not remove original license notices.
Verify all dependencies before modifying the application.
Current Status

Research and device information collection completed.

Standalone application extraction and adaptation pending.
