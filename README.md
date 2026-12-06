# Bucket Launcher

**Bucket Launcher** is an Android launcher for Minecraft: Java Edition.

This project is a branded fork of [MojoLauncher](https://github.com/MojoLauncher/MojoLauncher), which is itself based on [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher). It aims to provide a distinct Bucket Launcher interface while retaining the runtime and compatibility work required to run Minecraft Java Edition on Android.

## Project status

- Android application; it does not produce a Windows EXE.
- Minimum supported Android version: Android 7.0 (API 24).
- AdMob banner integration uses Google's UMP consent flow. The repository defaults to Google's official test app/ad IDs; no production ads are served until the publisher supplies their own IDs.
- The Android CI workflow builds a full APK (with bundled Java runtime) and a no-runtime APK.
- The APKs produced by GitHub Actions are debug builds intended for testing, not Play Store releases.
- Minecraft game files are not bundled. Users must sign in with an eligible Microsoft account and obtain Minecraft through legitimate channels.

## Download

Download the latest Android APK from the [GitHub Releases page](https://github.com/bucketstarrrYT/BucketLauncher/releases). Choose **Bucket-Launcher-Android.apk** for the full build with the Java runtime bundled.

Each successful push to the `v3_openjdk` branch automatically creates a prerelease containing the full-runtime APK. These are debug/testing builds, not Play Store releases.

## AdMob configuration

For local/release builds, supply the publisher's AdMob IDs as Gradle project properties (never put private account credentials in source control):

```properties
ADMOB_APP_ID=ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY
ADMOB_BANNER_AD_UNIT_ID=ca-app-pub-XXXXXXXXXXXXXXXX/ZZZZZZZZZZ
```

The default IDs are Google's official test IDs. Keep test IDs during development and replace them only after the app is registered in AdMob and the publisher has configured privacy messages in the AdMob console. The app requests ads only when the UMP consent SDK reports that ad requests are permitted.

## Building

```bash
./gradlew :app_mojo:assembleFullDebug
./gradlew :app_mojo:assembleNoruntimeDebug
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

## Security and privacy

- The app does not need Android's automatic cloud backup for launcher data; Android backup is disabled to reduce the chance of account/session data being copied into device backup.
- The network security configuration retains a narrowly scoped cleartext exception for `ely.by` for the optional Ely.by authentication flow. Other traffic should use HTTPS.
- Runtime, rendering, JNI, download, and foreground-service components are part of the Minecraft execution pipeline. Do not remove them solely because they run in another process or use background threads.
- Third-party libraries and native binaries must be checked against their upstream source and license before being removed or replaced.
- Never commit signing keys, passwords, OAuth secrets, or personal AdMob credentials. Supply release credentials through protected GitHub Actions secrets.

A source review cannot prove that every third-party binary or downloaded runtime is malware-free. Review dependency provenance, verify downloaded files, and test release APKs before distributing them.

## Licensing and attribution

Bucket Launcher contains and modifies code from MojoLauncher and PojavLauncher and must continue to comply with their applicable licenses, including GNU LGPLv3 where applicable. Third-party libraries and native components retain their own licenses. See the upstream [MojoLauncher license and notices](https://github.com/MojoLauncher/MojoLauncher) and the license files in this repository.

This project is not an official Mojang or Microsoft product and is not endorsed by either company.
