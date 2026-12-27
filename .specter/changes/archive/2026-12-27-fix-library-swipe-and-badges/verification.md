# Verification: fix-library-swipe-and-badges

## Verdict
PASS

Checked on a Galaxy S24 Ultra. Swipes: with and without categories, short flicks and long drags, both directions, a hidden media type, and the setting off. Badges: manga and novels, with four-digit counts, language badge and pin, in portrait and landscape, normal and tablet mode. Spotless passes.

## CRITICAL
- None

## WARNING
- [correctness] Anime badges were not seen on a device: the test library has no anime. They use the same `AuroraCard`, `EntryGridCover` and `BadgeGroup` as manga.
- [correctness] Tablet mode was simulated on the phone by lowering the display density, not checked on a tablet or foldable.
- [correctness] Three unit tests fail in the presentation, library and `domain.ui` suite, and the same three fail on `develop`: one in `MangaLibraryScreenModelSeriesTest`, two in `NovelReaderStatusBarExitRegressionTest`. They pass when only those classes run.

## SUGGESTION
- [correctness] Starting a swipe towards another type and letting it spring back still moves that type to its first or last category, losing the remembered one.
- [completeness] Glow-contour cards wrap their badges too, but the pin can still overlap them on narrow cards. That style is out of scope.
- [completeness] The setting's summary in es, ar and ru still describes the old behavior; only base and pt-BR were in scope.
