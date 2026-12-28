# Proposal: Finish the Mais and Settings Checks

## Intent
`reorganize-more-and-settings` shipped in v0.80.9 with device checks left undone and small defects written down but not fixed. This change does the checks that need no external account, and fixes what they and the previous ones found.

## Scope
- Device checks: incognito in the player without a tracker (whole episode, and turned on midway), Downloads access with an empty library, paused queue, notification taps, the tracking shortcut, and the Anixart import screen.
- Fixes: "null" under novel chapters, titles and bar labels cut short, two narrow settings panes on a phone with the tablet interface forced.
- Found by these checks and fixed too: the update error notification opened a log file in another app, its screen could open on an empty tab, and the search in Mais could freeze the app.
- Texts approved by the user on 2026-12-28: incognito, seeking and tracker names, and the episode-aware wording of options shared by manga and video.
- Repeated string keys show the intended text, and a test keeps them from drifting apart again.
- Strings left unused by the reorganization are removed.
- The unit tests that also fail on `develop`.
- CI retries dependency downloads (already on this branch).
- Out of scope, at the user's request: everything that needs a linked tracker, including the signed-in AniList and Shikimori imports. Also out: updating from v0.77.38 and restoring an old backup (waived before), and a real tablet (none available).
- Out of scope: the repeated `achievement_*` keys, which belong to `remove-achievement-residue`.

## Approach
Fix each cause where it is shared (title bar, string modules) rather than per screen, then run the checks on the phone with one debug build, restoring everything the checks change.
