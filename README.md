![Android](https://img.shields.io/badge/Android-3DDC84?logo=android&logoColor=white)
![Linux](https://img.shields.io/badge/Linux-FCC624?logo=linux&logoColor=black)
![macOS](https://img.shields.io/badge/macOS-000000?logo=apple&logoColor=F0F0F0)
![iOS](https://img.shields.io/badge/iOS-000000?&logo=apple&logoColor=white)
![Windows](https://custom-icon-badges.demolab.com/badge/Windows-0078D6?logo=windows11&logoColor=white)

![Kotlin](https://img.shields.io/badge/kotlin-%237F52FF.svg?style=for-the-badge&logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/static/v1?style=for-the-badge&message=Jetpack+Compose&color=4285F4&logo=Jetpack+Compose&logoColor=FFFFFF&label=)
![Material](https://custom-icon-badges.demolab.com/badge/material%20you-lightblue?style=for-the-badge&logoColor=333&logo=material-you)
![LaTeX](https://img.shields.io/badge/latex-%23008080.svg?style=for-the-badge&logo=latex&logoColor=white)
![Markdown](https://img.shields.io/badge/markdown-%23000000.svg?style=for-the-badge&logo=markdown&logoColor=white)

# Kori — amanfucci fork

[amanfucci/Kori](https://github.com/amanfucci/Kori) is a divergent fork of
[YangDai2003/Kori](https://github.com/YangDai2003/Kori), which grew out of
[Open Note](https://github.com/YangDai2003/OpenNote-Compose). This fork maintains its own changes
and Android test builds. Upstream store listings and releases distribute upstream Kori.

## Fork status

This branch records the original Android daily backup implementation and its debug build workflow. The feature is integrated into the fork’s [default branch](https://github.com/amanfucci/Kori/tree/master). See [fork releases](https://github.com/amanfucci/Kori/releases) for current builds.
The feature corresponds to [upstream issue #85](https://github.com/YangDai2003/Kori/issues/85).
See the [comparison with upstream](https://github.com/YangDai2003/Kori/compare/master...amanfucci:feature/daily-android-backups)
for the code changes.

## New in this fork

### Automatic daily backups on Android

1. Open **Settings → Data → Automatic daily backups**.
2. Choose a writable folder where Kori can create, rename, and delete files.
3. To recover data, open **Settings → Data → Restore** and select a
   `kori_daily_backup_YYYY-MM-DD.json` file.

Kori schedules daily background work with Android WorkManager. Android can delay runs. Kori keeps
up to seven completed daily backups in the selected folder and removes older daily backups as
needed. Use a dedicated folder per device and reserve the daily backup filenames for Kori.
Turning the feature off leaves existing backups in place.

Daily backups reuse the existing Kori JSON format and include notes, folders, templates, and
trashed notes. Attachment files, note history, and app settings are outside this JSON backup.
Existing manual backup and Open Note import options remain available.

### Android debug builds

The feature branch includes a GitHub Actions workflow that runs Android unit tests for retention
and JSON compatibility, builds the universal debug APK, and uploads it as an artifact.
[Download the debug APK](https://github.com/amanfucci/Kori/actions/runs/47068138571/artifacts/15701666115)
or inspect the [successful build](https://github.com/amanfucci/Kori/actions/runs/47068138571).
Background scheduling and restore through the Android UI still need on-device verification.

## AI use

**Development.** OpenAI Codex assisted with the Android daily backup implementation, its tests,
the debug build workflow, and this README update.

**In the app.** Kori inherits an optional AI co-writer for generation, summarization, and
rewriting. Users can supply their own API keys for supported providers such as Google, OpenAI,
Anthropic, and DeepSeek, or configure a compatible self-hosted endpoint. The AI features can
be disabled in settings. Automatic backups run without an AI provider or API key.
See the [privacy policy](PRIVACY_POLICY.md) for details on app data and provider requests.

## Upstream features

- Notes for drawing, Markdown, plain text, LaTeX, Mermaid, and Todo.txt.
- Note outlines, word counts, find and replace, and templates with date and time formatting.
- In-app previews for local images, audio, and video.
- Shared-text intake, document import, and export to TXT, Markdown, PDF, and HTML.
- Material 3 design, responsive layouts, and mouse and keyboard support.

## 🖼️ Screenshots

### Phone

<!--suppress ALL -->
<p>
  <img src="screenshots/phone_1.png" width="15%" alt=""/>
  <img src="screenshots/phone_2.png" width="15%" alt=""/>
  <img src="screenshots/phone_3.png" width="15%" alt=""/>
  <img src="screenshots/widget_1.png" width="15%" alt=""/>
  <img src="screenshots/widget_2.png" width="15%" alt=""/>
  <img src="screenshots/widget_3.png" width="15%" alt=""/>
</p>

### Tablet

<p>
  <img src="screenshots/tablet_1.png" width="32%" alt=""/>
  <img src="screenshots/tablet_2.png" width="32%" alt=""/>
  <img src="screenshots/tablet_3.png" width="32%" alt=""/>
</p>

### Desktop

<p>
  <img src="screenshots/desktop_1.png" width="32%" alt=""/>
  <img src="screenshots/desktop_2.png" width="32%" alt=""/>
  <img src="screenshots/desktop_3.png" width="32%" alt=""/>
</p>

## 🌎 Translations

Currently supports (Simplified and Traditional) Chinese, English, German, Spanish, French, Japanese, Korean, Portuguese, Turkish, Russian, Hindi, Indonesian, Vietnamese, Bengali, Arabic, Urdu, Persian, Italian, Polish.

## 💡 How to Use Kori with Markdown, LaTeX Math, and Mermaid Diagrams?

You can know more about how to use Kori with Markdown, LaTeX Math, and Mermaid Diagrams in
the [Guide](Guide.md).

## 🔐 Privacy Policy and Required Permissions

You can find the Privacy Policy and Required Permissions in the [Privacy Policy](PRIVACY_POLICY.md).

## Feedback and contributions

For fork-specific changes, see the [fork branches](https://github.com/amanfucci/Kori/branches) and
[open a pull request in the fork](https://github.com/amanfucci/Kori/pulls). For upstream Kori
issues, use the [upstream issue tracker](https://github.com/YangDai2003/Kori/issues).
Kori is distributed under the terms in [LICENSE.txt](LICENSE.txt).
