# Repository interfaces

## Repositories and build

- [amanfucci/Kori](https://github.com/amanfucci/Kori) is the fork. [YangDai2003/Kori](https://github.com/YangDai2003/Kori) is upstream. [Open Note](https://github.com/YangDai2003/OpenNote-Compose) is the legacy import source. These are provenance and compatibility relationships. Gradle dependencies are declared in `settings.gradle.kts`, `composeApp/build.gradle.kts`, and `gradle/libs.versions.toml`.
- On the feature branch, `.github/workflows/android-debug.yml` uses JDK 21, the Android 36 extension 19 platform, and build-tools 35.0.0. Input is a pushed ref or a supported manual Actions dispatch. Output is `kori-universal-debug`, containing `composeApp/build/outputs/apk/debug/Kori-android-universal-*-debug.apk`.

## Backup configuration and storage

- Android UI entry point is **Settings → Data → Automatic daily backups**. The system document-tree picker supplies a content URI. Kori persists its read/write grant and stores the destination in DataStore. The worker uses one unique periodic WorkManager job. The existing **Restore** picker accepts JSON.
- Implementation is under `composeApp/src/androidMain/kotlin/org/yangdai/kori/data/backup/`. The folder provider must support listing children, creating and writing a document, renaming it, and deleting expired documents. The chooser and SAF grant are Android specific.
- Completed documents are `kori_daily_backup_YYYY-MM-DD.json`, with the Android device's local date. The staging document is `kori_daily_backup_pending.json`. These names are reserved in the selected folder. Manual Android exports use a distinct `kori_backup_<epoch milliseconds>.json` pattern.

## JSON contract

- `BackupData.kt` in shared `presentation/screen/settings` defines the `notes` and `folders` arrays. Elements serialize the Room note and folder entities. The encoder stores note title/content and folder name as Base64 of UTF-8 bytes. Base64 provides no encryption.
- Automatic backups preserve the existing Kori Restore format. Keep the existing manual export and Open Note migration paths compatible. The legacy Open Note reader handles plaintext JSON and the historical `ENC:` XOR-obfuscated form through the separate migration entry point.
- Daily retention and codec tests live in `composeApp/src/androidUnitTest` on the feature branch. No shared cross-device backup protocol or external AI API is required by the worker.
