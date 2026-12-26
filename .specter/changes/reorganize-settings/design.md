# Design: Settings Structure

## New root
A single screen with search on top:

- **Ler e assistir:** Mangá · Novel · Vídeo · Tradução e dicionário
- **Biblioteca:** Títulos e categorias · Atualização automática · Downloads · Sugestões "Para você"
- **Aparência:** Tema e fontes · Barra e tela Explorar · Telas de título · Cosméticos
- **Fontes e contas:** Fontes e extensões · Rastreadores
- **Dados:** Backup e nuvem · Armazenamento · Importar e exportar
- **App:** Idioma e geral · Privacidade e segurança · Avançado · Sobre

## Where each current group goes

### Leitura
- **Mangá (8 groups)** → Mangá, tabs Leitura (with display, volume keys, actions, E-Ink flash), Paginado, Tira longa, Desempenho. Gains the hardware bitmap limit and "reset per-series reader settings" from Avançado.
- **Novel (5 tabs)** → Novel, tabs Texto (with theme, text replacement, text selection), Navegação (with chapter cache), Acessibilidade e narração, Avançado. The Tradução tab and the dictionary (import, history) go to Tradução e dicionário.
- **Tradutor de IA** → Tradução e dicionário, with Google Translate, subtitle translation, title-card translation and the dictionary.
- **Vídeo (10 screens)** → Vídeo: Reprodução (with external player, PiP, skip intro), Gestos, Legendas e áudio, Aparência (controls layout, custom buttons), and "Avançado do player" (decoder, MPV files, scripts, torrents).

### Biblioteca & Dados
- **Categorias; Comportamento do capítulo/episódio** → Títulos e categorias, which also gains show anime/manga/novel (from Aparência), the default media type, swipe, immersive mode and counters.
- **Atualização global; Temporada** → Atualização automática, with the update pacing screen (today only in the Atualizações menu) and "refresh library covers" (from Avançado).
- **Downloads** → Downloads, with data saver and "invalidate download index" (from Avançado).
- **Sugestões do Para você (8 groups)** → same screen, basics first and the rest under "Ajuste fino".
- **Dados e armazenamento** → Backup e nuvem (backup, Google Drive) · Armazenamento (location, usage, caches) · Importar e exportar.

### Aparência
- **Tema; Fontes** → Tema e fontes, with the E-Ink profile.
- **Navegação; Tela inicial; greeting options** → Barra e tela Explorar.
- **Telas de título; Metadados** → Telas de título.
- **Interface do app; Tutorial** → Idioma e geral (language, dates, tablet mode, start screen, tips), with haptics, notifications and the introduction guide (from Avançado).
- **Cosméticos** → Cosméticos, without repeated headings or "Tesouraria" names.

### Conexões
- **Fontes & Navegar (5 groups)** → Fontes e extensões, with extension installer, updates, trust and plugin cache (from Avançado).
- **Rastreamento** → Rastreadores.

### Sistema
- **Segurança** → Privacidade e segurança, with per-extension incognito (from Avançado).
- **Avançado (3 tabs)** → Avançado, a single screen: network, background activity, databases, logs and debugging.
- **Sobre** → Sobre, content unchanged here. Its "Tadami" mentions and links belong to `remove-tadami-residue`.

## Decisions
- **Preference keys do not change**, so saved values, backups and cloud sync keep working. Only display code moves.
- **One home per option.** The tracking shortcut on title screens stays as the deliberate exception. Other screens may link to an option's home, but not repeat it.
- **Reachability is tested, not reviewed.** The test compares the inventory taken before the move with what the new root and search expose.
- **Move first, rewrite later.** Text changes come after the moves, so a missing option is not confused with a renamed one.

Rejected: keeping the group screens and only moving options, because the extra level was one of the complaints; and hiding rare options behind a global "advanced mode", because users would not know why an option is missing.
