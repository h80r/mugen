# Proposal: Fix Library Swipe Dead End and Clipped Cover Badges

## Intent
With "Deslizar troca de categorias" on, swiping in Títulos can never change the media type, even when the type has no categories to swipe through: the gesture does nothing. Also, the downloaded/unread badges on the standard card style are cut off by the cover: slightly in phone portrait, badly in tablet-mode portrait, and a little in tablet-mode landscape.

## Scope
- With the setting on, swiping past the last (or first) category moves to the next (or previous) media type; a type with one or no categories passes straight through.
- Show badges in full on the standard card style for anime, manga and novel, in every orientation and tablet mode.
- Out of scope: behavior with the setting off (swipe already changes type), and the glow-contour card style unless it shares the same defect.

## Approach
Let a horizontal drag that the category pager cannot consume reach the media-type pager, instead of disabling that pager outright. For badges, reproduce first and fix the shared layout rather than patching each of the three grids.
