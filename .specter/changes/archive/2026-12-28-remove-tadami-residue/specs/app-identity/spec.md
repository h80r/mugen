# Delta for App Identity

## ADDED Requirements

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
Source: `*LibraryUpdateJob.kt` (`ERROR_LOG_HELP_URL`), `app/src/main/assets/donation_options.json`, `AboutScreen.kt`.

#### Scenario: Error log help opens mugen support
- GIVEN a library update finished with errors
- WHEN the user opens the help link from the error notification
- THEN it opens a mugen destination, not `t.me/TadamiSupport`

#### Scenario: No donation entry point
- GIVEN a user opens the About screen
- WHEN its actions are shown
- THEN there is no donation option

## MODIFIED Requirements

### Requirement: Backup wire signature reflects mugen identity
The system SHALL use `"MUGEN_SISTER"` as the default sister-app manifest signature (protobuf field 20000), leaving it off the wire as ProtoBuf does with default values, and SHALL recognize a missing signature and both `"MUGEN_SISTER"` and the legacy `"TADAMI_SISTER"` when reading, so sister backups from mugen before v0.72.81 and from the Tadami app restore with their anime/novel routing. (Previously: wrote and recognized only `"MUGEN_SISTER"`, replacing `"TADAMI_SISTER"`.)
Source: `app/src/main/java/eu/kanade/tachiyomi/data/backup/models/MugenSisterManifest.kt`.

#### Scenario: A legacy sister backup restores with its manifest
- GIVEN a sister-compatible backup whose manifest signature is `"TADAMI_SISTER"`
- WHEN it is restored
- THEN it is detected as a sister backup and its novel and anime entries route by the manifest, not as manga

### Requirement: Tracker User-Agent headers reflect mugen identity
The system SHALL send mugen-branded User-Agent headers on every outbound API request it makes in its own name — trackers, discovery and suggestion providers (AniList, MangaDex, Shikimori), MangaBaka, MangaUpdates and Wiktionary — following each API's required format and contact policy. (Previously: covered only the tracker APIs under `data/track/`.)

### Requirement: Hall of Fame easter egg reflects mugen identity
The system SHALL present the "Hall of Fame" easter egg under the mugen name in every locale, including the scene asset it loads. (Previously: sourced from `SecretHallSceneConfig.kt` only; `assets/local/secret_hall_scene.json` still says Tadami.)
