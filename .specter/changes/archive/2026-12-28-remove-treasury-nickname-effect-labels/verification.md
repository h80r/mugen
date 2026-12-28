# Verification: remove-treasury-nickname-effect-labels

## Verdict
PASS

Checked on a device in pt-BR with build 0.85.4 (448): the "Efeito" picker shows all 17 effects plus "Nenhum" in Portuguese, none mentioning Treasury. `spotlessCheck`, `assembleDebug` and the `i18n` and `ui.home` unit tests pass.

## CRITICAL
None.

## WARNING
None.

## SUGGESTION
- [completeness] The ar, es and ru locales have no translation for the 6 new keys, so they fall back to English. The proposal only covers base and pt-BR.
- [coherence] `isTreasury()` and the picker's comment in `HomeHubTab.kt` still use the Treasury name internally. No user sees it, and renaming was not in scope.
