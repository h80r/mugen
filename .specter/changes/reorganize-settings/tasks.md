# Tasks

## 1. Inventory and safety net
- [ ] 1.1 Write `inventory.md` in this folder: every option, button and sub-screen in Settings, with its preference key, current place and new place. Do not start group 2 while any lacks a destination
- [ ] 1.2 Ask the user about anything that does not fit the map in `design.md`, and about any option that looks useless; remove nothing without approval
- [ ] 1.3 Add a reachability test: every inventoried option and sub-screen is found from the Settings root (extend `SettingsNavigationParityTest.kt`)
- [ ] 1.4 Add a search test: every inventoried option is indexed in `SettingsSearchScreen.kt`. AI translator, Cosméticos and the E-Ink profile have no entry of their own today

## 2. New root
- [ ] 2.1 Build the sectioned root with search, listing the current screens directly, and remove the intermediate group screens
- [ ] 2.2 Adapt the two-pane layout used in tablet mode (`SettingsScreen.kt`)
- [ ] 2.3 Update every link that opens a Settings screen from elsewhere in the app, including the tracking shortcut on title screens

## 3. Ler e assistir
- [ ] 3.1 Create Tradução e dicionário with the AI translator, Google Translate, subtitles, title cards and the dictionary with its import and history
- [ ] 3.2 Rearrange Mangá into its four tabs, with the two options from Avançado
- [ ] 3.3 Rearrange Novel into its four tabs
- [ ] 3.4 Rearrange Vídeo into its five parts, keeping the settings opened from inside the player working

## 4. Biblioteca
- [ ] 4.1 Create Títulos e categorias
- [ ] 4.2 Create Atualização automática, with pacing and cover refresh
- [ ] 4.3 Move data saver and index invalidation to Downloads
- [ ] 4.4 Split Sugestões "Para você" into basics and "Ajuste fino"

## 5. Aparência
- [ ] 5.1 Create Tema e fontes, with the E-Ink profile
- [ ] 5.2 Create Barra e tela Explorar, with the bar switches and greeting options
- [ ] 5.3 Create Telas de título, with the metadata source
- [ ] 5.4 Clean up Cosméticos

## 6. Fontes, Dados and App
- [ ] 6.1 Create Fontes e extensões, with the extension options from Avançado
- [ ] 6.2 Split Dados e armazenamento into its three screens
- [ ] 6.3 Create Idioma e geral and Privacidade e segurança
- [ ] 6.4 Reduce Avançado to a single screen with what remains

## 7. Names and descriptions
- [ ] 7.1 List the names and descriptions that do not explain the option, with a proposed text, and show the list to the user before applying it
- [ ] 7.2 Apply the approved texts in base and pt-BR

## 8. Verification
- [ ] 8.1 Walk through `inventory.md` on a device and open every item from its new place
- [ ] 8.2 Search for options from each section and confirm the result opens the right screen
- [ ] 8.3 Update from the previous version with customized values and restore an old backup; confirm the values are kept
- [ ] 8.4 Check phone and tablet mode in both orientations
