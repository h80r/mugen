# Verification: reorganize-more-and-settings

## Verdict
PASS, with checks left for later at the user's request (task 9.6 is unchecked).

Checked on a Samsung S24 Ultra with builds 0.80.8 to 0.80.9:

- Every settings screen and tab was opened from its card and scrolled to the end: no crash, no preference changed, and `SettingsInventoryTest` finds every option once.
- Mais with the default bar, with all tabs on and with the optional ones off. The six shortcuts open and going back returns to Mais.
- Search from Mais and from Configurações, for options of the cards and for screens outside Settings.
- Light, dark, pure black and E-Ink themes, font scale 1.6, landscape, and the tablet interface in both orientations.
- Downloads icon with real manga and novel downloads: it appears with the count, opens the tab that has items and goes away at the end. The error icon was checked with real update errors.

The checks led to five fixes: three approved texts that never reached the screen, search titles cut short, the header under the camera cutout in landscape, two panes making room for the same camera, and the queue opening on an empty tab.

## WARNING
- [correctness] The player in incognito with a linked tracker was not watched on a device (task 9.6). `PlayerIncognitoTest` covers it: 4 of its 7 cases failed on the old code and all pass now.
- [completeness] Updating from the published version with customized values and restoring an old backup were not run (task 9.3, waived by the user). The preference keys were compared with `develop` and only the approved removal differs.
- [correctness] Not seen on a device: empty library, paused queue, notification taps, the tracking shortcut, the Anixart import and the signed-in AniList and Shikimori imports, and a real tablet.

## SUGGESTION
- [completeness] The remaining checks and the defects found but not fixed are in `.specter/backlog/finish-more-and-settings-checks.md`.
