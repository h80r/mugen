# Verification: remove-tadami-residue

## Verdict
PASS

## CRITICAL
None.

## WARNING
- [correctness] The full unit suite is not green, on this branch or on `develop`. With the same setup (6 processes, 2 GB heap), this branch fails 6 of 5,841 tests and untouched `develop` fails 8 of 5,838. Five failures are common to both (`AnimeScreenModelTest`, `HomeGreetingSessionTest`, `NovelProgressPersistenceControllerTest`, `NovelReaderStatusBarExitRegressionTest` x2). The sixth, `ChapterCacheTest`, failed only here. All six pass when their classes run alone, and this change does not touch their code. `spotlessCheck` and `assembleDebug` pass.
- [correctness] GitHub Issues are disabled on `h80r/mugen`, but the About screen's issues entry links there, and the terms and privacy texts name the issues page as the contact.
- [correctness] The `TADAMI_SISTER` restore was checked on a phone with a generated one-manga, one-novel, one-anime file in a separate install; each entry landed in its own library. No backup made by the real Tadami app was available.

## SUGGESTION
- [correctness] Tracker logins were not exercised; their client IDs, redirect URIs and intent filter are unchanged.
- [coherence] The main spec lists the mugen section before the Tadami credit on the About screen, but the code shows Tadami first. This predates the change.
- [correctness] Gradle's default 512 MB test heap looks too small for the app suite: in the 512 MB runs, trivial classes took over 300 s.
