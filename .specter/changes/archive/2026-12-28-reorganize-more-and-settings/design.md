# Design: Mais and Settings

## Mais

```
Mais
[ search: screens and settings ]
[ Histórico    ] [ Atualizações ]
[ Estatísticas ] [ Citações     ]
[ Somente baixados  ] [ Modo incógnito (i) ]
[ Configurações                > ]
```

- **Grid:** main tabs that are off the bar, plus Estatísticas and Citações. A tab on the bar leaves the grid; Explorar and Fontes join it when off.
- **Modes:** each tile is the switch. When on, it changes color and says so in text, so state never depends on color alone. The "i" has its own tap target. The tiles stack when the text does not fit.
- Debug builds show their two previews at the end.
- Tapping the Mais tab again still opens Configurações.

## Configurações
Six cards. A closed card summarizes its content.

- **Ler e assistir:** Mangá · Novel · Vídeo · Tradução e dicionário
- **Biblioteca:** Categorias · Conteúdo · Atualização automática · Downloads · Sugestões
- **Aparência:** Tema e fontes · Barra e tela Explorar · Telas de título · Cosméticos
- **Fontes e contas:** Fontes e extensões · Rastreadores
- **Dados:** Backup e nuvem · Armazenamento · Importar e exportar
- **App:** Idioma e geral · Privacidade e segurança · Avançado · Sobre e ajuda

Only one card is open at a time. It stays open, at the same scroll position, when returning from a screen. In tablet mode the cards are in the left pane and the chosen screen in the right one.

Inside the screens:
- **Mangá:** tabs Leitura, Paginado, Tira longa, Desempenho (with Economia de dados, which only affects manga).
- **Conteúdo:** how the Títulos tab opens and what it shows, and how chapter and episode lists behave. Not called "Títulos" to avoid confusion with the tab.
- **Novel:** tabs Texto, Navegação, Acessibilidade e narração, Avançado.
- **Vídeo:** Reprodução, Gestos, Legendas e áudio, Aparência, Avançado do player.
- **Sugestões:** "Para você" (main options), "Na página do título", and the rest under "Ajuste fino".

`inventory.md` is the source for where each option goes.

## Search
One search, opened from Mais and from Configurações. It finds screens (also outside Settings, such as Estatísticas) and every option, and opens the screen and tab that contain it. It does not search library titles.

## Look
- Reuse what exists: `AuroraBackground`, `AuroraSettingsCard` and `auroraCardStyle`, `AuroraTopBarIconButton`, `SettingsScaffold`, `TabbedScreenAurora`, `AuroraEntryDropdownMenu`, and `AuroraTheme` colors and fonts.
- New components only for the mode tile, the shortcut tile and the expandable card, built from those pieces.
- They must work in light, dark, pure black and E-Ink. In E-Ink, use borders instead of transparency, and no expand animation.
- The user approves the look from screenshots after groups 3 and 5.

## Decisions
- **Keep Configurações as its own screen.** Listing its sections inside Mais was rejected: it made Mais about three screens long and mixed daily use with adjustments.
- **Cards instead of an open list.** There are 22 final screens. The extra tap is offset by the search on Mais.
- **One home per option.** Exceptions: the tracking shortcut on title screens, and the quick settings and links inside the readers and the player.
- **Preference keys do not change**, so saved values, backups and cloud sync keep working.
- **Reachability is tested, not reviewed.** Tests compare the app with the inventory taken before the move.
- **Move first, rename later**, so a missing option is not confused with a renamed one.
- **Shared E-Ink refresh options get one home**, next to the E-Ink profile. Mangá and Novel show the same four values today.

## Incognito in the player
`PlayerViewModel` uses `shouldPauseHistory()` as its only incognito check. Today `saveEpisodeProgress` and `shouldTrack` also accept `|| hasTrackers`, and a cached `incognitoMode` treats library titles from an incognito extension differently from manga and novels.
