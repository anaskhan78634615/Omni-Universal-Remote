# GitHub Actions APK build

1. Extract this ZIP. Upload the contents (including hidden `.github` directory) to your GitHub repository root.
2. Push to main or master, or open Actions > Build Android APK > Run workflow.
3. Open the completed run and download Omni-Universal-Remote-APK under Artifacts. Extract the downloaded ZIP to get app-debug.apk.
4. Install on an Android device with an IR blaster.

Build uses Java 17, Android SDK 35 and Gradle 8.9 with Android Gradle Plugin 8.7.3. No signing secrets are required for a debug build. GitHub-hosted runners may generate different debug signing keys on separate runs; upgrading an installed APK requires matching signing keys. Uninstalling an existing app may erase saved TVs. This workflow has not been run here.
