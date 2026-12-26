# Verification: add-launch-resume-card

## Verdict
PASS

Every Scope item and delta scenario has corresponding work. Checked on one phone: continue and start for the three media types, nothing left to read, tap, drag to both sides, hold, timeout, rotation, return from the background, shortcut and notification intents, incognito mode, the settings switch, light theme, monochrome E-Ink, and simulated tablet density in both orientations.

## CRITICAL
None.

## WARNING
- [correctness] App lock was checked only while locked, when no card is visible. Showing it after unlocking needs the user's fingerprint, so only its rules were unit-tested.
- [correctness] Anime was checked with a temporary entry that had no source. The card opens the internal player, but resuming at the saved position and the external player were not seen working.
- [correctness] The full unit suite is not green: 13 of 5,807 tests fail. They are the same 13 recorded in the verification of `restructure-bottom-navigation`. The suite ran before the settings switch was added; its related tests passed afterwards.

## SUGGESTION
- [correctness] The card staying above snackbars was built but not seen on the device.
- [completeness] The Aurora background running under the side rail in landscape was fixed on this branch at the user's request, in its own commit, although it is outside the proposal.
