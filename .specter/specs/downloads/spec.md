# Downloads Specification

## Requirements

### Requirement: Unified download engine facade
The system SHALL aggregate three independent per-media download backends (anime, manga, novel) behind one `DownloadEngineFacade` presenting a shared snapshot, speed tracker, and completion tracker.
Source: `app/.../data/download/engine/DownloadEngineFacade.kt`.

#### Scenario: Novel queue manager is a singleton, not an injected instance
- GIVEN `AnimeDownloadManager` and `MangaDownloadManager` are injected class instances
- WHEN the novel backend is examined
- THEN `NovelDownloadQueueManager` is architecturally different — a singleton `object`, not an injected class

#### Scenario: Global pause/resume/cancel fans out to all three backends
- GIVEN downloads are queued across anime, manga, and novel
- WHEN the user triggers "pause all"
- THEN the pause is applied to the anime, manga, and novel backends in sequence, not just the currently visible one

### Requirement: Novel download throttling
The system SHALL apply a distinct anti-rate-limit throttle subsystem to novel downloads (delay, jitter, timeout, failure cooldown) not present for anime or manga, because novel sources are typically scraped web content more prone to rate-limiting than anime/manga APIs.
Source: `novelDownloadDelayMs`/`novelDownloadJitterMs`/`novelDownloadTimeoutMs`/`novelDownloadFailureCooldownMs`, `NovelDownloadThrottleSettingsDialog.kt`.

#### Scenario: Throttle values are clamped client-side
- GIVEN a user attempts to set `novelDownloadDelayMs` to 999999
- WHEN they save the setting
- THEN the value is clamped to the valid range (0–30000ms) to prevent an unusable downloader configuration

#### Scenario: Defaults apply without user configuration
- GIVEN a user has never opened the novel download throttle settings
- WHEN novel chapters are downloaded
- THEN a 1200ms delay and 400ms jitter are applied between requests by default

### Requirement: Auto-download and cleanup rules
The system SHALL support per-media auto-download of new chapters/episodes (with category include/exclude lists) and automatic removal of downloads after being read/marked-read, excluding bookmarked entries.

#### Scenario: Remove-after-read respects a keep-slot count
- GIVEN "remove after read" is configured to keep 2 slots
- WHEN a chapter is read
- THEN only the oldest downloaded chapters beyond the 2 most recent are removed, not all read chapters

#### Scenario: Bookmarked chapters are excluded from auto-removal
- GIVEN a downloaded chapter is bookmarked and "remove after read" is active
- WHEN that chapter is marked read
- THEN it is not deleted, because bookmarked entries are excluded from removal

### Requirement: Novel read cleanup runs once per completed chapter
The system SHALL run the novel reader's automatic download removal only when a chapter goes from unread to read, and MUST NOT do its storage work on the main thread.

#### Scenario: Finishing a chapter
- GIVEN "After reading automatically delete" is set to the second to last read chapter
- WHEN the user reaches the end of an unread novel chapter
- THEN the download of the chapter before it is removed once

#### Scenario: Scrolling a chapter that is already read
- GIVEN automatic removal is enabled and the open novel chapter is already read
- WHEN the user scrolls through it
- THEN no download removal runs and scrolling stays as smooth as in an unread chapter

### Requirement: Downloads are reached from Títulos
The system SHALL offer Downloads in Títulos: as a top-bar icon with the pending count while any anime, manga or novel download is queued, and in the three-dot menu otherwise.

#### Scenario: Active queue
- GIVEN only novel chapters are queued
- WHEN the user opens Títulos
- THEN the Downloads icon is shown with the pending count

#### Scenario: Paused queue
- GIVEN downloads are paused with items pending
- WHEN the user opens Títulos
- THEN the Downloads icon is still shown

#### Scenario: Empty queue
- GIVEN no downloads are queued
- WHEN the user opens the three-dot menu in Títulos
- THEN Downloads is listed

#### Scenario: Empty library
- GIVEN the library has no titles
- WHEN the user opens Títulos
- THEN Downloads is still reachable from that screen

#### Scenario: Queue opens where the downloads are
- GIVEN only manga chapters are queued
- WHEN the user opens Downloads
- THEN the Mangá tab is shown first
