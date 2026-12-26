# Proposal: Remove Tadami Residue

## Intent
`rebrand-mugen-identity` renamed the app, its id, icons and About/Help branding, but the upstream name "Tadami" still reaches users and external services: hardcoded UI text, shared-image watermarks, support/donation links that point at upstream, log file names, User-Agents, English and non-pt-BR strings, repo docs and screenshots. The same rebrand changed the backup sister signature to `MUGEN_SISTER` without keeping the old value readable, so sister backups made before v0.72.81 (and by the real Tadami app) no longer restore correctly. This change was first scoped to the `tadami://` deep link scheme only (as `rebrand-mugen-deep-link-scheme`); it now carries the full inventory.

## Scope
- Backup compatibility: read both `MUGEN_SISTER` and `TADAMI_SISTER`, keep writing `MUGEN_SISTER`; rename the internal `Tadami*` backup types (enum ordinals and proto numbers unchanged)
- Deep link scheme `tadami://` (4 intent filters, 3 checks in `MainActivity.kt`) and the tracker OAuth redirect URIs (Trakt, Simkl, Bangumi, Shikimori, TMDB, MyAnimeList, MangaBaka), gated on external dashboard registration
- Hardcoded user-visible text: finale stamp, quote card watermark, "TADAMI ARCHIVE" label, Hall of Fame asset, About translation link and footer enum
- Support and donation links: `ERROR_LOG_HELP_URL` (`t.me/TadamiSupport`) and the Boosty donation option
- Cache/log file names shared with users and outbound User-Agents (discovery, suggestions, MangaBaka, MangaUpdates, Wiktionary, `tools/genre-ontology`)
- Base English strings and every locale (onboarding, repo warnings, `omnibuilder_title`, legal texts, backup labels), guarded by a test extended from the pt-BR one
- Repository docs (DISCLAIMER, TERMS_OF_SERVICE, PRIVACY, DMCA, CONTRIBUTING, TRANSLATION, `tools/` READMEs), screenshots, and a review of the LGPL notice in `assets/licenses`
- Internal low-risk names: macrobenchmark target package (currently broken), test fixtures, `TADAMI_PERF_*` log tags, `TadamiBridge`/`TadamiPicker` JS bridges
- A `.fork-sync/decisions.yml` entry so upstream syncs keep the mugen name
- **Out of scope (kept on purpose)**:
  - translation credential crypto identifiers (`"tadami-credential"` AAD, Keystore alias `tadami_translation_credentials_v1`, derivation salts), because renaming them makes saved API keys unreadable;
  - the `andarcanum/tadami-mpv-lib` dependency, a real upstream artifact;
  - the upstream credit on the About screen (`about_footer_tadami_name`, upstream repo link);
  - OAuth redirect URIs whose tracker app is not re-registered (task group 1 decides).

## Approach
Decide the external pieces first (scheme migration, OAuth registrations, support/donation targets), then ship independent groups: the backup fix first on its own branch since it fixes data loss, then deep links, UI text, files and User-Agents, strings with a repo-wide test, docs and internal names. Verify with `git grep -i tadami` reduced to an explicit allowlist.
