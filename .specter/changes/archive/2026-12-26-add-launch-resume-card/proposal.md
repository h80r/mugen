# Proposal: Offer to Resume the Last Title on Launch

## Intent
Going back to what you were last reading or watching takes several taps after opening the app. A temporary card right after launch makes it one tap, and gets out of the way by itself.

## Scope
- On cold start, show a card in the bottom-right corner for 5 seconds with the last manga, novel or anime opened.
- The card is only the cover. An icon tells whether the tap continues an unfinished chapter or starts the next unread one; TalkBack says it in words, such as "Continuar capítulo 12".
- Its border has one color per media type (anime, manga, novel) and empties counterclockwise over the 5 seconds; dragging the card sideways dismisses it.
- Show nothing if the last chapter is finished and there is no unread next one.
- A switch in Configurações → Aparência, on by default, turns the card off.
- Out of scope: showing it when returning from the background and a list of several titles.

## Approach
A pure resolver turns the newest history entry into "continue X", "start Y" or nothing. The card is an overlay in `HomeScreen`, above the navigation bar, opening the reader or player the same way Histórico does. See `design.md`.
