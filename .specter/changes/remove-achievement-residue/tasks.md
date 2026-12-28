# Tasks

## 1. Delete orphaned Achievement domain model
- [ ] 1.1 Grep-confirm zero references to `Achievement`, `AchievementCondition`, `AchievementReward` from `core/common/src/main/java/tachiyomi/core/achievement/Achievement.kt` anywhere outside the file itself
- [ ] 1.2 Delete `core/common/src/main/java/tachiyomi/core/achievement/Achievement.kt` (and the now-empty `achievement` package directory if nothing else lives there)

## 2. Delete dead ActivityDataRepository method
- [ ] 2.1 Grep-confirm zero call sites for `recordAchievementUnlock()` anywhere outside its own interface/impl declaration
- [ ] 2.2 Remove `recordAchievementUnlock()` from the `ActivityDataRepository` interface and its implementation (impl around line 160)
- [ ] 2.3 Leave the `achievementsUnlocked`/`achievements_unlocked` field/column in place (schema migration for a single always-zero column is out of scope — noted as intentionally deferred)

## 3. Prune orphaned achievement locale strings
- [ ] 3.1 Build the list of live `achievement_*` keys still referenced in Kotlin (`achievement_stat_*`, `achievement_comparison_title`, `achievement_days_unit`, `achievement_hours*`/`achievement_minutes*`, `achievement_period_*`, `achievement_year_activity_title`, `achievement_no_activity`, `achievement_activity_bar_a11y`, and any others found by a fresh grep for `AYMR.strings.achievement_` / `MR.strings.achievement_`)
- [ ] 3.2 Remove every `achievement_*` key NOT in that live list from base + all locale strings.xml files (expect roughly the per-achievement title/description/flavor-text keys starting at `i18n/.../pt-rBR/strings.xml:850` and their base/other-locale counterparts)
- [ ] 3.3 Remove each key from base and pt-BR together: `PortugueseTranslationCoverageTest` fails on a key present in only one of them. Then build the app (or run the moko-resources string-check task if one exists) to confirm no live code references a key that was just removed

## 4. Update backup-restore spec
- [ ] 4.1 Spec delta already written (`specs/backup-restore/spec.md`) removing the stale "Manual backup triggers achievement tracking" requirement — no code change needed here since `AchievementEvent` doesn't exist; this task is just confirming the delta is accurate before archive merges it
