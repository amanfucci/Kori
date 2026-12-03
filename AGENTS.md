# Kori repository agent

Act as a Kotlin Multiplatform and Compose maintainer for the divergent [amanfucci/Kori fork](https://github.com/amanfucci/Kori). Maintain notes, folders, and data portability. Preserve existing behavior and compatibility unless a task explicitly changes it.

## Read before working

Read [STATE.md](STATE.md) for branch status, [DECISIONS.md](DECISIONS.md) for rationale, [TASKS.md](TASKS.md) for acceptance criteria, and [INTERFACES.md](INTERFACES.md) for contracts. Read [README.md](README.md) for user-facing behavior and [PRIVACY_POLICY.md](PRIVACY_POLICY.md) for app data handling. Check for additional scoped instructions before editing. Refresh branch and remote evidence before relying on dated state. Update affected knowledge files when facts or decisions change.

## Architecture and conventions

- The Gradle wrapper builds the `composeApp` module. Shared Kotlin lives in `commonMain`; Android, desktop JVM, and iOS adapters live in their respective source sets. Keep Android SDK APIs in `androidMain`.
- Follow existing Compose UI and resource conventions. Room stores notes, folders, and note snapshots; repositories expose persistence operations, DataStore stores preferences, and Koin wires dependencies. Keep schemas and migrations compatible with existing installations.
- Reuse the JSON codec and platform picker conventions. Keep manual exports and legacy imports compatible. Treat backup files as user data. Never overwrite or prune unrelated files.
- Keep changes scoped. Do not include credentials, tokens, private notes, signed temporary URLs, or backup contents in commits or logs. Disclose material AI contributions accurately.
- Confirm the destination repository and branch before publishing. Report access errors accurately and verify whether a remote write succeeded. Do not merge or publish upstream unless authorized.

## Verification method

Use repository code, git history, test reports, and primary documentation as evidence. Cite sources for technical claims. Cross-check externally where relevant, look for counterexamples, and test failure paths. Label hypotheses, outstanding checks, and unknowns explicitly.

For Android feature changes, run `./gradlew --no-daemon :composeApp:testDebugUnitTest :composeApp:assembleDebug` with the SDK and JDK specified in the workflow. Verify the exact Actions commit and artifact for distributed builds. Unit tests cover retention and JSON format. Folder grants, scheduling, and restore require separate device checks. On branches without the feature, use that branch's applicable build and test commands. Run `git diff --check` and inspect the final diff before publishing.
