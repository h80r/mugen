# Proposal: Reorganize Mais and Settings

## Intent
The area under Mais is confusing: the same thing is reached by different paths, related options are spread over several screens, and group screens add taps without helping. Modo incógnito does not explain itself and, with a tracker linked, the internal player still records progress. After this change every screen and option has one home that is easy to predict and to find by search.

This change replaces `reorganize-more-tab`, `reorganize-settings` and `unify-settings-tabs-aurora-style`, and takes group 1 of `remove-achievement-residue`.

## Scope
- A complete inventory of everything reachable from Mais, at every level, with its new place (`inventory.md`), approved by the user before any code moves.
- New Mais: general search, shortcut grid, the two modes side by side, and Configurações.
- New Settings root: six expandable cards that list the final screens. The four group screens go away.
- Move each option to its new place, dropping repeated entries.
- Downloads reached from Títulos, and update errors from Atualizações.
- Ajuda merged into Sobre, and Categorias only under Biblioteca.
- Internal player records nothing in incognito, even with a tracker linked; an "i" explains the mode.
- Clearer names and descriptions, in base and pt-BR, after the user approves the list.
- The same Aurora look as the rest of the app on every screen touched, including the legacy tabs, the three import screens and the dictionary history.
- Remove the dead "Notificações de conquistas" option.
- Out of scope: any other option removal, new features, the content of the Histórico, Explorar, Fontes, Downloads and update errors screens, reader and player quick settings, "Tadami" mentions (`remove-tadami-residue`), and the rest of `remove-achievement-residue`.

## Approach
Inventory first, then tests that compare the app with it, then one part at a time so each step ships working. Mais and the Settings root are built from data models that can be tested without UI. Preference keys never change; only where options are shown. See `design.md`.
