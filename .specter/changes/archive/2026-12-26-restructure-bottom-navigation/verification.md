# Verification: restructure-bottom-navigation

## Verdict
PASS

Every Scope item and delta scenario has corresponding work. Checked on one phone (Galaxy, Android), including a migration from saved values, all media types, a hidden type, and both orientations with tablet mode, the classic style and the E-Ink profile.

## CRITICAL
None.

## WARNING
- [correctness] The full unit suite is not green: 13 of 5,779 tests fail. None covers code changed here. Run on their own, 8 of them fail identically on `develop` (4630c9aa6): `AnimeExtensionApiTest`, `MangaLibraryScreenModelSeriesTest`, `MultilingualQueryHelperTest` (2), `NovelReaderPreferencesTest`, `NovelReaderScreenModelTest` (2) and `NovelSelectedTextTranslationScreenModelTest`. The other 5 pass on their own on both branches: `NovelReaderStatusBarExitRegressionTest` (2), `MangaScreenModelTest` (2) and `HomeGreetingSessionTest`. The full suite was not run on `develop`, so their order dependence there is presumed.
- [correctness] With the project's default test settings the full suite ends in `Java heap space`. The complete run needed 2 GB per process and 3 processes, set outside the repository.
- [correctness] No real tablet was available. Tablet mode was checked by forcing it on the phone, so the full-height rail items were not seen.

## SUGGESTION
- [correctness] On the E-Ink monochrome profile the media type tabs in Títulos show near-white labels on white. This change does not touch those tabs.
- [correctness] The library snackbar's new position in landscape was built but not seen on the device.
