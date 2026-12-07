# Building the APK (GitHub Actions only)

No Android Studio and no ROM build are needed.

## Upload the project
1. Extract the ZIP into the root of your local clone of `ProjectZest-OTA` (it does not touch
   `README.md` or `device_info/`), or upload the extracted files with GitHub's "Add file -> Upload files".
2. Commit to the `main` branch. Make sure `.github/workflows/build-apk.yml` was uploaded
   (GitHub's web uploader accepts dot-folders when you drag the folder in).

## Trigger a build
* Automatic: any push to `main` that changes `app/`, the Gradle files or the workflow.
* Manual: GitHub -> **Actions** tab -> **Build APK** -> **Run workflow** -> branch `main` -> **Run workflow**.

## Download the APK
1. Actions tab -> click the finished run (green check).
2. Scroll to **Artifacts** at the bottom of the run page.
3. Download **ProjectZest-OTA-debug-apk** (a ZIP containing `app-debug.apk`), extract, install.
   Artifacts are kept for GitHub's default retention period (90 days).

## Notes
* The CI build is a **debug** APK signed with an auto-generated debug key. The key differs on every CI
  run, so installing a newer CI build over an older one fails with a signature conflict:
  uninstall the old app first. No keys or secrets are stored in the repo.
* Manifest URL default: `https://raw.githubusercontent.com/muhamadFawaz/ProjectZest-OTA/main/updates/a23.json`.
  To change it, edit `app/build.gradle` (`manifestUrl`) or pass `-PmanifestUrl=...` to Gradle.
* Toolchain: Gradle 8.9, Android Gradle Plugin 8.7.3, compileSdk/targetSdk 35, minSdk 29, Java 17, no third-party libraries.
* If a build fails, open the failed run, copy the red error lines from the "Assemble debug APK" step and send them back.
