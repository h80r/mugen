# Proposal: Reorganize the Mais Tab and Fix Incognito Video

## Intent
Mais is a flat list that mixes everyday destinations, status screens and mode switches. Downloads and library update errors belong next to the content they describe. Modo anônimo gives no hint of what it does, and it is not even consistent: with a tracker linked, the internal video player still saves progress and marks episodes as seen.

## Scope
- New layout: a shortcut grid (Histórico, Atualizações, Estatísticas, Citações) and a list (Só baixados, Modo anônimo, Categorias, Configurações, Ajuda).
- Move Downloads to Títulos: a top-bar icon while the queue has items, otherwise an entry in the three-dot menu.
- Move library update errors to Atualizações: a top-bar icon while there are errors, otherwise an entry in the three-dot menu.
- An "i" on Modo anônimo that explains what it does.
- **Fix the internal video player so incognito stops all recording, even with a tracker linked**, as manga, novel and the external player already do.
- Out of scope: what is inside Configurações (`reorganize-settings`), and the content of the Downloads and errors screens.

## Approach
Rebuild `MoreScreenAurora` from a data list resolved from the bar configuration, so it can be tested without UI. Reuse the current Downloads and errors screens with new entry points. In `PlayerViewModel`, make `shouldPauseHistory()` the only incognito check.

Depends on `restructure-bottom-navigation`, which decides which tabs are listed in Mais.
