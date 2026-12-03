# Pending work

## P1 · Verify the Android feature on-device

Use a feature-branch build and disposable test notes and folders. A debug APK can require a clean test installation because Android enforces signing identity for updates.

- [ ] Select a local writable folder. Observe a dated JSON file and a subsequent background run after app exit or reboot. Check that the selected folder persists and report any scheduling delay.
- [ ] Seed more than seven dated backups with fixture data and include unrelated and manual backup files. Verify the retained set contains the newest six prior dates plus today's file and that manual and unrelated files survive. Retry the same date and verify a single daily file remains.
- [ ] Restore a new daily JSON and a pre-feature manual JSON through Settings → Data → Restore. Compare folders, Unicode titles and content, and applicable template/trash flags. Check Open Note import separately with a fixture.
- [ ] Change or revoke folder access, test a provider failure, and turn backups off. Verify errors are surfaced, the feature can recover after selecting a usable folder, and disabling leaves completed files in place. Tested provider behavior is currently unknown.

## P1 · Complete upstream documentation and submission

- [ ] With an authorized identity that can write upstream, document the implementation on [#85](https://github.com/YangDai2003/Kori/issues/85), open a PR against upstream `master`, and cross-link the issue, build, and verified test results. Confirm both remote URLs. The prior integration lacked upstream write access. [Branch comparison](https://github.com/YangDai2003/Kori/compare/master...amanfucci:feature/daily-android-backups)

## P2 · Resolve scope questions before expanding

- Which Android document providers should be supported beyond a local folder? Define the matrix from actual user needs and record observed results.
- Is desktop or iOS scheduling desired? Treat platform timing and permission behavior as open questions.
- When should the feature be integrated into fork `master`? Record the maintainer's decision and adjust README and state when it happens.
