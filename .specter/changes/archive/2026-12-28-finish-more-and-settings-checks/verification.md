# Verification: finish-more-and-settings-checks

## Verdict
PASS

Checked on a Samsung S24 Ultra with builds 0.81.5 (427 to 432). The app's data and the phone's settings were restored afterwards and compared with the backup.

- Incognito: an episode watched to the end recorded nothing, and one with incognito turned on midway kept the earlier position, unseen, with the history unchanged. The same steps with incognito off recorded everything.
- Downloads stays in the menu of Títulos with an empty library, and the icon keeps its count with a paused queue.
- The download notification opens the queue on the right tab. The update error notification opens the errors screen, after the fix below.
- The tracking button opens Rastreadores from a novel, a manga and an anime. The Anixart screen opens with a test file; nothing was imported.
- On the screen: whole title in Erros de atualização da biblioteca, six tabs with "Atualizações" in full, one pane with the tablet interface forced in portrait, and novel chapters without "null".

The checks led to three more fixes: the error notification opened a log file in another app, the errors screen could open on an empty tab, and the search in Mais could freeze the app. The freeze was reproduced (33 s of blocked main thread) and three runs of the same steps on the fixed code had none (about 1.1 s).

Lint, the debug build and the tests of `:data` and `:core:subscaleview` pass.

## WARNING
- [correctness] In the complete `:app` run, with four parallel processes, 5 of about 6,200 tests still fail and pass when run alone: `AnimeLibraryScreenModelIndexGuardTest`, `AnimeLibraryScreenModelSeriesTest` and `DiscoveryHideUndoQueueTest` receive exceptions left by background work of other tests; the cause of the two in `NovelReaderStatusBarExitRegressionTest` was not found. Which ones fail varies between runs.

## SUGGESTION
- [completeness] Left out at the user's request: tracker checks, signed-in AniList and Shikimori imports, updating from v0.77.38, restoring an old backup, and a real tablet.
