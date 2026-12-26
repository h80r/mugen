# Tasks

## 1. Swipe continues into the next media type
- [ ] 1.1 In `app/src/main/java/eu/kanade/tachiyomi/ui/library/anime/AnimeLibraryTab.kt`, stop disabling the media-type pager whenever the setting is on (`disablePagerScroll = swipeSwitchesCategories`, line 1818; consumed at `presentation/components/TabbedScreenAurora.kt:430`)
- [ ] 1.2 Hand off to the media-type pager when the category pager is at its first/last page, or has at most one category (the three `HorizontalPager`s at lines ~769, ~872 and ~986)
- [ ] 1.3 On entering a type by swipe, open its first category when moving forward and its last when moving back, so the sequence is continuous
- [ ] 1.4 Extract the "consume or hand off" decision into a pure function and test it: no categories, one category, middle, first and last category, first and last media type (extend `AuroraCategorySwipeTest.kt`)
- [ ] 1.5 Update the setting's summary in base and pt-BR to describe the new behavior

## 2. Badges fully visible on standard cards
- [ ] 2.1 Reproduce on standard cards in phone portrait, tablet-mode portrait and tablet-mode landscape, and write the cause into this file. Suspects: the badge row overflowing narrow columns, and the clipped 12dp card corners around the 6dp badge inset (`presentation/components/AuroraCard.kt:176-184`)
- [ ] 2.2 Fix it in the shared layout (`AuroraCard.kt` / `BadgeGroup` in `presentation-core/.../components/Badges.kt`) so manga, anime and novel all benefit
- [ ] 2.3 Check that the badges do not collide with the pin badge in the top-end corner when a card is narrow

## 3. Verification
- [ ] 3.1 Swipe through all types with the setting on, with and without categories, and with a hidden media type; repeat with the setting off to confirm nothing changed
- [ ] 3.2 Compare badges with three-digit counts, a language badge and a pinned entry in the four orientation/tablet combinations, for the three media types
