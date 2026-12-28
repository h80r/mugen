# Tasks

## 1. Decide and prepare
**Branch:** none (user-fulfilled, no code changes)
- [x] 1.1 Decide the new scheme string: `mugen://`
- [x] 1.2 Decide migration strategy: keep `tadami://` as a compat alias alongside `mugen://`, like `tachiyomi`/`aniyomi`
- [x] 1.3 Tracker OAuth redirects (Trakt, Simkl, Bangumi, Shikimori, TMDB, MyAnimeList, MangaBaka): not re-registered; client IDs and `tadami://*-auth` redirects stay as they are
- [x] 1.4 Donation options: remove all four (Boosty, CloudTips and both USDT wallets) and hide the donation entry point
- [x] 1.5 `ERROR_LOG_HELP_URL` destination: `https://github.com/h80r/mugen` (Issues are disabled on the repo)

## 2. Backup sister signature compatibility
**Branch:** `fix/backup-legacy-sister-signature`
- [x] 2.1 Make `TadamiSisterManifest.isValid` accept `"MUGEN_SISTER"` and `"TADAMI_SISTER"`, keep writing `"MUGEN_SISTER"`
- [x] 2.2 Add a test restoring a sister backup signed `"TADAMI_SISTER"` (detected as sister, novels and anime routed by the manifest)
- [x] 2.3 Rename `BackupOrigin.TADAMI`/`TADAMI_SISTER` to `MUGEN`/`MUGEN_SISTER`, and `TadamiSisterManifest`, `TadamiMediaType`, `RestoreFromTadamiManifest` to mugen names, keeping enum ordinals, field 20000 and all proto numbers; update `MihonBackupCompatibilityTest`, `BackupWireSummaryTest`, `BackupWriterVerifyTest`
- [x] 2.4 Rename the `backup_restore_origin_tadami` key and reword it and `backup_restore_legacy_sister_option` in the base and every locale (pt-BR already says mugen)

## 3. Deep link scheme
- [x] 3.1 Add `mugen` to the 3 extension/repo intent filters in `AndroidManifest.xml` (`add-repo`, `extension-store`, `novel-extension-store`), keeping `tadami` per 1.2
- [x] 3.2 Update the 3 scheme checks in `MainActivity.kt` to accept `mugen` alongside `tadami`

## 4. Hardcoded user-visible text and links
<!-- 4.1-4.4 were already fixed by earlier changes; only confirmed here -->
- [x] 4.1 Finale stamp text `"✦ tadami ✦"` (`FinaleStamp.kt:67`, plus its KDoc)
- [x] 4.2 "TADAMI" watermark on shared quote cards (`NovelQuoteCardSharer.kt:221`, `NovelQuoteCardViews.kt:155`)
- [x] 4.3 "TADAMI ARCHIVE" label (`AuroraComponents.kt:472`)
- [x] 4.4 Hall of Fame titles in `app/src/main/assets/local/secret_hall_scene.json` (lines 4, 7, 12, 15)
- [x] 4.5 About screen: point the translation help link (`AboutScreen.kt:245`) at mugen's `TRANSLATION.md`, and rename the `AboutFooterLinkLabel.Tadami` value used for the mugen link (`:534`, `:544`, `:565`), keeping the upstream credit link (`:536`)
- [x] 4.6 `ERROR_LOG_HELP_URL` in `AnimeLibraryUpdateJob.kt`, `MangaLibraryUpdateJob.kt`, `NovelLibraryUpdateJob.kt`, per 1.5
- [x] 4.7 Remove the four upstream donation options (`assets/donation_options.json`) and the donation entry point, per 1.4

## 5. File names and User-Agents
- [x] 5.1 Rename shared cache/log files to `mugen_*`: `*_update_errors.txt` (3 update jobs), `tadami_translation_error_*` (`TranslationNotificationManager.kt:224`), `tadami_crash_logs.txt` and `tadami_logcat_dump.tmp` (`CrashLogUtil.kt`), `tadami_storage_test_` (`StorageManager.kt:259`)
- [x] 5.2 mugen User-Agents in `MangaDexTrendingSource.kt:159`, `ShikimoriTrendingSource.kt:176`, `AniListRequestGuard.kt:26`, `ShikimoriSimilarSource.kt:46`, `MangaBakaApi.kt:54-56` (including the repo URL), `MangaUpdatesInterceptor.kt:22`, keeping each API's required format
- [x] 5.3 Wiktionary User-Agent (`WiktionaryDictionaryProvider.kt:735`) with mugen's project URL as the contact, per Wikimedia's policy
- [x] 5.4 User-Agent in `tools/genre-ontology/generate.ps1:16`

## 6. Strings in the base and every locale
- [x] 6.1 Replace "Tadami" with "mugen" in the base English strings: onboarding (`base/strings.xml` lines ~241, 254, 258), repo legal warning and tip (~263, 286), `omnibuilder_title` (~1518)
- [x] 6.2 Rewrite the embedded Disclaimer, Terms of Service, Privacy Policy and DMCA texts (`base/strings.xml` ~268–271) for mugen, together with group 7.1
- [x] 6.3 Apply the same rename in every other locale's strings
- [x] 6.4 Extend the "never Tadami" test from `PortugueseTranslationCoverageTest` to the base and every locale, allowlisting only `about_footer_tadami_name`

## 7. Repository docs and assets
- [x] 7.1 Rewrite DISCLAIMER.md, TERMS_OF_SERVICE.MD, PRIVACY.MD, DMCA.md, CONTRIBUTING.md and TRANSLATION.md for mugen, keeping them in sync with the in-app copies
- [x] 7.2 Update `tools/lnreader-plugin-converter/README.md`
- [x] 7.3 Replace the 7 Tadami-branded files in `screenshots/`
- [x] 7.4 Review `assets/licenses/image-reader-NOTICE.txt:9` ("imposed by Tadami") against the LGPL text: name mugen as the distributor if the notice is about the distributor

## 8. Internal names
- [x] 8.1 Fix the macrobenchmark target package (`com.tadami.aurora.benchmark` → `dev.h80r.mugen.benchmark`) in `LibraryScrollBenchmark.kt:12`, `ReaderScrollBenchmark.kt:15` and `macrobenchmark/README.md:38`
- [x] 8.2 Rename the `com.tadami.aurora` fixtures in the core/common Cloudflare tests
- [x] 8.3 Rename the `TADAMI_PERF_*` log tags in `MangaScreenModel.kt` and `NovelScreenModel.kt`
- [x] 8.4 Check whether external novel plugins or user scripts reference `TadamiBridge`/`TadamiPicker`; rename them (`assets/TadamiPicker.js`, `OmniBuilderScreen.kt`, `NovelWebViewFetchBridge.kt`) only if nothing external depends on them: a GitHub code search found no external use, so both are now `MugenBridge`/`MugenPicker`

## 9. Fork sync
- [x] 9.1 Add a decision to `.fork-sync/decisions.yml`: the fork's text names the app mugen; upstream strings and texts that say Tadami are rewritten on sync, with the strings test in `checks`

## 10. Verification
- [x] 10.1 Run `./gradlew spotlessCheck`, the unit tests and `assembleDebug`
- [x] 10.2 Restore a `TADAMI_SISTER` sister backup (generated file, in an isolated install) and confirm novels and anime land in the right sections
- [x] 10.3 Trigger each deep link intent filter (`adb shell am start -W -a android.intent.action.VIEW -d "<scheme>://<host>"`) under the new scheme and `tadami://`
- [x] 10.4 Confirm `git grep -i tadami` only matches the allowlist: About credit, translation credential crypto identifiers, `tadami-mpv-lib`, the `tadami://` alias and OAuth redirects, and code comments
