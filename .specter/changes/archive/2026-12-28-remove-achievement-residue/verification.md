# Verification: remove-achievement-residue

## Verdict
PASS

`spotlessCheck`, `:app:assembleDebug` and the `data` and `domain` unit tests pass. The i18n tests pass, including pt-BR coverage and repeated keys. A fresh grep finds no unused `achievement_*` key and no missing one. Not checked on a device: the change removes only unreferenced code and strings.

## CRITICAL
None.

## WARNING
- [correctness] The full `app` unit suite did not get one fully green run. With the default heap it ran out of memory. With four JVMs and 2 GB each, all 5845 tests ran and 3 failed with `UncaughtExceptionsBeforeTest` (`AnimeScreenModelTest`, `DiscoveryHideUndoQueueTest`, `LibraryFlowDebounceTest`). Those classes, and the two that failed in the first run (`NovelReaderStatusBarExitRegressionTest`, `NovelJsSourceTest`), pass when each runs in its own JVM. This points to exceptions leaking between tests, not to this change; `develop` was not run for comparison.

## SUGGESTION
- [completeness] `ActivityDataRepository.decrementAchievementUnlock()` and its `decrementAchievements` query also have no callers. They were left because the proposal limits the repository to one method.
