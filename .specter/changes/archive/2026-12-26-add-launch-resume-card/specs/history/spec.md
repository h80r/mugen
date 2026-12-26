# Delta for History

## ADDED Requirements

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
