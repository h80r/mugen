# History Specification

## Requirements

### Requirement: Per-media reading/watching history
The system SHALL track history of read chapters, watched episodes, and read novel chapters, with anime and manga each backed by a full interactor set (Get/GetNext/Upsert/Remove) that novel does not fully mirror.
Source: `domain/.../history/{anime,manga,novel}/`.

#### Scenario: Anime and manga have symmetric history interactors
- GIVEN a developer looks for `UpsertAnimeHistory` and `UpsertMangaHistory`
- WHEN they check the domain interactor layer
- THEN both exist with matching Get/GetNext/Upsert/Remove interactor sets

#### Scenario: Novel history lacks a dedicated interactor layer
- GIVEN a developer looks for `UpsertNovelHistory` or `RemoveNovelHistory`
- WHEN they check `domain/.../history/novel/`
- THEN no such interactor files exist — only `GetTotalNovelReadDuration` is present; novel history writes go directly through `NovelProgressPersistenceController`/`NovelReaderScreenModel` against `NovelHistoryRepository`, bypassing the interactor layer used by anime and manga

### Requirement: Resume card on launch
On a cold start with no explicit destination, the system SHALL show for 5 seconds a card that opens the last title seen, when it has an unfinished chapter or episode or an unread next one.

#### Scenario: Unfinished chapter
- GIVEN the last item seen is chapter 12 of a manga, not finished
- WHEN the app is started
- THEN the card shows the continue icon, and tapping it opens that chapter where the user stopped

#### Scenario: Finished chapter with a next one
- GIVEN the last item seen is chapter 12, finished, and chapter 13 is unread
- WHEN the app is started
- THEN the card shows the next-chapter icon, and tapping it opens chapter 13

#### Scenario: Nothing left to read
- GIVEN the last item seen is finished and there is no unread next one
- WHEN the app is started
- THEN no card is shown

#### Scenario: Temporary by design
- GIVEN the card is visible
- WHEN 5 seconds pass without interaction, or the user drags it sideways
- THEN it disappears, and its border emptied counterclockwise to show the remaining time

#### Scenario: Media type and action without text
- GIVEN the card shows only the cover
- WHEN it appears for an anime, a manga or a novel
- THEN the border color differs for each type, and TalkBack announces the action, the number and the title

#### Scenario: Holding the card
- GIVEN the card is visible
- WHEN the user holds it
- THEN the time pauses, a tooltip above it says "Continuar Cap. 12" or "Começar Cap. 13", and letting go does not open the title

#### Scenario: Card turned off
- GIVEN "Cartão para retomar ao abrir" is off in Configurações → Aparência
- WHEN the app is started
- THEN no card is shown

#### Scenario: Not a cold start
- GIVEN the app was in the background, or was opened from a notification, shortcut or link
- WHEN it comes to the foreground
- THEN no card is shown
