# Proposal: Reorganize Settings

## Intent
Settings are hard to use: options are filed in unexpected places, screens are long, group screens add an extra tap, and names often do not say what an option does. Translation settings alone are spread over four places.

## Scope
- One Settings root with search and six titled sections that list the final screens directly. The four intermediate group screens (Leitura, Biblioteca & Dados, Conexões, Sistema) go away.
- Move each option to the screen where it is expected, following the map in `design.md`.
- Rewrite unclear names and descriptions in base and pt-BR.
- Make every option findable in Settings search.
- Guarantee that nothing becomes unreachable and every saved value is kept.
- Out of scope: removing options (any candidate needs the user's approval first), new features, the Mais root (`reorganize-more-tab`), and "Tadami" mentions, links and the deep-link scheme (`remove-tadami-residue`).

## Approach
Inventory every option and add a reachability test before moving anything, then migrate one section at a time so each step ships working. Preference keys never change; only where they are displayed.

Depends on `remove-achievement-residue` (removes the dead "Notificações de conquistas" switch), `unify-settings-tabs-aurora-style` (tab component, and the spec requirement this change modifies; archive it first) and `reorganize-more-tab`.
