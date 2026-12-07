ProjectZest-OTA

<p align="center">
<strong>ProjectZest Android OTA Updater</strong>
<br>
An independent Over-The-Air update application for ProjectZest ROM.
</p>

<p align="center">
<img src="https://img.shields.io/badge/ROM-ProjectZest-7C4DFF?style=for-the-badge" alt="ProjectZest">
<img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android">
<img src="https://img.shields.io/badge/Build-GitHub%20Actions-2088FF?style=for-the-badge&logo=githubactions&logoColor=white" alt="GitHub Actions">
<img src="https://img.shields.io/badge/Status-In%20Development-orange?style=for-the-badge" alt="In Development">
</p>

Overview

ProjectZest-OTA is an independent Android OTA (Over-The-Air) updater application developed specifically for ProjectZest, a custom Android ROM.

The project aims to extract, adapt, and independently build the original UN1CA OTA Updater implementation, replacing its original branding and update configuration with ProjectZest-specific functionality.

The goal is to provide ProjectZest users with a convenient way to:

Check for available ROM updates.
View release information and changelogs.
Download OTA packages directly from the application.
Verify downloaded packages using SHA-256 checksums.
Install updates through a method compatible with the target device and ROM.

The updater will be maintained as a standalone Android application, completely separate from the ROM build process.

Project Objectives

The primary objective is to create a standalone APK without requiring a complete Android ROM build environment.

Main Goals
Reuse the original UN1CA OTA Updater source code.
Extract the minimum required source files and dependencies.
Create an independent Android application project.
Replace UN1CA branding with ProjectZest branding.
Configure ProjectZest update metadata and download sources.
Display available ROM versions and changelogs.
Implement OTA package downloads.
Verify downloaded packages using SHA-256.
Implement a compatible update installation mechanism.
Automate APK compilation using GitHub Actions.
Test update detection, download integrity, and installation compatibility.
Target Device

Initial development and testing are focused on the following device:

Property	Value
Manufacturer	Samsung
Device	Galaxy A23
Model	SM-A235F
ROM	ProjectZest
ROM Base	Android 16 / A36
Updater Architecture	UN1CA-based
Update Hosting	PixelDrain
Note: Device-specific properties, build information, and system configuration are documented in the device-info/ directory.
Architecture & Update Workflow

The intended update workflow is:

text
          ProjectZest OTA App
                  |
                  v
          Fetch Update Metadata
                  |
                  v
          Check Available Version
                  |
                  v
          Display Changelog
                  |
                  v
          Download OTA Package
                  |
                  v
          Verify SHA-256 Checksum
                  |
                  v
          Validate Installation
                  |
                  v
          Install Update


The exact installation implementation will depend on the capabilities of ProjectZest, the target device, and the available recovery or system update mechanisms.

No installation method will be assumed until compatibility has been verified.

Update Hosting

ProjectZest ROM packages are currently distributed through PixelDrain.

The updater application and its update metadata will be developed and maintained independently from ROM package hosting.

Hosting Responsibilities
Component	Responsibility
ProjectZest OTA APK	Update detection and user interface
Update Metadata	Version information and changelogs
PixelDrain	ROM package distribution
SHA-256	Download integrity verification
GitHub Actions	Automated APK compilation

ROM ZIP files will not be stored in this repository.

Development Strategy

Development will follow a gradual extraction and adaptation process.

Phase 1 — Source Code Analysis
Inspect the original UN1CA OTA Updater repository.
Identify the main application components.
Review Gradle configuration and build dependencies.
Identify Android framework and ROM-specific dependencies.
Determine which components can operate independently.
Preserve all original license notices.
Phase 2 — Standalone Application Extraction
Extract the minimum required source code.
Create an independent Android project.
Configure Gradle and required dependencies.
Remove unnecessary ROM build-system dependencies.
Verify that the application builds independently.
Phase 3 — ProjectZest Adaptation
Replace UN1CA branding and application identity.
Configure ProjectZest update metadata.
Configure PixelDrain download sources.
Implement version detection.
Display release changelogs.
Implement OTA package downloads.
Implement SHA-256 verification.
Phase 4 — Installation Compatibility
Inspect the existing UN1CA installation implementation.
Analyze the target device's update environment.
Identify supported installation mechanisms.
Verify recovery and system compatibility.
Implement the appropriate installation method.
Test installation and error handling.
Phase 5 — Build Automation
Configure GitHub Actions.
Automate Gradle APK compilation.
Generate APK artifacts.
Verify successful builds.
Document the build process.
Phase 6 — Testing
Test application startup.
Test update detection.
Test version information and changelogs.
Test OTA downloads.
Test SHA-256 verification.
Test installation compatibility.
Validate behavior on Samsung Galaxy A23 (SM-A235F).
Repository Structure

The intended repository structure:

text
ProjectZest-OTA/
│
├── .github/
│   └── workflows/
│       └── build.yml
│
├── app/
│   └── src/
│
├── device-info/
│   └── ...
│
├── gradle/
│
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
│
├── README.md
└── LICENSE

The structure is a proposed layout and may change during source extraction and dependency analysis.
Important Restrictions

The following restrictions must be respected throughout development:

No full ROM builds: The updater must compile independently as an Android APK.
No ROM packages: ROM ZIP files must not be committed to this repository.
No assumed A/B support: A/B update compatibility must be explicitly verified.
No assumed recovery support: Recovery-based installation must be investigated before implementation.
Preserve original licensing: Existing copyright notices and license requirements must remain intact.
Verify dependencies: All dependencies must be inspected and verified before modifying the original implementation.
Device compatibility: Installation behavior must be validated against ProjectZest and the Samsung Galaxy A23 SM-A235F.
Current Development Status

<details>
<summary><strong>Development progress</strong></summary>

Task	Status
Initial research	Completed
Device information collection	Completed
Original updater source analysis	Pending
Dependency identification	Pending
Standalone application extraction	Pending
ProjectZest branding	Pending
Update metadata integration	Pending
OTA download implementation	Pending
SHA-256 verification	Pending
Installation compatibility	Pending
GitHub Actions integration	Pending
Device testing	Pending

</details>

Current milestone: Research and device information collection are complete. The next step is analyzing the original UN1CA OTA Updater implementation and identifying the minimum requirements for an independent build.

Contributing

Development is currently focused on extracting and adapting the original updater implementation.

Contributions, technical suggestions, and compatibility findings are welcome.

Before contributing:

Review the existing source code and licensing requirements.
Avoid introducing unnecessary dependencies.
Keep the application independent from the full ROM build system.
Test changes before submitting them.
Document device-specific compatibility requirements.
License

This project is based on the original UN1CA OTA Updater implementation.

Original copyright notices, license files, and applicable licensing requirements must be preserved.

The final licensing information will be documented after the original source and its dependencies have been reviewed.

<p align="center">
<strong>ProjectZest-OTA</strong>
<br>
Bringing convenient OTA updates to ProjectZest.
<br><br>
<sub>Independent development · Standalone Android application · ProjectZest</sub>
</p>
