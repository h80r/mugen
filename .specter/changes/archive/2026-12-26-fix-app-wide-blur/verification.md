# Verification: fix-app-wide-blur

## Verdict
PASS

## CRITICAL
None.

## WARNING
- [correctness] Not tested on a device where the system window blur used to work, such as a Pixel (task 5.2, waived by the user). The new blur does not use that system feature.
- [correctness] The opaque panels over a playing video (task 3.5) follow from the code and were not tried in the player.
- [correctness] The full unit suite fails (12 or 13 tests per run), and every failure also happens on `develop`. `NovelReaderNativeReflowTest` and `NovelReaderStatusBarExitRegressionTest` take turns failing when run together, on both branches. An `app` test worker also runs out of memory on both, so some tests may not have run.

## SUGGESTION
- [coherence] Without blur, the manga chapter navigator keeps the opacity from the user's reader setting (90% by default) instead of being opaque.
- [correctness] In the manga page actions, the blue "customize action colors" label has low contrast over white pages.
- [correctness] Opening the novel settings sheet has about 6% janky frames with blur, against 3.5% without.
- [coherence] Found on the way, not part of this change: `NovelImageActionsDialog` has Russian text in the code, the genre filter lists popular genres in Russian, and the finale stamp still reads "tadami".
