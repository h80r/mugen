# Tasks

## 1. Decide and prepare
**Branch:** none (user-fulfilled, no code changes)
- [ ] 1.1 Decide the new scheme string (e.g. `mugen://`)
- [ ] 1.2 Decide migration strategy: keep `tadami://` as a compat alias alongside the new scheme (recommended, like `tachiyomi`/`aniyomi` today) vs. cut over
- [ ] 1.3 Register the new redirect URI with Trakt's OAuth app dashboard
- [ ] 1.4 Register the new redirect URI with Simkl's OAuth app dashboard
- [ ] 1.5 Register the new redirect URI with Bangumi's OAuth app dashboard
- [ ] 1.6 Register the new redirect URI with Shikimori's OAuth app dashboard
- [ ] 1.7 Register the new redirect URI with TMDB's OAuth app dashboard
- [ ] 1.8 Register the new redirect URI with MyAnimeList's OAuth app dashboard
- [ ] 1.9 Register the new redirect URI with MangaBaka's OAuth app dashboard
- [ ] 1.10 Decide whether to re-register the Trakt OAuth app under the mugen name (`Trakt.kt:48` comment), or leave the existing "Tadami"-named registration as-is
- [ ] 1.11 Decide the donation option: remove the Boosty entry (`boosty.to/tadami/donate` in `assets/donation_options.json`) or replace it with a mugen account
- [ ] 1.12 Decide the help destination for `ERROR_LOG_HELP_URL` (proposal: `github.com/h80r/mugen/issues`)

## 2. Backup sister signature compatibility
**Branch:** `fix/backup-legacy-sister-signature`
- [ ] 2.1 Make `TadamiSisterManifest.isValid` accept `"MUGEN_SISTER"` and `"TADAMI_SISTER"`, keep writing `"MUGEN_SISTER"`
- [ ] 2.2 Add a test restoring a sister backup signed `"TADAMI_SISTER"` (detected as sister, novels and anime routed by the manifest)
- [ ] 2.3 Rename `BackupOrigin.TADAMI`/`TADAMI_SISTER` to `MUGEN`/`MUGEN_SISTER`, and `TadamiSisterManifest`, `TadamiMediaType`, `RestoreFromTadamiManifest` to mugen names, keeping enum ordinals, field 20000 and all proto numbers; update `MihonBackupCompatibilityTest`, `BackupWireSummaryTest`, `BackupWriterVerifyTest`
- [ ] 2.4 Rename the `backup_restore_origin_tadami` key and reword it and `backup_restore_legacy_sister_option` in the base and every locale (pt-BR already says mugen)

## 3. Deep link scheme and OAuth redirects
- [ ] 3.1 Add the new scheme to the 3 extension/repo intent filters in `AndroidManifest.xml` (`add-repo`, `extension-store`, `novel-extension-store`), per 1.2
- [ ] 3.2 Update the 3 scheme checks in `MainActivity.kt` to accept the new scheme (and `tadami` per 1.2)
- [ ] 3.3 Add the new scheme to the `*-auth` intent filter (`AndroidManifest.xml` around line 331) for the trackers registered in 1.3–1.9
- [ ] 3.4 Update `REDIRECT_URI`/`REDIRECT_URL` for each registered tracker: `Tmdb.kt`, `SimklApi.kt`, `BangumiApi.kt`, `Trakt.kt` (and its comment per 1.10), `ShikimoriApi.kt`, MyAnimeList, `MangaBakaApi.kt:289`
- [ ] 3.5 Update the `TraktTrackerTest.kt` assertion to match

## 4. Hardcoded user-visible text and links
- [ ] 4.1 Finale stamp text `"✦ tadami ✦"` (`FinaleStamp.kt:67`, plus its KDoc)
- [ ] 4.2 "TADAMI" watermark on shared quote cards (`NovelQuoteCardSharer.kt:221`, `NovelQuoteCardViews.kt:155`)
- [ ] 4.3 "TADAMI ARCHIVE" label (`AuroraComponents.kt:472`)
- [ ] 4.4 Hall of Fame titles in `app/src/main/assets/local/secret_hall_scene.json` (lines 4, 7, 12, 15)
- [ ] 4.5 About screen: point the translation help link (`AboutScreen.kt:245`) at mugen's `TRANSLATION.md`, and rename the `AboutFooterLinkLabel.Tadami` value used for the mugen link (`:534`, `:544`, `:565`), keeping the upstream credit link (`:536`)
- [ ] 4.6 `ERROR_LOG_HELP_URL` in `AnimeLibraryUpdateJob.kt`, `MangaLibraryUpdateJob.kt`, `NovelLibraryUpdateJob.kt`, per 1.12
- [ ] 4.7 Donation option in `assets/donation_options.json`, per 1.11

## 5. File names and User-Agents
- [ ] 5.1 Rename shared cache/log files to `mugen_*`: `*_update_errors.txt` (3 update jobs), `tadami_translation_error_*` (`TranslationNotificationManager.kt:224`), `tadami_crash_logs.txt` and `tadami_logcat_dump.tmp` (`CrashLogUtil.kt`), `tadami_storage_test_` (`StorageManager.kt:259`)
- [ ] 5.2 mugen User-Agents in `MangaDexTrendingSource.kt:159`, `ShikimoriTrendingSource.kt:176`, `AniListRequestGuard.kt:26`, `ShikimoriSimilarSource.kt:46`, `MangaBakaApi.kt:54-56` (including the repo URL), `MangaUpdatesInterceptor.kt:22`, keeping each API's required format
- [ ] 5.3 Wiktionary User-Agent (`WiktionaryDictionaryProvider.kt:735`) with mugen's project URL as the contact, per Wikimedia's policy
- [ ] 5.4 User-Agent in `tools/genre-ontology/generate.ps1:16`

## 6. Strings in the base and every locale
- [ ] 6.1 Replace "Tadami" with "mugen" in the base English strings: onboarding (`base/strings.xml` lines ~241, 254, 258), repo legal warning and tip (~263, 286), `omnibuilder_title` (~1518)
- [ ] 6.2 Rewrite the embedded Disclaimer, Terms of Service, Privacy Policy and DMCA texts (`base/strings.xml` ~268–271) for mugen, together with group 7.1
- [ ] 6.3 Apply the same rename in every other locale's strings
- [ ] 6.4 Extend the "never Tadami" test from `PortugueseTranslationCoverageTest` to the base and every locale, allowlisting only `about_footer_tadami_name`

## 7. Repository docs and assets
- [ ] 7.1 Rewrite DISCLAIMER.md, TERMS_OF_SERVICE.MD, PRIVACY.MD, DMCA.md, CONTRIBUTING.md and TRANSLATION.md for mugen, keeping them in sync with the in-app copies
- [ ] 7.2 Update `tools/lnreader-plugin-converter/README.md`
- [ ] 7.3 Replace the 7 Tadami-branded files in `screenshots/`
- [ ] 7.4 Review `assets/licenses/image-reader-NOTICE.txt:9` ("imposed by Tadami") against the LGPL text: name mugen as the distributor if the notice is about the distributor

## 8. Internal names
- [ ] 8.1 Fix the macrobenchmark target package (`com.tadami.aurora.benchmark` → `dev.h80r.mugen.benchmark`) in `LibraryScrollBenchmark.kt:12`, `ReaderScrollBenchmark.kt:15` and `macrobenchmark/README.md:38`
- [ ] 8.2 Rename the `com.tadami.aurora` fixtures in the core/common Cloudflare tests
- [ ] 8.3 Rename the `TADAMI_PERF_*` log tags in `MangaScreenModel.kt` and `NovelScreenModel.kt`
- [ ] 8.4 Check whether external novel plugins or user scripts reference `TadamiBridge`/`TadamiPicker`; rename them (`assets/TadamiPicker.js`, `OmniBuilderScreen.kt`, `NovelWebViewFetchBridge.kt`) only if nothing external depends on them

## 9. Fork sync
- [ ] 9.1 Add a decision to `.fork-sync/decisions.yml`: the fork's text names the app mugen; upstream strings and texts that say Tadami are rewritten on sync, with the strings test in `checks`

## 10. Verification
- [ ] 10.1 Run `./gradlew spotlessCheck`, the unit tests and `assembleDebug`
- [ ] 10.2 Restore a real `TADAMI_SISTER` sister backup and confirm novels and anime land in the right sections
- [ ] 10.3 Trigger each deep link intent filter (`adb shell am start -W -a android.intent.action.VIEW -d "<scheme>://<host>"`) under the new scheme and `tadami://`
- [ ] 10.4 Complete an OAuth login for each tracker whose redirect changed
- [ ] 10.5 Confirm `git grep -i tadami` only matches the allowlist: About credit, translation credential crypto identifiers, `tadami-mpv-lib`, unregistered OAuth redirects, and code comments
