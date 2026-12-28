# App Identity Specification

## Requirements

### Requirement: App display name
The system SHALL present "mugen" (all lowercase) as the app's display name everywhere the app name is shown to the user (launcher label, system UI, About/Help screens), sourced from the `app_name` string resource across all locales.
Source: `i18n/src/commonMain/moko-resources/*/strings.xml`, `i18n-aniyomi/.../strings.xml`, `AndroidManifest.xml` (`android:label`).

#### Scenario: App name is consistent across locales
- GIVEN any supported locale (base, ar, id, ru)
- WHEN the app name string resource is resolved
- THEN it renders as "mugen"

### Requirement: applicationId identity
The system SHALL build under the applicationId/namespace `dev.h80r.mugen` (with existing debug/localdev/benchmark variant suffixes preserved) across the app, domain, and data modules.
Source: `app/build.gradle.kts`, `domain/build.gradle.kts`, `data/build.gradle.kts`, `settings.gradle.kts`.

#### Scenario: Debug and release variants share the mugen base id
- GIVEN a debug build variant
- WHEN its applicationId is resolved
- THEN it is `dev.h80r.mugen` plus the existing debug suffix, not the old `com.tadami.aurora` base

### Requirement: Launcher icon and splash logo
The system SHALL use mugen-branded artwork for the adaptive launcher icon (foreground/background/monochrome layers), the fallback launcher icon, the Play Store listing icon, and the Android 12+ splash screen icon.
Source: `app/src/main/res/mipmap*/ic_launcher*`, `app/src/debug/ic_launcher-playstore.png`, `app/src/main/res/drawable-nodpi/ic_splash_logo.png`.

#### Scenario: Cold launch shows the mugen splash logo
- GIVEN a cold app launch on Android 12+
- WHEN the splash screen renders
- THEN it displays the mugen splash artwork via `windowSplashScreenAnimatedIcon`, not the previous Tadami artwork

### Requirement: About screen credit structure
The system SHALL show exactly two credit sections on the About screen, in order: a "mugen" section (project identity, GitHub link to `github.com/h80r/mugen`, no Telegram links) followed by a "Tadami" upstream-credit section (GitHub link to `github.com/andarcanum/Tadami-Aniyomi-fork`). No separate Aniyomi section is shown. The screen's wordmark header renders "mugen" (theme-adaptive color) beside a gradient badge containing the "無限" glyph.
Source: `app/src/main/java/eu/kanade/presentation/more/settings/screen/about/AboutScreen.kt`, `app/src/main/java/eu/kanade/presentation/more/LogoHeader.kt`.

#### Scenario: mugen section has no Telegram links
- GIVEN the About screen renders its footer link sections
- WHEN the mugen section is displayed
- THEN it shows only the GitHub entry, with no Telegram channel or group entries

#### Scenario: Tadami section is the sole upstream credit
- GIVEN the About screen renders its footer link sections
- WHEN the sections below mugen are displayed
- THEN a "Tadami" section links to `github.com/andarcanum/Tadami-Aniyomi-fork`, and no "Aniyomi" section exists

### Requirement: Help screen links match About screen branding
The system SHALL present the same mugen-branded GitHub link (no Telegram links) on the Help screen as on the About screen's mugen section.
Source: `app/src/main/java/eu/kanade/presentation/more/settings/screen/HelpScreen.kt`.

#### Scenario: Help screen has no Telegram links
- GIVEN the Help screen renders its support links
- WHEN the link list is displayed
- THEN it contains no `t.me/TadamiApp` or `t.me/TadamiSupport` entries

### Requirement: Backup wire signature reflects mugen identity
The system SHALL use `"MUGEN_SISTER"` as the default sister-app manifest signature (protobuf field 20000), leaving it off the wire as ProtoBuf does with default values, and SHALL recognize a missing signature and both `"MUGEN_SISTER"` and the legacy `"TADAMI_SISTER"` when reading, so sister backups from mugen before v0.72.81 and from the Tadami app restore with their anime/novel routing.
Source: `app/src/main/java/eu/kanade/tachiyomi/data/backup/models/MugenSisterManifest.kt`.

#### Scenario: A legacy sister backup restores with its manifest
- GIVEN a sister-compatible backup whose manifest signature is `"TADAMI_SISTER"`
- WHEN it is restored
- THEN it is detected as a sister backup and its novel and anime entries route by the manifest, not as manga

#### Scenario: A backup written by this build round-trips on restore
- GIVEN a backup created by the current build
- WHEN that backup is restored by the same build
- THEN the sister manifest signature is recognized and anime/novel sections route correctly

### Requirement: In-app update checker targets the mugen repository
The system SHALL check `h80r/mugen` (not the legacy Tadami fork repo) for update availability.
Source: `app/src/main/java/eu/kanade/tachiyomi/data/updater/AppUpdateChecker.kt`.

#### Scenario: Update check queries the new repo
- GIVEN the app performs an update check
- WHEN it queries GitHub for the latest release
- THEN it queries the `h80r/mugen` repository

### Requirement: Hall of Fame easter egg reflects mugen identity
The system SHALL present the "Hall of Fame" easter egg under the mugen name in every locale, including the scene asset it loads.
Source: `app/src/main/java/eu/kanade/presentation/browse/local/SecretHallSceneConfig.kt`, `app/src/main/assets/local/secret_hall_scene.json`.

#### Scenario: Easter egg title is locale-consistent
- GIVEN the Hall of Fame easter egg is triggered
- WHEN its title and roster title render in any locale
- THEN they reference mugen, not Tadami

### Requirement: Tracker User-Agent headers reflect mugen identity
The system SHALL send mugen-branded User-Agent headers on every outbound API request it makes in its own name — trackers, discovery and suggestion providers (AniList, MangaDex, Shikimori), MangaBaka, MangaUpdates and Wiktionary — following each API's required format and contact policy.
Source: `app/src/main/java/eu/kanade/tachiyomi/data/track/*/`, `data/discovery/`, `data/suggestions/sources/`, `WiktionaryDictionaryProvider.kt`.

#### Scenario: Tracker requests carry the mugen User-Agent
- GIVEN the app makes a request to a tracker API
- WHEN the `User-Agent` header is constructed
- THEN it includes "mugen" rather than "Tadami"

### Requirement: Deep link scheme reflects mugen identity
The system SHALL register its custom deep link scheme as `mugen://` for the extension/repo intent filters (`add-repo`, `extension-store`, `novel-extension-store`), and SHALL keep accepting `tadami://` as a compat alias alongside the legacy `tachiyomi`/`aniyomi` aliases.
Source: `app/src/main/AndroidManifest.xml`, `app/src/main/java/eu/kanade/tachiyomi/ui/main/MainActivity.kt`.

#### Scenario: Extension deep links resolve under the new scheme
- GIVEN a deep link using `mugen://` with host `add-repo`, `extension-store`, or `novel-extension-store`
- WHEN the app receives the intent
- THEN it routes to the same handler as the equivalent `tadami://` link

#### Scenario: Legacy scheme aliases still resolve
- GIVEN a deep link using `tadami://`, `tachiyomi://` or `aniyomi://`
- WHEN the app receives the intent
- THEN it continues to route correctly

### Requirement: Tracker OAuth redirects keep their registered URI
The system SHALL keep each redirect-based tracker (Trakt, Simkl, Bangumi, Shikimori, TMDB, MangaBaka) on the `tadami://<tracker>-auth` redirect URI registered with its external OAuth app, since a different URI would be rejected at login.
Source: `Tmdb.kt`, `SimklApi.kt`, `BangumiApi.kt`, `Trakt.kt`, `ShikimoriApi.kt`, `MangaBakaApi.kt`, `AndroidManifest.xml` (`*-auth` intent filter).

#### Scenario: OAuth login completes for a redirect-based tracker
- GIVEN a user completes the OAuth authorization step for a tracker
- WHEN the tracker redirects back to the redirect URI registered for it
- THEN the app receives and handles the redirect intent, completing login

### Requirement: No user-visible text names the upstream app
The system SHALL NOT show the upstream name "Tadami" in user-visible text — string resources in the base and every locale, hardcoded UI text, shared-image watermarks, easter-egg assets, and file names users can see or share — except the upstream credit on the About screen (`about_footer_tadami_name` and the upstream repo link).
Source: `i18n*/src/commonMain/moko-resources/*/strings.xml`, `FinaleStamp.kt`, `NovelQuoteCardSharer.kt`, `NovelQuoteCardViews.kt`, `AuroraComponents.kt`, `assets/local/secret_hall_scene.json`, `CrashLogUtil.kt`, `*LibraryUpdateJob.kt`, `TranslationNotificationManager.kt`.

#### Scenario: Strings never name the upstream app
- GIVEN the string resources of the base and every locale
- WHEN their texts are scanned for "tadami" (case-insensitive)
- THEN only the About credit key matches

#### Scenario: Shared artifacts carry the mugen name
- GIVEN a user shares a quote card, a crash log or a library update error log
- WHEN the shared image or file is produced
- THEN its watermark or file name says mugen, not Tadami

### Requirement: Support links point to mugen and no upstream donations are offered
The system SHALL point every support and help link to mugen's own destinations, and SHALL NOT offer upstream donation accounts or a donation entry point.
Source: `*LibraryUpdateJob.kt` (`ERROR_LOG_HELP_URL`), `AboutScreen.kt`.

#### Scenario: Error log help opens mugen support
- GIVEN a library update finished with errors
- WHEN the user opens the help link from the error notification
- THEN it opens a mugen destination, not `t.me/TadamiSupport`

#### Scenario: No donation entry point
- GIVEN a user opens the About screen
- WHEN its actions are shown
- THEN there is no donation option
