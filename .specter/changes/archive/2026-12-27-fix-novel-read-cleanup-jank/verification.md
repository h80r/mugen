# Verification: fix-novel-read-cleanup-jank

## Verdict
PASS

Scrolling a read chapter on the S24 Ultra, "After reading automatically delete" on "Second to last", same swipes, two runs each:

| Build | Chapter | Frames drawn | Janky | 90th percentile |
|---|---|---|---|---|
| 400 (before) | 4 | 76 / 72 | 34% / 39% | 250 ms / 250 ms |
| 401 (after) | 5 | 641 / 671 | 5.6% / 3.6% | 13 ms / 11 ms |

With chapters 3 and 4 downloaded, finishing chapter 5 removed only chapter 4, and scrolling afterwards removed nothing else. The three new tests failed on the old code and pass now; `spotlessCheck`, `assembleDebug` and the related reader tests pass.

## WARNING
- [correctness] Not measured on the Z Fold 8, where the problem was found: only the published build is installed there. Turning the setting off removed the jank on it, which points to the same cause.
- [completeness] The full unit suite was not run for this change, only the reader progress and cleanup tests.

## SUGGESTION
- [correctness] A deletion that fails, or is skipped because the app closes first, is no longer retried by scrolling the same chapter again.
- [coherence] `NovelDownloadManager.deleteChapters` clears its own failed-scan memory, so a chapter that is not downloaded still costs one directory scan per completed chapter, now in the background.
