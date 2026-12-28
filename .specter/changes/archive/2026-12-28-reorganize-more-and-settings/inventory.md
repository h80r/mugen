# Inventory: Everything Reachable from Mais

Taken on 2026-12-27 from the code. Option names are shown as they appear in the app in pt-BR.
Rows marked `S###` were extracted by script from every `PreferenceItem` under `presentation/more/settings/screen`; rows with other letters come from reading screens built without that component.

**How to read it:** "New place" starts at a screen of the new structure (`Mangá`, `Conteúdo`, `Avançado`...). For Settings screens the full path is Mais > Configurações > card > screen.

## 1. Decisions (approved by the user on 2026-12-27)

1. **Economia de dados** (8 options) goes to Mangá. It only affects manga pages, read online or downloaded.
2. **Sugestões** in Conexões > Fontes (3 options) controls suggestions on title pages, so it joins the "Para você" options in a single screen called Sugestões.
3. **Importação de livros locais** (2 options) goes to Importar e exportar.
4. **Swipe actions and duplicate chapters/episodes** (8 options) go to Conteúdo, a new screen that also holds what the Títulos tab shows and how it opens.
5. **Atualização E-ink** (4 options) appears today in both Mangá and Novel and changes the same values. It gets one home next to Perfil E-ink, in Tema e fontes.
6. **Aproximar com pinça** appears in both Paginação and Tira longa with the same value. It is kept once, in Mangá > Leitura.
7. **Ritmo de atualização** opens today from the Atualizações menu only. Its home becomes Atualização automática and the menu entry goes away.
8. **Mostrar seções de anime, mangá e novel** goes to Conteúdo, although it also affects other screens.
9. **Modo WebView** and **Renderizador nativo aprimorado** go from Navegação to Avançado, inside Novel.

**Removed:** only "Notificações de conquistas", which does nothing. Repeated entries are dropped, but each option stays in one place.

## 2. Mais

| ID | Today | Opens | New place |
|---|---|---|---|
| M01 | Explorar (when off the bar) | `HomeHubScreen` | Mais grid when off the bar, otherwise the bar |
| M02 | Histórico (when off the bar, default) | `HistoriesTab` | Mais grid when off the bar, otherwise the bar |
| M03 | Atualizações (when off the bar, default) | `UpdatesTab` | Mais grid when off the bar, otherwise the bar |
| M04 | Fontes (when off the bar) | `BrowseTab` | Mais grid when off the bar, otherwise the bar |
| M05 | Configurações | `SettingsScreen` | Mais |
| M06 | Tapping the Mais tab again | `SettingsScreen` | Unchanged |
| M07 | Estatísticas | `StatsTab` | Mais grid |
| M08 | Erros de atualização | `LibraryUpdateErrorScreen` | Atualizações: icon with errors, otherwise three-dot menu |
| M09 | Downloads | `DownloadsTab` | Títulos: icon while queued, otherwise three-dot menu |
| M10 | Categorias | `CategoriesTab` | Configurações > Biblioteca > Categorias |
| M11 | Citações | `NovelQuotesLibraryScreen` | Mais grid |
| M12 | Somente baixados (switch) | - | Mais, mode tile |
| M13 | Modo incógnito (switch) | - | Mais, mode tile with "i" |
| M14 | App update preview (debug builds) | `DebugAppUpdatePreviewScreen` | End of Mais, debug builds |
| M15 | Updated changelog preview (debug builds) | `DebugUpdatedChangelogPreviewScreen` | End of Mais, debug builds |
| M16 | Ajuda | `HelpScreen` | Configurações > App > Sobre e ajuda |

## 3. Destinations opened from Mais

Their content does not change unless "New place" says so.

| ID | Screen | Contains | New place |
|---|---|---|---|
| D01 | Estatísticas > Geral | Activity streak; comparison with last month (chapters read, episodes watched, time in app) | Same screen |
| D02 | Estatísticas > Anime | Visão geral, Títulos, Episódios, Rastreadores (watch time, completed, downloaded, mean score...) | Same screen |
| D03 | Estatísticas > Mangá | Visão geral, Títulos, Capítulos, Rastreadores | Same screen |
| D04 | Estatísticas > Novel | Visão geral, Títulos, Capítulos, Rastreadores | Same screen |
| D05 | Categorias (Anime, Mangá, Novel tabs) | Add, rename, reorder, hide, "Ocultar de Explorar", delete | Categorias, same tabs |
| D06 | Citações | Search, sort by date or book, filter by book, open in the reader, edit note and color, copy, share as text or image, delete | Same screen |
| D07 | Histórico | Main tab; content out of scope | Same screen |
| D08 | Atualizações: header | Refresh current tab, refresh all, upcoming calendar | Same screen |
| D09 | Atualizações > three-dot > Configurações de tempo limite (Ritmo de atualização) | Pause between titles, per-source selection for Anime, Mangá and Novel, source search | Atualização automática > Ritmo |
| D10 | Explorar, Fontes | Main tabs; content out of scope | Same screens |
| D11 | Fila de downloads (Anime, Mangá, Novel) | Pause, resume, cancel, sort, open folder; content out of scope | Same screen, new entry point (M09) |
| D12 | Erros de atualização (Anime, Mangá, Novel) | Retry, select, invert, migrate, delete, open title, Cloudflare WebView; content out of scope | Same screen, new entry point (M08) |
| D13 | Ajuda | One link: GitHub Issues | Sobre e ajuda > Ajuda |

## 4. Settings navigation

| ID | Today | New place |
|---|---|---|
| N01 | Configurações root (5 items) and search | Six expandable cards; the same search also opens from the top of Mais |
| N02 | Leitura, Biblioteca & Dados, Conexões, Sistema (group screens) | Removed; the cards list the final screens |
| N03 | Leitura > Vídeo root (10 items) and its own search | Vídeo with five parts; covered by the main search |
| N04 | Tracking shortcut on title screens | Kept; opens Rastreadores |
| N05 | Onboarding link to Dados e armazenamento | Opens Armazenamento, or Backup e nuvem when restoring |
| N06 | AI translator links inside the novel reader | Kept |

## 5. Options in Settings

"Key" is the stored preference key, which does not change. Empty means a button, a dialog, information, or an option stored under several keys.

### Leitura > Mangá (63)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S353 |  | Modo de leitura padrão | `pref_default_reading_mode_key` | Mangá > Leitura |
| S354 |  | Modo Webtoon automático | `reader_use_auto_webtoon` | Mangá > Leitura |
| S355 |  | Velocidade da animação do toque duplo | `pref_double_tap_anim_speed` | Mangá > Leitura |
| S356 |  | Mostrar o modo de leitura | `pref_show_reading_mode` | Mangá > Leitura |
| S357 |  | Mostrar a sobreposição das zonas de toque | `reader_navigation_overlay_on_start` | Mangá > Leitura |
| S358 |  | Animar as transições de página | `pref_enable_transitions_key` | Mangá > Leitura |
| S359 | Visualização | Orientação padrão | `pref_default_orientation_type_key` | Mangá > Leitura |
| S360 | Visualização | Cor de fundo | `pref_reader_theme_key` | Mangá > Leitura |
| S361 | Visualização | Tela cheia | `fullscreen` | Mangá > Leitura |
| S362 | Visualização | Mostrar conteúdo na área de recorte da tela | `cutout_short` | Mangá > Leitura |
| S363 | Visualização | Manter a tela ligada | `pref_keep_screen_on_key` | Mangá > Leitura |
| S364 | Visualização | Mostrar o número da página | `pref_show_page_number_key` | Mangá > Leitura |
| S365 | Leitura | Pular os capítulos marcados como lidos | `skip_read` | Mangá > Leitura |
| S366 | Leitura | Pular os capítulos filtrados | `skip_filtered` | Mangá > Leitura |
| S367 | Leitura | Pular capítulos duplicados | `skip_dupe` | Mangá > Leitura |
| S368 | Leitura | Sempre mostrar a transição entre capítulos | `always_show_chapter_transition` | Mangá > Leitura |
| S369 | Leitura | Comemorar ao terminar uma série | `show_reader_finale_card` | Mangá > Leitura |
| S370 | Leitura | Preservar a posição de leitura nos capítulos lidos | `pref_preserve_reading_position` | Mangá > Leitura |
| S371 | Desempenho e cache | Pré-carregar páginas antes da atual | `pref_reader_preload_pages_before` | Mangá > Desempenho |
| S372 | Desempenho e cache | Pré-carregar páginas após a atual | `pref_reader_preload_pages_after` | Mangá > Desempenho |
| S373 | Desempenho e cache | Pré-carregar próximo capítulo | `pref_reader_preload_next_chapter` | Mangá > Desempenho |
| S374 | Desempenho e cache | Pré-carregamento adaptativo | `pref_adaptive_preload` | Mangá > Desempenho |
| S375 | Desempenho e cache | Tamanho do cache de imagens | `pref_reader_image_cache_size_mb` | Mangá > Desempenho |
| S376 | Desempenho e cache | Blocos de hardware na GPU (HARDWARE) | `pref_reader_hardware_tiles` | Mangá > Desempenho |
| S377 | Desempenho e cache | Economia de memória de 8 bits (RGB_565 para P&B) | `pref_reader_rgb565_tiles` | Mangá > Desempenho |
| S378 | Desempenho e cache | Pausar shaders pesados durante a rolagem rápida | `pref_reader_pause_shaders_on_fling` | Mangá > Desempenho |
| S379 | Desempenho e cache | Threads do decodificador de blocos | `pref_reader_decoder_threads` | Mangá > Desempenho |
| S380 | Paginação | Zonas de toque | `reader_navigation_mode_pager` | Mangá > Paginado |
| S381 | Paginação | Layout das zonas de toque |  | Mangá > Paginado |
| S382 | Paginação | Inverter as zonas de toque | `reader_tapping_inverted` | Mangá > Paginado |
| S383 | Paginação | Tipo de escala | `pref_image_scale_type_key` | Mangá > Paginado |
| S384 | Paginação | Posição inicial do zoom | `pref_zoom_start_key` | Mangá > Paginado |
| S385 | Paginação | Aparar as bordas | `crop_borders` | Mangá > Paginado |
| S386 | Paginação | Aproximar com pinça (dois dedos) | `reader_enable_pinch_to_zoom` | Mangá > Leitura |
| S387 | Paginação | Dar zoom automaticamente em imagens largas | `landscape_zoom` | Mangá > Paginado |
| S388 | Paginação | Navegar imagens longas | `navigate_pan` | Mangá > Paginado |
| S389 | Paginação | Dividir as páginas longas | `pref_dual_page_split` | Mangá > Paginado |
| S390 | Paginação | Inverter a posição das páginas divididas | `pref_dual_page_invert` | Mangá > Paginado |
| S391 | Paginação | Rotacionar páginas largas para caber | `pref_dual_page_rotate` | Mangá > Paginado |
| S392 | Paginação | Inverter a orientação das páginas largas rotacionadas | `pref_dual_page_rotate_invert` | Mangá > Paginado |
| S393 | Tira longa | Zonas de toque | `reader_navigation_mode_webtoon` | Mangá > Tira longa |
| S394 | Tira longa | Layout das zonas de toque |  | Mangá > Tira longa |
| S395 | Tira longa | Inverter as zonas de toque | `reader_tapping_inverted_webtoon` | Mangá > Tira longa |
| S396 | Tira longa | Margem lateral | `webtoon_side_padding` | Mangá > Tira longa |
| S397 | Tira longa | Sensibilidade para ocultar o menu na rolagem | `reader_hide_threshold` | Mangá > Tira longa |
| S398 | Tira longa | Aparar as bordas | `crop_borders_webtoon` | Mangá > Tira longa |
| S399 | Tira longa | Ajuste inteligente de Webtoon | `webtoon_smart_fit` | Mangá > Tira longa |
| S400 | Tira longa | Aproximar com pinça (dois dedos) | `reader_enable_pinch_to_zoom` | — (duplicate of the same key, kept once in Mangá > Leitura) |
| S401 | Tira longa | Dividir as páginas longas | `pref_dual_page_split_webtoon` | Mangá > Tira longa |
| S402 | Tira longa | Inverter a posição das páginas divididas | `pref_dual_page_invert_webtoon` | Mangá > Tira longa |
| S403 | Tira longa | Rotacionar páginas largas para caber | `pref_dual_page_rotate_webtoon` | Mangá > Tira longa |
| S404 | Tira longa | Inverter a orientação das páginas largas rotacionadas | `pref_dual_page_rotate_invert_webtoon` | Mangá > Tira longa |
| S405 | Tira longa | Toque duplo para dar zoom | `pref_enable_double_tap_zoom_webtoon` | Mangá > Tira longa |
| S406 | Tira longa | Desativar redução de zoom | `webtoon_disable_zoom_out` | Mangá > Tira longa |
| S407 | Navegação | Botões de volume | `reader_volume_keys` | Mangá > Leitura |
| S408 | Navegação | Inverter os botões de volume | `reader_volume_keys_inverted` | Mangá > Leitura |
| S409 | Navegação | Posição do painel de navegação | `reader_bottom_bar_position` | Mangá > Leitura |
| S410 | Ações | Mostrar as ações no toque longo | `reader_long_tap` | Mangá > Leitura |
| S411 | Ações | Salvar as páginas em pastas separadas | `create_folder_per_manga` | Mangá > Leitura |
| S412 | Atualização E-ink | Flash ao mudar de página | `pref_reader_flash` | Tema e fontes > Perfil E-ink |
| S413 | Atualização E-ink | Duração do flash | `pref_reader_flash_duration` | Tema e fontes > Perfil E-ink |
| S414 | Atualização E-ink | Flash a cada | `pref_reader_flash_interval` | Tema e fontes > Perfil E-ink |
| S415 | Atualização E-ink | Flash com | `pref_reader_flash_mode` | Tema e fontes > Perfil E-ink |

### Leitura > Novel > Texto (35)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S242 | Exibição | Escala tipográfica | `novel_reader_typography_preset` | Novel > Texto |
| S243 | Exibição | Tamanho da fonte | `novel_reader_font_size` | Novel > Texto |
| S244 | Exibição | Altura da linha | `novel_reader_typography_preset` | Novel > Texto |
| S245 | Exibição | Margens | `novel_reader_typography_preset` | Novel > Texto |
| S246 | Exibição | Alinhamento do texto | `novel_reader_text_align` | Novel > Texto |
| S247 | Exibição | Espaçamento entre parágrafos | `novel_reader_typography_preset` | Novel > Texto |
| S248 | Exibição | Forçar recuo na primeira linha dos parágrafos | `novel_reader_force_paragraph_indent` | Novel > Texto |
| S249 | Exibição | Hifenização de palavras | `novel_reader_hyphenation_enabled` | Novel > Texto |
| S250 | Exibição | Texto em negrito | `novel_reader_force_bold_text` | Novel > Texto |
| S251 | Exibição | Texto em itálico | `novel_reader_force_italic_text` | Novel > Texto |
| S252 | Exibição | Sombra do texto | `novel_reader_text_shadow` | Novel > Texto |
| S253 | Exibição | Cor da sombra do texto | `novel_reader_text_shadow_color` | Novel > Texto |
| S254 | Exibição | Raio de desfoque da sombra | `novel_reader_text_shadow_blur` | Novel > Texto |
| S255 | Exibição | Deslocamento X da sombra | `novel_reader_text_shadow_x` | Novel > Texto |
| S256 | Exibição | Deslocamento Y da sombra | `novel_reader_text_shadow_y` | Novel > Texto |
| S257 | Exibição | Preservar alinhamento de texto da fonte no leitor nativo | `novel_reader_preserve_source_text_align_in_native` | Novel > Texto |
| S258 | Exibição | Disponibilidade das configurações |  | Novel > Texto |
| S259 | Exibição | Família da fonte |  | Novel > Texto |
| S260 | Exibição | Substituição de texto |  | Novel > Texto |
| S267 | Tema | Modo de aparência | `novel_reader_appearance_mode` | Novel > Texto |
| S268 | Tema | Tema | `novel_reader_theme` | Novel > Texto |
| S269 | Tema | Textura do plano de fundo | `novel_reader_background_texture` | Novel > Texto |
| S270 | Tema | Gradiente de borda OLED | `novel_reader_oled_edge_gradient` | Novel > Texto |
| S271 | Tema | Intensidade da textura (Nativo-Rico) | `novel_reader_native_texture_strength_percent` | Novel > Texto |
| S272 | Tema | Aplica-se apenas ao Nativo-Rico. 50% = aparência atual |  | Novel > Texto |
| S273 | Tema | Predefinições de tema |  | Novel > Texto |
| S274 | Tema | Cor de fundo | `novel_reader_bg_color` | Novel > Texto |
| S275 | Tema | Cor do texto | `novel_reader_text_color` | Novel > Texto |
| S276 | Tema | Salvar tema personalizado | `novel_reader_custom_themes` | Novel > Texto |
| S277 | Tema | Excluir tema personalizado | `novel_reader_custom_themes` | Novel > Texto |
| S278 | Tema | Tema |  | Novel > Texto |
| S279 | Tema | Predefinições de plano de fundo |  | Novel > Texto |
| S280 | Tema | Textura do plano de fundo |  | Novel > Texto |
| S281 | Tema | Sombra na borda da página | `novel_reader_page_edge_shadow` | Novel > Texto |
| S282 | Tema | Intensidade da sombra da borda | `novel_reader_page_edge_shadow_alpha` | Novel > Texto |

### Leitura > Novel > Tradução (16)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S261 | Tradução por IA | Ativar tradutor de IA | `novel_reader_gemini_enabled` | Tradução e dicionário > Tradutor de IA |
| S262 | Tradução por IA | Tradutor de IA |  | Tradução e dicionário > Tradutor de IA (now the only way in from Configurações; the separate entry is removed) |
| S263 | Google Tradutor | Ativar Google Tradutor | `novel_reader_google_translation_enabled` | Tradução e dicionário > Google Tradutor |
| S264 | Google Tradutor | Idioma de origem | `novel_reader_google_translation_source_lang` | Tradução e dicionário > Google Tradutor |
| S265 | Google Tradutor | Idioma alvo | `novel_reader_google_translation_target_lang` | Tradução e dicionário > Google Tradutor |
| S266 | Google Tradutor | Traduzir automaticamente ao carregar o capítulo | `novel_reader_google_translation_auto_start` | Tradução e dicionário > Google Tradutor |
| S337 | Dicionário | Consulta de dicionário | `novel_reader_dictionary_enabled` | Tradução e dicionário > Dicionário |
| S338 | Dicionário | Fonte do dicionário | `novel_reader_dictionary_source` | Tradução e dicionário > Dicionário |
| S339 | Dicionário | Idioma alvo do dicionário | `novel_reader_dictionary_target_language` | Tradução e dicionário > Dicionário |
| S340 | Dicionário | Importar dicionário StarDict |  | Tradução e dicionário > Dicionário |
| S341 | Dicionário | _Info:_ Nenhum dicionário importado ainda |  | Tradução e dicionário > Dicionário |
| S342 | Dicionário | Dicionário importado (one per dictionary: on/off, remove) | `novel_reader_dictionary_disabled_offline_ids` | Tradução e dicionário > Dicionário |
| S343 | Dicionário | Histórico do dicionário no leitor | `novel_reader_dictionary_quick_access` | Tradução e dicionário > Dicionário |
| S344 | Dicionário | Histórico do dicionário |  | Tradução e dicionário > Dicionário |
| S345 | Dicionário | Exportar histórico de consultas |  | Tradução e dicionário > Dicionário |
| S346 | Dicionário | Importar histórico de consultas |  | Tradução e dicionário > Dicionário |

### Leitura > Novel > Navegação (35)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S283 |  | Rolar com botões de volume | `novel_reader_volume_buttons` | Novel > Navegação |
| S284 |  | Barra de progresso vertical | `novel_reader_vertical_seekbar` | Novel > Navegação |
| S285 |  | Gestos de deslizar | `novel_reader_swipe_gestures` | Novel > Navegação |
| S286 |  | Deslizar para cima para o próximo capítulo | `novel_reader_swipe_to_next_chapter` | Novel > Navegação |
| S287 |  | Deslizar para baixo para o capítulo anterior | `novel_reader_swipe_to_prev_chapter` | Novel > Navegação |
| S288 |  | Tocar nas bordas para navegar | `novel_reader_tap_to_scroll` | Novel > Navegação |
| S289 |  | Zonas de toque personalizadas | `novel_reader_custom_tap_zones` | Novel > Navegação |
| S290 |  | Layout das zonas de toque |  | Novel > Navegação |
| S291 |  | Modo página | `novel_reader_page_mode` | Novel > Navegação |
| S292 |  | Mostrar título do capítulo | `novel_reader_show_page_chapter_title` | Novel > Navegação |
| S293 |  | Paisagem em duas páginas | `novel_reader_two_page_landscape` | Novel > Navegação |
| S294 |  | Reservar espaço para o recorte da câmera | `novel_reader_spread_cutout_guard` | Novel > Navegação |
| S295 |  | Estilo de transição de página | `novel_reader_page_transition_style` | Novel > Navegação |
| S296 |  | Velocidade da animação de virar página | `novel_reader_book_flip_animation_speed` | Novel > Navegação |
| S297 |  | Velocidade da virada de página | `novel_reader_page_turn_speed` | Novel > Navegação |
| S298 |  | Ajuste da virada de página |  | Novel > Navegação |
| S299 |  | Velocidade da virada de página | `novel_reader_page_turn_speed` | Novel > Navegação |
| S300 |  | Intensidade da virada | `novel_reader_page_turn_intensity` | Novel > Navegação |
| S301 |  | Intensidade da sombra | `novel_reader_page_turn_shadow_intensity` | Novel > Navegação |
| S302 |  | Zona de ativação | `novel_reader_page_turn_activation_zone` | Novel > Navegação |
| S303 |  | Modo WebView | `novel_reader_prefer_webview_renderer` | Novel > Avançado |
| S304 |  | Renderizador nativo aprimorado | `novel_reader_rich_native_renderer_experimental` | Novel > Avançado |
| S305 |  | Comportamento ao fim do capítulo na rolagem automática | `novel_reader_auto_scroll_chapter_end_behavior` | Novel > Navegação |
| S306 |  | Ajustar atraso com base no comprimento do texto da página | `novel_reader_auto_scroll_adaptive_delay` | Novel > Navegação |
| S307 |  | Pausa ao fim do capítulo | `novel_reader_auto_scroll_end_pause_ms` | Novel > Navegação |
| S308 |  | Velocidade da rolagem automática | `novel_reader_auto_scroll_interval` | Novel > Navegação |
| S309 |  | Deslocamento da rolagem automática (px) | `novel_reader_auto_scroll_offset` | Novel > Navegação |
| S310 |  | Pré-carregar próximo capítulo | `novel_reader_prefetch_next_chapter` | Novel > Navegação |
| S311 |  | Transição de capítulo contínua (experimental) | `novel_reader_seamless_chapter_transition` | Novel > Navegação |
| S312 |  | Cachear capítulos lidos | `novel_reader_cache_read_chapters` | Novel > Navegação |
| S313 |  | Mostrar títulos de capítulo no modo livro | `novel_reader_book_mode_show_chapter_headings` | Novel > Navegação |
| S314 |  | Preparar capítulos com antecedência | `novel_reader_book_mode_prepare_ahead` | Novel > Navegação |
| S315 | Navegação | Cache de capítulos ilimitado | `novel_reader_cache_read_chapters_unlimited` | Novel > Navegação |
| S316 | Navegação | Uso do cache de capítulos |  | Novel > Navegação |
| S317 | Navegação | Limpar cache de capítulos |  | Novel > Navegação |

### Leitura > Novel > Acessibilidade & TTS (19)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S318 | Acessibilidade | Modo tela cheia | `novel_reader_fullscreen` | Novel > Acessibilidade e narração |
| S319 | Acessibilidade | Manter tela ligada | `novel_reader_keep_screen_on` | Novel > Acessibilidade e narração |
| S320 | Acessibilidade | Mostrar progresso de leitura | `novel_reader_show_scroll_percentage` | Novel > Acessibilidade e narração |
| S321 | Acessibilidade | Mostrar bateria e hora | `novel_reader_show_battery_time` | Novel > Acessibilidade e narração |
| S322 | Acessibilidade | Mostrar bloco de informações estilo Kindle | `novel_reader_show_kindle_info_block` | Novel > Acessibilidade e narração |
| S323 | Acessibilidade | Mostrar tempo até o fim do capítulo | `novel_reader_show_time_to_end` | Novel > Acessibilidade e narração |
| S324 | Acessibilidade | Mostrar contador de palavras | `novel_reader_show_word_count` | Novel > Acessibilidade e narração |
| S325 | Acessibilidade | Leitura biônica | `novel_reader_bionic_reading` | Novel > Acessibilidade e narração |
| S326 | Narração de texto | Ativar narração de texto | `novel_reader_tts_enabled` | Novel > Acessibilidade e narração |
| S327 | Narração de texto | Velocidade da fala | `novel_reader_tts_speech_rate` | Novel > Acessibilidade e narração |
| S328 | Narração de texto | Tom | `novel_reader_tts_pitch` | Novel > Acessibilidade e narração |
| S329 | Narração de texto | Modo de destaque de palavras | `novel_reader_tts_highlight_mode` | Novel > Acessibilidade e narração |
| S330 | Narração de texto | Destacar palavras faladas | `novel_reader_tts_word_highlight_enabled` | Novel > Acessibilidade e narração |
| S331 | Narração de texto | Avançar automaticamente para o próximo capítulo | `novel_reader_tts_auto_advance_chapter` | Novel > Acessibilidade e narração |
| S332 | Narração de texto | Acompanhar posição falada | `novel_reader_tts_follow_along` | Novel > Acessibilidade e narração |
| S333 | Narração de texto | Pausar na navegação manual | `novel_reader_tts_pause_on_manual_navigation` | Novel > Acessibilidade e narração |
| S334 | Narração de texto | Manter tela ligada durante a reprodução | `novel_reader_tts_keep_screen_on_during_playback` | Novel > Acessibilidade e narração |
| S335 | Narração de texto | Preferir texto traduzido | `novel_reader_tts_prefer_translated_text` | Novel > Acessibilidade e narração |
| S336 | Narração de texto | Ler título do capítulo primeiro | `novel_reader_tts_read_chapter_title` | Novel > Acessibilidade e narração |

### Leitura > Novel > Avançado (6)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S347 |  | Seleção de texto |  | Novel > Texto |
| S348 |  | Ativar seleção de texto | `novel_reader_text_selection_enabled` | Novel > Texto |
| S349 |  | Ativar tradução de texto selecionado | `novel_reader_selected_text_translation_enabled` | Tradução e dicionário > Texto selecionado |
| S350 |  | Idioma alvo | `novel_reader_selected_text_translation_target_language` | Tradução e dicionário > Texto selecionado |
| S351 |  | CSS personalizado | `novel_reader_custom_css` | Novel > Avançado |
| S352 |  | JavaScript personalizado | `novel_reader_custom_js` | Novel > Avançado |
| E01 | Atualização E-ink | Flash ao mudar de página | `pref_reader_flash` | — (duplicate of the same key in Mangá, kept once in Tema e fontes > Perfil E-ink) |
| E02 | Atualização E-ink | Duração do flash | `pref_reader_flash_duration` | — (duplicate of the same key in Mangá, kept once in Tema e fontes > Perfil E-ink) |
| E03 | Atualização E-ink | Flash a cada | `pref_reader_flash_interval` | — (duplicate of the same key in Mangá, kept once in Tema e fontes > Perfil E-ink) |
| E04 | Atualização E-ink | Flash com | `pref_reader_flash_mode` | — (duplicate of the same key in Mangá, kept once in Tema e fontes > Perfil E-ink) |

### Leitura > Vídeo > Avançado (3)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S457 |  | Use arquivos MPV do usuário | `mpv_scripts` | Vídeo > Avançado do player |
| S458 |  | Editar o arquivo de configuração do MPV para obter mais configurações do reprodutor | `pref_mpv_conf` | Vídeo > Avançado do player |
| S459 |  | Edite o arquivo de entrada MPV para configuração de mapeamento de teclado | `pref_mpv_input` | Vídeo > Avançado do player |

### Leitura > Vídeo > Áudio (5)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S460 |  | Preferência de linguagens | `pref_audio_lang` | Vídeo > Legendas e áudio |
| S461 |  | Habilitar correção de tom do áudio | `pref_audio_pitch_correction` | Vídeo > Legendas e áudio |
| S462 |  | Normalização dinâmica de áudio | `pref_audio_normalization` | Vídeo > Legendas e áudio |
| S463 |  | Canais de áudio | `pref_audio_config` | Vídeo > Legendas e áudio |
| S464 |  | Limite do boost de volume | `pref_audio_volume_boost_cap` | Vídeo > Legendas e áudio |

### Leitura > Vídeo > Decodificador (9)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S465 | Predefinição do decodificador | Predefinição do decodificador | `pref_decoder_preset` | Vídeo > Avançado do player |
| S466 | Decodificação principal & renderizador | Tentar decodificação por hardware | `pref_try_hwdec` | Vídeo > Avançado do player |
| S467 | Decodificação principal & renderizador | Ativar gpu-next | `pref_gpu_next` | Vídeo > Avançado do player |
| S468 | Decodificação principal & renderizador | Debandar | `pref_video_debanding` | Vídeo > Avançado do player |
| S469 | Decodificação principal & renderizador | Use o formato de pixel YUV420P | `use_yuv420p` | Vídeo > Avançado do player |
| S470 | Melhorias & exibição | Predefinição de shader Anime4K | `pref_anime4k_shader_preset` | Vídeo > Avançado do player |
| S471 | Melhorias & exibição | Interpolação de movimento | `pref_motion_interpolation_mode` | Vídeo > Avançado do player |
| S472 | Melhorias & exibição | Mapeamento de tons HDR | `pref_hdr_tone_mapping_mode` | Vídeo > Avançado do player |
| S473 | Melhorias & exibição | Igualar a taxa de atualização da tela | `pref_match_display_refresh_rate` | Vídeo > Avançado do player |

### Leitura > Vídeo > Gestos (17)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S474 | Sliders | Ativar Gestos de Volume e Brilho | `pref_gesture_volume_brightness` | Vídeo > Gestos |
| S475 | Sliders | Trocar slider de volume e brilho | `pref_swap_volume_and_brightness` | Vídeo > Gestos |
| S476 | Busca | Ativar Gesto de Busca Horizontal | `pref_gesture_horizontal_seek` | Vídeo > Gestos |
| S477 | Busca | Mostrar barra de busca enquanto buscando | `pref_show_seekbar` | Vídeo > Gestos |
| S478 | Busca | Duração padrão do pulo de abertura |  | Vídeo > Reprodução |
| S479 | Busca | Tamanho do toque duas vezes para pular | `pref_skip_length_preference` | Vídeo > Gestos |
| S480 | Busca | Ativar busca precisa | `pref_player_smooth_seek` | Vídeo > Gestos |
| S481 | Toque duplo | Toque duplo (esquerda) | `pref_left_double_tap` | Vídeo > Gestos |
| S482 | Toque duplo | Toque duplo (centro) | `pref_center_double_tap` | Vídeo > Gestos |
| S483 | Toque duplo | Toque duplo (direita) | `pref_right_double_tap` | Vídeo > Gestos |
| S484 | Toque duplo | _Info:_ Quando um gesto de toque é colocado para Customizado, ele pode ser vin… |  | Vídeo > Gestos |
| S485 | Controles de mídia | Anterior | `pref_media_previous` | Vídeo > Gestos |
| S486 | Controles de mídia | Play/Pause | `pref_media_playpause` | Vídeo > Gestos |
| S487 | Controles de mídia | Próximo | `pref_media_next` | Vídeo > Gestos |
| S488 | Controles de mídia | _Info:_ Quando o controle de mídia é colocado para Customizado, ele pode ser v… |  | Vídeo > Gestos |
| S489 | Toque longo | Ação de toque longo | `pref_long_press_gesture` | Vídeo > Gestos |
| S490 | Toque longo | Redefinir a velocidade ao soltar o gesto | `pref_speed_gesture_reset_on_release` | Vídeo > Gestos |

### Leitura > Vídeo > Player interno (34)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S491 |  | Em que ponto marcar o episódio como visto | `pref_progress_preference` | Vídeo > Reprodução |
| S492 |  | Lembrar a posição de reprodução nos episódios vistos | `pref_preserve_watching_position` | Vídeo > Reprodução |
| S493 |  | Orientação | `pref_default_player_orientation_type_key` | Vídeo > Reprodução |
| S494 | Controles | Permitir gestos em painéis | `pref_allow_gestures_in_panels` | Vídeo > Gestos |
| S495 | Controles | Sempre perguntar a qualidade do vídeo ao clicar no episódio | `pref_always_ask_on_episode_click` | Vídeo > Reprodução |
| S496 | Controles | Mostrar circulo de carregamento | `pref_show_loading` | Vídeo > Aparência |
| S497 | Controles | Mostrar indicador de capítulo atual | `pref_show_current_chapter` | Vídeo > Aparência |
| S498 | Controles | Lembrar e mudar para o último brilho usado | `pref_remember_brightness` | Vídeo > Reprodução |
| S499 | Controles | Lembrar e mudar para o último volume usado | `pref_remember_volume` | Vídeo > Reprodução |
| S500 | Hosters | Exibir hosts com falha | `pref_show_failed_hosters` | Vídeo > Reprodução |
| S501 | Hosters | Exibir hosters vazios | `pref_show_empty_hosters` | Vídeo > Reprodução |
| S502 | Hosters | Filtro de fonte | `pref_hoster_source_filter` | Vídeo > Reprodução |
| S503 | Visualização | Mostrar conteúdo no recorte de exibição | `player_fullscreen` | Vídeo > Aparência |
| S504 | Visualização | Ocultar os controles de reprodução ao abrir o player | `player_hide_controls` | Vídeo > Aparência |
| S505 | Visualização | Mostrar volume como uma porcentagem | `pref_display_vol_as_per` | Vídeo > Aparência |
| S506 | Visualização | Mostrar barra de status do sistema com controles | `pref_show_system_status_bar` | Vídeo > Aparência |
| S507 | Visualização | Reduzir animações do Player | `pref_reduce_motion` | Vídeo > Aparência |
| S508 | Visualização | Esconder o tempo dos controles do Player | `pref_player_time_to_disappear` | Vídeo > Aparência |
| S509 | Visualização | Opacidade do painel | `pref_panel_opacity` | Vídeo > Aparência |
| S510 | Elementos opcionais | Mostrar botões personalizados | `pref_show_custom_buttons` | Vídeo > Aparência |
| S511 | Layout | Editar layout do player |  | — (duplicate, removed; same screen as Vídeo > Aparência > Layout do player) |
| S512 | Pular introdução | Ativar pular introdução | `pref_enable_skip_intro` | Vídeo > Reprodução |
| S513 | Pular introdução | Ativar pulo automático | `pref_enable_auto_skip_ani_skip` | Vídeo > Reprodução |
| S514 | Pular introdução | Ativar estilo Netflix | `pref_enable_netflixStyle_aniskip` | Vídeo > Reprodução |
| S515 | Pular introdução | Tempo limite do botão | `pref_waiting_time_aniskip` | Vídeo > Reprodução |
| S516 | Pular introdução | Habilitar o AniSkip | `pref_enable_ani_skip` | Vídeo > Reprodução |
| S517 | Pular introdução | Desative o AniSkip se o vídeo já contiver capítulos | `pref_disabled_ani_skip_chapters` | Vídeo > Reprodução |
| S518 | Pular introdução | _Info:_ Configurações do AniSkip |  | Vídeo > Reprodução |
| S519 | Picture-in-Picture (PiP) | Ativar o uso do modo PiP | `pref_enable_pip` | Vídeo > Reprodução |
| S520 | Picture-in-Picture (PiP) | Mostrar toasts de episódios ao alternar episódios no modo PiP | `pref_pip_episode_toasts` | Vídeo > Reprodução |
| S521 | Picture-in-Picture (PiP) | Mude automaticamente para o modo PiP ao sair do reprodutor | `pref_pip_on_exit` | Vídeo > Reprodução |
| S522 | Picture-in-Picture (PiP) | Substitui a opção Pular 10 segundos pelo episódio anterior | `pip_replace_with_previous` | Vídeo > Reprodução |
| S523 | Player externo | Sempre usar player externo | `pref_always_use_external_player` | Vídeo > Reprodução |
| S524 | Player externo | Preferência do player externo | `external_player_preference` | Vídeo > Reprodução |

### Leitura > Vídeo > Legendas (19)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S525 |  | Tradução de legendas | `pref_subtitle_translation_enabled` | Tradução e dicionário > Legendas |
| S526 |  | Provedor de tradução | `pref_subtitle_translation_provider` | Tradução e dicionário > Legendas |
| S527 |  | _Info:_ IA: usa o provedor de tradução de IA de Novel e suas configurações de … |  | Tradução e dicionário > Legendas |
| S528 |  | _Info:_ Google: configuração mais rápida. Usa o tradutor não oficial do Google… |  | Tradução e dicionário > Legendas |
| S529 |  | Idioma de origem | `pref_subtitle_translation_source_lang` | Tradução e dicionário > Legendas |
| S530 |  | Idioma alvo | `pref_subtitle_translation_target_lang` | Tradução e dicionário > Legendas |
| S531 |  | Permitir tradução de legendas por IA | `pref_subtitle_translation_allow_ai` | Tradução e dicionário > Legendas |
| S532 |  | Cachear legendas traduzidas | `pref_subtitle_translation_cache_enabled` | Tradução e dicionário > Legendas |
| S533 | Aparência & predefinições | Aparência & predefinições |  | Vídeo > Legendas e áudio |
| S534 | Aparência & predefinições | Tamanho da fonte | `pref_subtitles_font_size` | Vídeo > Legendas e áudio |
| S535 | Aparência & predefinições | Estilo da borda | `pref_border_style_subtitles` | Vídeo > Legendas e áudio |
| S536 | Aparência & predefinições | Texto em negrito | `pref_bold_subtitles` | Vídeo > Legendas e áudio |
| S537 | Aparência & predefinições | Texto em itálico | `pref_italic_subtitles` | Vídeo > Legendas e áudio |
| S538 | Aparência & predefinições | Posição | `pref_sub_pos` | Vídeo > Legendas e áudio |
| S539 | Aparência & predefinições | Sobrescrever legendas ASS/SSA | `pref_override_subtitles_ass` | Vídeo > Legendas e áudio |
| S540 | Seleção de faixas | Preferência de linguagens | `pref_subtitle_lang` | Vídeo > Legendas e áudio |
| S541 | Seleção de faixas | Preferir correspondência exata de legenda | `pref_subtitle_exact_match` | Vídeo > Legendas e áudio |
| S542 | Seleção de faixas | Whitelist | `pref_subtitle_whitelist` | Vídeo > Legendas e áudio |
| S543 | Seleção de faixas | Blacklist | `pref_subtitle_blacklist` | Vídeo > Legendas e áudio |

### Leitura > Vídeo > Torrents (6)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S544 |  | Ativar TorrServer | `pref_torrserver_enable` | Vídeo > Avançado do player |
| S545 |  | Porta do TorrServer | `pref_torrserver_port` | Vídeo > Avançado do player |
| S546 |  | Trackers | `pref_torrserver_trackers` | Vídeo > Avançado do player |
| S547 |  | Redefinir trackers | `pref_torrserver_trackers` | Vídeo > Avançado do player |
| S548 |  | Modo de proxy | `pref_torrserver_proxymode` | Vídeo > Avançado do player |
| S549 |  | URL do proxy | `pref_torrserver_proxyurl` | Vídeo > Avançado do player |

### Leitura > Vídeo > Layout (2)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S550 | Layout | Retrato |  | Vídeo > Aparência > Layout do player |
| S551 | Layout | Paisagem |  | Vídeo > Aparência > Layout do player |

### Leitura > Vídeo > Layout > Retrato/Paisagem (2)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S552 | Layout atual | Layout atual | `pref_player_layout_config` | Vídeo > Aparência > Layout do player |
| S553 | Posições dos controles | Posição de cada controle (one per slot) |  | Vídeo > Aparência > Layout do player |

### Biblioteca & Dados > Biblioteca (38)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S204 |  | Tipo ao abrir Títulos | `library_start_media_type` | Conteúdo > Abertura |
| S205 | Categorias | Editar categorias de animes |  | — (duplicate, removed; same screen as Categorias) |
| S206 | Categorias | Categoria de anime padrão | `default_anime_category` | Categorias > Opções |
| S207 | Categorias | Editar categorias de novel |  | — (duplicate, removed; same screen as Categorias) |
| S208 | Categorias | Categoria de novel padrão | `default_novel_category` | Categorias > Opções |
| S209 | Categorias | Editar categorias de mangás |  | — (duplicate, removed; same screen as Categorias) |
| S210 | Categorias | Categoria de mangá padrão | `default_category` | Categorias > Opções |
| S211 | Categorias | Configurações por categoria para ordenação | `categorized_display` | Categorias > Opções |
| S212 | Categorias | Ocultar Categorias Ocultas das categorias e da tela de armazenamento | `hidden_categories` | Categorias > Opções |
| S213 | Atualização global | Atualizações automáticas | `pref_library_update_interval_key` | Atualização automática |
| S214 | Atualização global | Frequência de atualização de anime | `pref_anime_library_update_interval_key` | Atualização automática |
| S215 | Atualização global | Frequência de atualização de mangá | `pref_manga_library_update_interval_key` | Atualização automática |
| S216 | Atualização global | Frequência de atualização de novel | `pref_novel_library_update_interval_key` | Atualização automática |
| S217 | Atualização global | Somente no Wi-Fi / Quando carregando | `library_update_wifi_charging_only` | Atualização automática |
| S218 | Atualização global | Restrições do dispositivo para atualizações automáticas | `library_update_restriction` | Atualização automática |
| S219 | Atualização global | Categorias de Anime |  | Atualização automática |
| S220 | Atualização global | Categorias de novel |  | Atualização automática |
| S221 | Atualização global | Categorias de Mangá |  | Atualização automática |
| S222 | Atualização global | Atualizar os metadados automaticamente | `auto_update_metadata` | Atualização automática |
| S223 | Atualização global | Atualização inteligente | `library_update_manga_restriction` | Atualização automática |
| S224 | Atualização global | Mostrar a contagem de não vistos/lidos no ícone de Atualizações | `library_show_updates_count` | Atualização automática |
| S225 | Atualização global | Comportamento de atualização de grupos dinâmicos / Anime | `anime_group_library_update_type` | Atualização automática |
| S226 | Atualização global | Comportamento de atualização de grupos dinâmicos / Novel | `novel_group_library_update_type` | Atualização automática |
| S227 | Atualização global | Comportamento de atualização de grupos dinâmicos / Mangá | `manga_group_library_update_type` | Atualização automática |
| S228 | Temporada | Atualize as temporadas com episódios na atualização | `pref_update_season_on_refresh` | Atualização automática > Temporadas |
| S229 | Temporada | Atualize temporadas com episódios na atualização da biblioteca | `pref_update_season_on_library_update` | Atualização automática > Temporadas |
| S230 | Comportamento do capítulo | Ação de deslizar para a esquerda | `pref_chapter_swipe_end_action` | Conteúdo > Capítulos e episódios |
| S231 | Comportamento do capítulo | Ação de deslizar para a direita | `pref_chapter_swipe_start_action` | Conteúdo > Capítulos e episódios |
| S232 | Comportamento do capítulo | Ação de deslizar para a esquerda | `pref_novel_chapter_swipe_end_action` | Conteúdo > Capítulos e episódios |
| S233 | Comportamento do capítulo | Ação de deslizar para a direita | `pref_novel_chapter_swipe_start_action` | Conteúdo > Capítulos e episódios |
| S234 | Comportamento do capítulo | Marcar capítulo lido duplicado como lido | `mark_duplicate_read_chapter_read` | Conteúdo > Capítulos e episódios |
| S235 | Comportamento do capítulo | Modo imersivo | `aurora_library_immersive_mode` | Conteúdo > Exibição |
| S236 | Comportamento do capítulo | Deslizar troca de categorias | `aurora_library_swipe_switches_categories` | Conteúdo > Exibição |
| S237 | Comportamento do capítulo | Mostrar número completo nas categorias da biblioteca | `display_full_number_of_items` | Conteúdo > Exibição |
| S238 | Comportamento do capítulo | Agrupar dígitos no número | `display_grouped_number_of_items` | Conteúdo > Exibição |
| S239 | Comportamento do episódio | Deslize para a esquerda para ação | `pref_episode_swipe_end_action` | Conteúdo > Capítulos e episódios |
| S240 | Comportamento do episódio | Deslize para a direita para ação | `pref_episode_swipe_start_action` | Conteúdo > Capítulos e episódios |
| S241 | Comportamento do episódio | Marcar episódio duplicado como visto | `mark_duplicate_seen_episode_seen` | Conteúdo > Capítulos e episódios |

### Biblioteca & Dados > Sugestões do Para você (37)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S138 | Geral | Sugestões do “Para você” | `discovery_enabled` | Sugestões > Para você |
| S139 | Geral | Ocultar conteúdo 18+ | `discovery_filter_nsfw` | Sugestões > Para você |
| S140 | Geral | Serviços externos de recomendação | `discovery_external_providers` | Sugestões > Para você |
| S141 | Geral | Estilo do banner principal | `home_hero_mode` | Sugestões > Para você |
| S142 | Geral | Intervalo de rotação do foco / Intervalo de rotação dos blocos | `stage_rotation_interval_hours` | Sugestões > Ajuste fino |
| S143 | Geral | Velocidade da animação do foco / Velocidade da animação | `stage_animation_speed` | Sugestões > Ajuste fino |
| S144 | Linha “Parecido com X” | Ativar linha | `discovery_row_like` | Sugestões > Ajuste fino |
| S145 | Linha “Parecido com X” | Títulos de referência | `discovery_seed_count` | Sugestões > Ajuste fino |
| S146 | Linha “Parecido com X” | Concluídos recentemente | `discovery_seed_completed` | Sugestões > Ajuste fino |
| S147 | Linha “Parecido com X” | Janela de conclusão recente | `discovery_seed_completed_days` | Sugestões > Ajuste fino |
| S148 | Linha “Parecido com X” | Ativos nos últimos 14 dias | `discovery_seed_active14` | Sugestões > Ajuste fino |
| S149 | Linha “Parecido com X” | Janela de leitura ativa | `discovery_seed_active_days` | Sugestões > Ajuste fino |
| S150 | Linha “Parecido com X” | Adicionados recentemente à biblioteca | `discovery_seed_added` | Sugestões > Ajuste fino |
| S151 | Linha “Parecido com X” | Shikimori | `suggestions_use_shikimori` | Sugestões > Ajuste fino |
| S152 | Linha “Parecido com X” | MangaUpdates | `suggestions_use_mangaupdates_novel` | Sugestões > Ajuste fino |
| S153 | Linha “Parecido com X” | NovelUpdates (experimental) | `suggestions_use_novelupdates` | Sugestões > Ajuste fino |
| S154 | Linha de temporada e tendências | Ativar linha | `discovery_row_trend` | Sugestões > Ajuste fino |
| S155 | Linha de temporada e tendências | Temporada de anime | `discovery_trend_season` | Sugestões > Ajuste fino |
| S156 | Linha de temporada e tendências | Ordenação da vitrine | `discovery_trend_sort` | Sugestões > Ajuste fino |
| S157 | Sinais e linhas | Linha “Seu gosto” | `discovery_row_taste` | Sugestões > Ajuste fino |
| S158 | Sinais e linhas | Linha do catálogo da fonte | `discovery_row_source` | Sugestões > Ajuste fino |
| S159 | Sinais e linhas | Fontes das sugestões |  | Sugestões > Ajuste fino |
| S160 | Filtros de conteúdo | Status de lançamento |  | Sugestões > Para você |
| S161 | Filtros de conteúdo | Tags ocultas |  | Sugestões > Para você |
| S162 | Filtros de conteúdo | Filtros de gênero |  | Sugestões > Para você |
| S163 | Filtros de conteúdo | Rigor dos gêneros obrigatórios | `discovery_required_enforcement` | Sugestões > Para você |
| S164 | Filtros de conteúdo | Lógica de correspondência dos gêneros obrigatórios | `discovery_required_match_mode` | Sugestões > Para você |
| S165 | Atualização e rede | Intervalo de atualização em segundo plano | `discovery_refresh_interval` | Sugestões > Ajuste fino |
| S166 | Atualização e rede | Atualizar depois da atualização da biblioteca | `discovery_refresh_after_library` | Sugestões > Ajuste fino |
| S167 | Atualização e rede | Só no Wi-Fi | `discovery_refresh_wifi_only` | Sugestões > Ajuste fino |
| S168 | Atualização e rede | Manter o feed cheio (60) | `discovery_eager_refill` | Sugestões > Ajuste fino |
| S169 | Exibição | Cards na prévia de Explorar | `discovery_teaser_count` | Sugestões > Para você |
| S170 | Exibição | Mostrar motivos | `discovery_show_reasons` | Sugestões > Para você |
| S171 | Exibição | Redefinir recomendações ocultas |  | Sugestões > Para você |
| S172 | Perfil de gosto aprendido | Perfil de gosto aprendido |  | Sugestões > Ajuste fino |
| S173 | Perfil de gosto aprendido | Marcados como assistidos |  | Sugestões > Ajuste fino |
| S174 | Perfil de gosto aprendido | Redefinir gosto aprendido |  | Sugestões > Ajuste fino |

### Biblioteca & Dados > Downloads (27)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S175 |  | Somente no Wi-Fi | `pref_download_only_over_wifi_key` | Downloads > Geral |
| S176 |  | Limite de velocidade de download |  | Downloads > Geral |
| S177 |  | Salvar como arquivo CBZ | `save_chapter_as_cbz` | Downloads > Geral |
| S178 |  | Dividir imagens compridas | `split_tall_images` | Downloads > Geral |
| S179 |  | Proteção antibloqueio |  | Downloads > Geral |
| S180 |  | Máximo de downloads / Downloads de página paralelos / Downloads paralelos de capítulos de novel (3 sliders) |  | Downloads > Geral |
| S181 | Excluir capítulos/episódios | Após marcado como lido/assitido manualmente | `pref_remove_after_marked_as_read_key` | Downloads > Excluir após ler ou assistir |
| S182 | Excluir capítulos/episódios | Excluir automaticamente após ler/assistir | `remove_after_read_slots` | Downloads > Excluir após ler ou assistir |
| S183 | Excluir capítulos/episódios | Permitir a exclusão de capítulos/episódios favoritos | `pref_remove_bookmarked` | Downloads > Excluir após ler ou assistir |
| S184 | Excluir capítulos/episódios | Permitir o download de episódios com marcações de preenchimento | `pref_download_fillermarked` | Downloads > Excluir após ler ou assistir |
| S185 |  | Categorias de mangá excluídas | `remove_exclude_categories` | Downloads > Excluir após ler ou assistir |
| S186 |  | Categorias de anime excluídas | `remove_exclude_anime_categories` | Downloads > Excluir após ler ou assistir |
| S187 |  | Categorias de novel excluídas | `remove_exclude_novel_categories` | Downloads > Excluir após ler ou assistir |
| S188 | Download automático | Baixar novos episódios | `download_new_episode` | Downloads > Download automático |
| S189 | Download automático | Não baixar episódios assistidos duplicados | `download_new_unread_episodes_only` | Downloads > Download automático |
| S190 | Download automático | Categorias de Anime |  | Downloads > Download automático |
| S191 | Download automático | Baixar novos capítulos de novel | `download_new_novel` | Downloads > Download automático |
| S192 | Download automático | Ignorar download de capítulos de novel já lidos duplicados | `download_new_unread_novel_chapters_only` | Downloads > Download automático |
| S193 | Download automático | Categorias de novel |  | Downloads > Download automático |
| S194 | Download automático | Fazer download de novos capítulos | `download_new` | Downloads > Download automático |
| S195 | Download automático | Pule o download de capítulos duplicados já lidos | `download_new_unread_chapters_only` | Downloads > Download automático |
| S196 | Download automático | Categorias de Mangá |  | Downloads > Download automático |
| S197 | Fazer download a frente | Baixar automaticamente enquanto assiste | `auto_download_while_watching` | Downloads > Baixar à frente |
| S198 | Fazer download a frente | Download automático durante a leitura | `auto_download_while_reading` | Downloads > Baixar à frente |
| S199 | Fazer download a frente | _Info:_ Só funciona se o capítulo/episódio atual + o próximo já estiverem baix… |  | Downloads > Baixar à frente |
| S200 | Downloader externo | Sempre usar downloader externo para anime | `use_external_downloader` | Downloads > Downloader externo |
| S201 | Downloader externo | App de download preferido | `external_downloader_selection` | Downloads > Downloader externo |

### Biblioteca & Dados > Dados e armazenamento (22)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S116 |  | _Info:_ Usado para backups automáticos, downloads de capítulos e na fonte loca… |  | Armazenamento > Local |
| S117 |  | Local de armazenamento |  | Armazenamento > Local |
| S118 | Backup e restauração | Criar backup / Restaurar backup (dois cartões) |  | Backup e nuvem > Backup |
| S119 | Backup e restauração | Frequência de backup automático | `backup_interval` | Backup e nuvem > Backup |
| S120 | Backup e restauração | Backups automáticos a manter | `number_of_backups_to_keep` | Backup e nuvem > Backup |
| S121 | Backup e restauração | _Info:_ Você deve manter cópias em outros locais também. Backups podem ter inf… |  | Backup e nuvem > Backup |
| S122 | Backup e restauração | Pasta de backup na nuvem |  | Backup e nuvem > Backup |
| S123 | Backup e restauração | _Info:_ Salve backups automáticos em uma pasta de armazenamento na nuvem. Usa … |  | Backup e nuvem > Backup |
| S124 | Uso de armazenamento | Uso de armazenamento |  | Armazenamento > Uso e cache |
| S125 | Uso de armazenamento | Armazenamento (agora "Espaço usado por título") |  | Armazenamento > Uso e cache |
| S126 | Uso de armazenamento | Limpar o cache de capítulos e episódios |  | Armazenamento > Uso e cache |
| S127 | Uso de armazenamento | Limpar o cache de episódios/capítulos ao abrir o aplicativo | `auto_clear_chapter_cache` | Armazenamento > Uso e cache |
| S128 | Importar | Importar do Anixart |  | Importar e exportar > Importar |
| S129 | Importar | Importar do Shikimori |  | Importar e exportar > Importar |
| S130 | Importar | Importar do AniList |  | Importar e exportar > Importar |
| S131 | Sincronização na nuvem | Google Drive |  | Backup e nuvem > Google Drive |
| S132 | Sincronização na nuvem | Ativar sincronização na nuvem | `cloud_sync_enabled` | Backup e nuvem > Google Drive |
| S133 | Sincronização na nuvem | Intervalo de sincronização | `sync_interval` | Backup e nuvem > Google Drive |
| S134 | Sincronização na nuvem | Configurações de sincronização |  | Backup e nuvem > Google Drive |
| S135 | Sincronização na nuvem | Sincronizar agora |  | Backup e nuvem > Google Drive |
| S136 | Sincronização na nuvem | Excluir dados de sincronização do Google Drive |  | Backup e nuvem > Google Drive |
| S137 | Exportar | Lista da biblioteca |  | Importar e exportar > Exportar |

### Sistema > Avançado > Sistema (13)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S001 |  | Guia de introdução |  | Idioma e geral > Geral |
| S002 |  | Gerenciar notificações |  | Idioma e geral > Geral |
| S006 | Incógnito por extensão | (explanation of per-extension incognito) |  | Privacidade e segurança > Incógnito por extensão |
| S007 | Incógnito por extensão | Incógnito automático | `incognito_policy` | Privacidade e segurança > Incógnito por extensão |
| S008 | Feedback tátil | Feedback tátil | `haptic_feedback_mode` | Idioma e geral > Geral |
| S009 | Atividade em segundo plano | Desativar a otimização de bateria |  | Avançado > Segundo plano |
| S010 | Atividade em segundo plano | Não mate meu app! |  | Avançado > Segundo plano |
| S015 | Rede | Limpar os cookies |  | Avançado > Rede |
| S016 | Rede | Limpar os dados da WebView |  | Avançado > Rede |
| S017 | Rede | Tamanho do cache de rede | `network_cache_size` | Avançado > Rede |
| S018 | Rede | DNS sobre HTTPS (DoH) | `doh_provider` | Avançado > Rede |
| S019 | Rede | User Agent padrão | `default_user_agent` | Avançado > Rede |
| S020 | Rede | Redefinir o User Agent padrão |  | Avançado > Rede |

### Sistema > Avançado > Depuração (7)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S003 |  | Compartilhar os registros de travamentos |  | Avançado > Registros e depuração |
| S004 |  | Registro de eventos detalhado | `verbose_logging` | Avançado > Registros e depuração |
| S005 |  | Informações de depuração |  | Avançado > Registros e depuração |
| S024 | Extensões | Instalador | extensionInstaller (accessor) | Fontes e extensões > Extensões |
| S025 | Extensões | Atualizar extensões automaticamente | `pref_auto_update_extensions` | Fontes e extensões > Extensões |
| S026 | Extensões | Revogar a confiabilidade de extensões desconhecidas |  | Fontes e extensões > Extensões |
| S027 | Extensões | Limpar cache de plugin de novel |  | Fontes e extensões > Extensões |

### Sistema > Avançado > Dados e cache (15)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S011 | Dados | Invalidar o índice de downloads |  | Downloads > Geral |
| S012 | Dados | Limpar banco de dados de mangá |  | Avançado > Bancos de dados |
| S013 | Dados | Limpar banco de dados de anime |  | Avançado > Bancos de dados |
| S014 | Dados | Limpar banco de dados de novels |  | Avançado > Bancos de dados |
| S021 | Biblioteca | Atualizar as capas da biblioteca |  | Atualização automática |
| S022 | Biblioteca | Redefinir as configurações do leitor em cada série |  | Mangá > Leitura |
| S023 | Leitor | Limite de bitmap de hardware personalizado | `pref_hardware_bitmap_threshold` | Mangá > Desempenho |
| S028 | Economia de dados | Economia de dados | `data_saver` | Mangá > Economia de dados |
| S029 | Economia de dados | Servidor Hero Proxy Server | `data_saver_server` | Mangá > Economia de dados |
| S030 | Economia de dados | Usar a economia de dados nos downloads | `data_saver_downloader` | Mangá > Economia de dados |
| S031 | Economia de dados | Ignorar imagens JPEG | `ignore_jpeg` | Mangá > Economia de dados |
| S032 | Economia de dados | Ignorar animações GIF | `ignore_gif` | Mangá > Economia de dados |
| S033 | Economia de dados | Qualidade da imagem | `data_saver_image_quality` | Mangá > Economia de dados |
| S034 | Economia de dados | Comprimir para JPEG | `data_saver_image_format_jpeg` | Mangá > Economia de dados |
| S035 | Economia de dados | Converter para Preto e Branco | `data_saver_color_bw` | Mangá > Economia de dados |

### Aparência (55)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S036 | Tema | Tema do aplicativo |  | Tema e fontes > Tema |
| S037 | Tema | Modo noturno com preto absoluto | `pref_theme_dark_amoled_key` | Tema e fontes > Tema |
| S038 | Tema | Perfil E-ink |  | Tema e fontes > Tema |
| S039 | Tema | Plano de fundo Aurora animado | `animated_aurora_background` | Tema e fontes > Tema |
| S040 | Tema | Borda de luz lateral no tema escuro | `aurora_dark_rim_light_enabled` | Tema e fontes > Tema |
| S041 | Tema | Selo de concluído na tela do título | `aurora_finished_stamp_enabled` | Telas de título |
| S042 | Cosméticos | Cosméticos |  | — (the card item Cosméticos opens the screen directly) |
| S043 | Interface do app | Idioma do aplicativo |  | Idioma e geral > Interface |
| S044 | Interface do app | Interface de tablet | `tablet_ui_mode` | Idioma e geral > Interface |
| S045 | Interface do app | Tela inicial | `start_screen` | Idioma e geral > Interface |
| S046 | Interface do app | Cartão para retomar ao abrir | `show_launch_resume_card` | Idioma e geral > Interface |
| S047 | Interface do app | Formato de data | `app_date_format` | Idioma e geral > Interface |
| S048 | Interface do app | Datas relativas | `relative_time_v2` | Idioma e geral > Interface |
| S049 | Interface do app | Notificações de conquistas | `show_achievement_notifications` | **Removed** (dead option, approved) |
| S050 | Interface do app | Densidade da lista de episódios | `episode_list_density` | Telas de título |
| S051 | Navegação | Mostrar Explorar / Histórico / Atualizações / Fontes na barra (4 opções) | navBarShowExplore, navBarShowHistory, navBarShowUpdates, navBarShowSources (accessors) | Barra e tela Explorar > Barra |
| S052 | Navegação | Aparência da navegação inferior | `bottom_nav_appearance` | Barra e tela Explorar > Barra |
| S053 | Navegação | Modo de transição de navegação | `navigation_transition_mode` | Barra e tela Explorar > Barra |
| S054 | Explorar | Fonte da saudação | `user_profile_greeting_font` | Barra e tela Explorar > Saudação |
| S055 | Explorar | Tamanho da saudação: %s | `user_profile_greeting_font_size` | Barra e tela Explorar > Saudação |
| S056 | Explorar | Opacidade da saudação: %s | `user_profile_greeting_alpha` | Barra e tela Explorar > Saudação |
| S057 | Explorar | Cor da saudação | `user_profile_greeting_color` | Barra e tela Explorar > Saudação |
| S058 | Explorar | Cor personalizada da saudação (HEX) | `user_profile_greeting_custom_color_hex` | Barra e tela Explorar > Saudação |
| S059 | Explorar | Decoração da saudação | `user_profile_greeting_decoration` | Barra e tela Explorar > Saudação |
| S060 | Explorar | Saudação em itálico | `user_profile_greeting_italic` | Barra e tela Explorar > Saudação |
| S061 | Explorar | Mostrar seção de anime | `aurora_show_anime_section` | Conteúdo > Exibição |
| S062 | Explorar | Mostrar seção de mangá | `aurora_show_manga_section` | Conteúdo > Exibição |
| S063 | Explorar | Mostrar seção de novel | `aurora_show_novel_section` | Conteúdo > Exibição |
| S064 | Explorar | Fixar cabeçalho inicial | `disable_home_header_scroll_hide` | Barra e tela Explorar > Tela Explorar |
| S065 | Explorar | Personalizar layout do cabeçalho de Explorar |  | Barra e tela Explorar > Tela Explorar |
| S066 | Explorar | Personalização do Aurora |  | — (expander; becomes a normal group) |
| S067 | Explorar | Blocos recentes em Explorar | `user_profile_home_hub_recent_card_mode` | Barra e tela Explorar > Tela Explorar |
| S068 | Explorar | Botão de ação de Explorar | `user_profile_home_hero_cta_mode` | Barra e tela Explorar > Tela Explorar |
| S069 | Explorar | Botão de ação do cartão de título | `user_profile_aurora_title_hero_cta_mode` | Telas de título |
| S070 | Explorar | Personalizar saudação |  | — (expander; becomes a normal group) |
| S071 | Telas de título | Estilo da tela do título | `pref_title_screen_style` | Telas de título |
| S072 | Telas de título | Animação de abertura da tela do título | `pref_title_screen_animation` | Telas de título |
| S073 | Telas de título | Mostrar título original | `show_original_title` | Telas de título |
| S074 | Telas de título | Mostrar ramificações de tradução de mangá | `show_manga_scanlator_branches` | Telas de título |
| S075 | Telas de título | Abas de temporada | `show_season_tabs` | Telas de título |
| S076 | Telas de título | Sempre mostrar todos os episódios (anime) | `always_show_full_episode_list` | Telas de título |
| S077 | Telas de título | Sempre mostrar todos os capítulos (mangá) | `always_show_full_chapter_list_manga` | Telas de título |
| S078 | Telas de título | Sempre mostrar todos os capítulos (novels) | `always_show_full_chapter_list_novel` | Telas de título |
| S079 | Telas de título | Traduzir cartões de título do Aurora | `aurora_entry_translation_enabled` | Tradução e dicionário > Telas de título |
| S080 | Telas de título | Idiomas de origem | `aurora_entry_translation_source_languages` | Tradução e dicionário > Telas de título |
| S081 | Fontes | Fonte do app |  | Tema e fontes > Fontes |
| S082 | Fontes | Fonte do cartão de título |  | Tema e fontes > Fontes |
| S083 | Fontes | Redefinir fontes para o padrão | `app_ui_font_id` | Tema e fontes > Fontes |
| S084 | Fontes | Importar fonte |  | Tema e fontes > Fontes |
| S085 | Fontes | _Info:_ Nenhuma fonte importada ainda |  | Tema e fontes > Fontes |
| S086 | Fontes | Remover fonte: %s | `app_ui_font_id` | Tema e fontes > Fontes |
| S087 | Metadados de anime e mangá | Fonte de metadados | `anime_metadata_source` | Telas de título |
| S088 | Tutorial | Mostrar dicas para iniciantes | `tutorial_mode` | Idioma e geral > Dicas |
| S089 | Tutorial | Reiniciar tour guiado | `tutorial_tour_completed` | Idioma e geral > Dicas |
| S090 | Tutorial | Redefinir todas as dicas | `tutorial_shown_tips` | Idioma e geral > Dicas |

### Conexões > Fontes (18)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S091 | Fontes | Ocultar entradas de anime já na biblioteca | `browse_hide_in_anime_library_items` | Fontes e extensões > Navegação |
| S092 | Fontes | Ocultar entradas de mangá já na biblioteca | `browse_hide_in_library_items` | Fontes e extensões > Navegação |
| S093 | Fontes | Ocultar entradas de novel já na biblioteca | `browse_hide_in_novel_library_items` | Fontes e extensões > Navegação |
| S094 | Fontes | Deslizar entre títulos no navegador de fontes | `browse_title_carousel_enabled` | Fontes e extensões > Navegação |
| S095 | Fontes | Layout vertical de fontes fixadas | `vertical_pinned_layout` | Fontes e extensões > Navegação |
| S096 | Fontes | Repositório de extensões de anime |  | Fontes e extensões > Lojas de extensões |
| S097 | Fontes | Repositório de extensões de mangás |  | Fontes e extensões > Lojas de extensões |
| S098 | Fontes | Lojas de extensões de novel |  | Fontes e extensões > Lojas de extensões |
| S099 | Feed | Ocultar aba de feed | `hide_feed_tab` | Fontes e extensões > Feed |
| S100 | Feed | Mostrar aba de feed primeiro | `feed_tab_position` | Fontes e extensões > Feed |
| S101 | Feed | Ocultar entradas do feed já na biblioteca | `feed_hide_in_library_items` | Fontes e extensões > Feed |
| S102 | Sugestões | Sugestões | `entry_suggestions_enabled` | Sugestões > Na página do título |
| S103 | Sugestões | Mostrar linha embutida | `entry_suggestions_expand_inline` | Sugestões > Na página do título |
| S104 | Sugestões | Mostrar no menu adicional | `entry_suggestions_in_overflow` | Sugestões > Na página do título |
| S105 | Importação de livros locais | Adicionar livros importados à biblioteca | `pref_epub_import_add_to_library` | Importar e exportar > Livros locais |
| S106 | Importação de livros locais | (Experimental) Compilar automaticamente livros EPUB/FB2 locais | `pref_auto_compile_local_epub_book` | Importar e exportar > Livros locais |
| S107 | Fontes NSFW (+18) | Mostrar na lista de fontes e extensões | `show_nsfw_source` | Fontes e extensões > +18 |
| S108 | Fontes NSFW (+18) | _Info:_ Isso não impede que extensões não oficiais ou potencialmente sinalizad… |  | Fontes e extensões > +18 |

### Aparência > Cosméticos (7)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S109 | Efeitos visuais e auras | Efeitos visuais e auras |  | Cosméticos |
| S110 | Efeitos de plano de fundo | Efeitos de plano de fundo |  | Cosméticos |
| S111 | Personalização de abas | Personalização de abas |  | Cosméticos |
| S112 | Títulos de perfil | Títulos de perfil |  | Cosméticos |
| S113 | Efeitos de perfil | Efeitos de perfil |  | Cosméticos |
| S114 | Molduras de avatar | Molduras de avatar |  | Cosméticos |
| S115 | Recompensas do Home Hub | Recompensas do Home Hub |  | Cosméticos |

### Aparência > Perfil E-ink (2)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S202 | Perfil E-ink | Perfil E-ink | `e_ink_profile` | Tema e fontes > Perfil E-ink |
| S203 | Perfil E-ink | Otimizar automaticamente as configurações do leitor | `e_ink_auto_optimization` | Tema e fontes > Perfil E-ink |

### Sistema > Segurança e privacidade (5)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S416 |  | Exigir desbloqueio | `use_biometric_lock` | Privacidade e segurança |
| S417 |  | Bloquear quando ocioso | `lock_app_after` | Privacidade e segurança |
| S418 |  | Ocultar conteúdo da notificação | `hide_notification_content` | Privacidade e segurança |
| S419 |  | Tela segura | `secure_screen_v2` | Privacidade e segurança |
| S420 |  | _Info:_ A tela segura oculta os conteúdos do aplicativo durante a troca de apl… |  | Privacidade e segurança |

### Conexões > Monitoramento (26)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S421 |  | Atualizar o progresso após ler/assistir | `pref_auto_update_manga_sync_key` | Rastreadores |
| S422 |  | Abra o menu de rastreadores ao adicionar à biblioteca | `track_on_adding_to_library` | Rastreadores |
| S423 |  | Mostrar horário de exibição do próximo episódio | `show_next_episode_airing_time` | Rastreadores |
| S424 |  | Atualizar progresso quando marcado como lido/assistido | `pref_auto_update_manga_on_mark_read` | Rastreadores |
| S425 |  | Sincronizar progresso automaticamente do rastreador | `pref_auto_sync_progress_from_tracker` | Rastreadores |
| S426 | Rastreadores de novel | Login: NovelUpdates |  | Rastreadores |
| S427 | Rastreadores de novel | Login: NovelList |  | Rastreadores |
| S428 | Rastreadores de novel | Marcar capítulos como lidos no NovelList | `novellist_mark_chapters_read` | Rastreadores |
| S429 | Rastreadores de novel | Sincronizar lista de leitura do NovelList | `novellist_sync_reading_list` | Rastreadores |
| S430 | Rastreadores de novel | Usar mapeamento personalizado de listas do NovelUpdates | `novel_updates_use_custom_list_mapping` | Rastreadores |
| S431 | Rastreadores de novel | Configurar mapeamento de listas do NovelUpdates |  | Rastreadores |
| S432 | Rastreadores de novel | _Info:_ Use estes serviços para rastrear o progresso e as listas de leitura de… |  | Rastreadores |
| S433 | Monitoradores | Login: MangaBaka |  | Rastreadores |
| S434 | Monitoradores | Login: MyAnimeList |  | Rastreadores |
| S435 | Monitoradores | Login: AniList |  | Rastreadores |
| S436 | Monitoradores | Login: Kitsu |  | Rastreadores |
| S437 | Monitoradores | Login: MangaUpdates |  | Rastreadores |
| S438 | Monitoradores | Login: Shikimori |  | Rastreadores |
| S439 | Monitoradores | Login: Simkl |  | Rastreadores |
| S440 | Monitoradores | Login: Bangumi |  | Rastreadores |
| S441 | Monitoradores | Login: Trakt |  | Rastreadores |
| S442 | Monitoradores | Login: TMDB |  | Rastreadores |
| S443 | Monitoradores | _Info:_ Sincronização unidirecional para atualizar o progresso dos capítulos n… |  | Rastreadores |
| S444 | Monitoradores aprimorados | Login: Rastreadores aprimorados de mangá (one per service) |  | Rastreadores |
| S445 | Monitoradores aprimorados | Login: Rastreadores aprimorados de anime (one per service) |  | Rastreadores |
| S446 | Monitoradores aprimorados | _Info:_ (explanation of enhanced trackers) |  | Rastreadores |

### Sistema > Avançado > Depuração > Informações de depuração (10)

| ID | Group | Option | Key | New place |
|---|---|---|---|---|
| S447 |  | Worker info |  | Avançado > Informações de depuração |
| S448 |  | Backup file schema |  | Avançado > Informações de depuração |
| S449 | Informações do app | Versão |  | Avançado > Informações de depuração |
| S450 | Informações do app | Data do build |  | Avançado > Informações de depuração |
| S451 | Informações do app | Versão do WebView |  | Avançado > Informações de depuração |
| S452 |  | Status de compilação do perfil |  | Avançado > Informações de depuração |
| S453 |  | Modelo / Versão do OneUI / Versão do MIUI / Versão do Android |  | Avançado > Informações de depuração |
| S454 |  | Versão do OneUI / Versão do MIUI / Versão do Android |  | Avançado > Informações de depuração |
| S455 |  | Versão do MIUI / Versão do Android |  | Avançado > Informações de depuração |
| S456 |  | Versão do Android |  | Avançado > Informações de depuração |

## 6. Screens inside Settings built without the standard component

| ID | Today | Contains | New place |
|---|---|---|---|
| X01 | Leitura > Tradutor de IA > Tarefas | Job list with status; details, open, pause, resume, cancel, retry missing parts, translate again | Tradução e dicionário > Tradutor de IA |
| X02 | Leitura > Tradutor de IA > Perfis | Name, model, language pair, style, prompt, temperature, top-p, top-k, output limit, reasoning, recovery, request and token limits; set default, edit, delete | Tradução e dicionário > Tradutor de IA |
| X03 | Leitura > Tradutor de IA > Conexões | Provider preset, API root, authentication, access keys, quota groups, distribution, local HTTP, test, old-key migration | Tradução e dicionário > Tradutor de IA |
| X04 | Leitura > Novel > Texto > Substituição de texto | Add, edit, delete, import, export and test rules | Novel > Texto |
| X05 | Leitura > Novel > Tradução > Histórico do dicionário | Search, sort, filters, favorites, flash-card review, delete, clear | Tradução e dicionário > Dicionário |
| X06 | Leitura > Vídeo > Botões customizados | Add, edit (title, Lua code, long press, on start), reorder, set primary, delete, guide link | Vídeo > Aparência |
| X07 | Leitura > Vídeo > Editor de script | Script and script-option files: create, edit, rename, delete | Vídeo > Avançado do player |
| X08 | Aparência > Idioma do aplicativo | Language list | Idioma e geral |
| X09 | Aparência > Layout do cabeçalho de Explorar | Drag elements; show grid, greeting and streak; streak style; align greeting and nickname right; outline only; reset; save | Barra e tela Explorar > Tela Explorar |
| X10 | Dados e armazenamento > Criar backup | Choose contents (library by type, categories, chapters, tracking, history, discovery data, app, store, button, source and private settings, extensions, activity, stats) and sister-app format | Backup e nuvem |
| X11 | Dados e armazenamento > Restaurar backup | File details, missing sources and trackers, choose what to restore | Backup e nuvem |
| X12 | Dados e armazenamento > Configurações de sincronização | Same content choices as the backup | Backup e nuvem > Google Drive |
| X13 | Dados e armazenamento > Armazenamento (Anime, Mangá, Novel) | Downloaded size by title, category filter, delete downloads | Armazenamento |
| X14 | Dados e armazenamento > Importar do Anixart / Shikimori / AniList | Three import flows | Importar e exportar |
| X15 | Sugestões > Fontes das sugestões | Automatic or manual mode, source selection, search, select all | Sugestões > Ajuste fino |
| X16 | Conexões > Fontes > Lojas de extensões (anime, manga, novel) | Add, rename, delete, open in browser, Discord, copy link, refresh | Fontes e extensões > Lojas de extensões |
| X17 | Avançado > Limpar banco de dados (manga, anime, novel) | Select sources, invert, delete entries outside the library | Avançado > Bancos de dados |
| X18 | Avançado > Guia de introdução | Language, theme, storage, permissions, media types, experience, guides | Idioma e geral |
| X19 | Avançado > Informações de depuração > Worker info / Backup file schema | Text screens with copy button | Avançado > Informações de depuração |

### Sistema > Sobre

| ID | Item | New place |
|---|---|---|
| A01 | Logo (tap counter) | Sobre e ajuda |
| A02 | Versão (copies debug information) | Sobre e ajuda |
| A03 | Procurar por atualizações | Sobre e ajuda |
| A04 | Verificação de atualização do app (interval) | Sobre e ajuda |
| A05 | O que há de novo (release builds) | Sobre e ajuda |
| A06 | Apoiar o projeto (donation options, copy address, open link) | Sobre e ajuda |
| A07 | Ajudar a traduzir | Sobre e ajuda |
| A08 | Licenças de código aberto (list and license text) | Sobre e ajuda |
| A09 | Aviso legal | Sobre e ajuda |
| A10 | Termos de Serviço | Sobre e ajuda |
| A11 | Política de privacidade | Sobre e ajuda |
| A12 | Política de direitos autorais / DMCA | Sobre e ajuda |
| A13 | Footer links (two sections) | Sobre e ajuda |

## 7. New structure, by number of options

Options from section 5 only; duplicates and the removed option are not counted.

| Screen | Part | Options |
|---|---|---|
| Mangá | Leitura | 25 |
| Mangá | Desempenho | 10 |
| Mangá | Economia de dados | 8 |
| Mangá | Paginado | 12 |
| Mangá | Tira longa | 13 |
| Novel | Texto | 37 |
| Novel | Navegação | 33 |
| Novel | Avançado | 4 |
| Novel | Acessibilidade e narração | 19 |
| Vídeo | Avançado do player | 18 |
| Vídeo | Legendas e áudio | 16 |
| Vídeo | Gestos | 17 |
| Vídeo | Reprodução | 23 |
| Vídeo | Aparência | 10 |
| Vídeo | Aparência > Layout do player | 4 |
| Tradução e dicionário | Telas de título | 2 |
| Tradução e dicionário | Tradutor de IA | 1 |
| Tradução e dicionário | Google Tradutor | 4 |
| Tradução e dicionário | Dicionário | 10 |
| Tradução e dicionário | Texto selecionado | 2 |
| Tradução e dicionário | Legendas | 8 |
| Categorias | Opções | 5 |
| Conteúdo | Exibição | 7 |
| Conteúdo | Abertura | 1 |
| Conteúdo | Capítulos e episódios | 8 |
| Atualização automática | - | 16 |
| Atualização automática | Temporadas | 2 |
| Downloads | Geral | 7 |
| Downloads | Excluir após ler ou assistir | 7 |
| Downloads | Download automático | 9 |
| Downloads | Baixar à frente | 3 |
| Downloads | Downloader externo | 2 |
| Sugestões | Na página do título | 3 |
| Sugestões | Para você | 12 |
| Sugestões | Ajuste fino | 25 |
| Tema e fontes | Tema | 5 |
| Tema e fontes | Fontes | 6 |
| Tema e fontes | Perfil E-ink | 6 |
| Barra e tela Explorar | Barra | 3 |
| Barra e tela Explorar | Saudação | 7 |
| Barra e tela Explorar | Tela Explorar | 4 |
| Telas de título | - | 12 |
| Cosméticos | - | 7 |
| Fontes e extensões | Extensões | 4 |
| Fontes e extensões | Navegação | 5 |
| Fontes e extensões | Lojas de extensões | 3 |
| Fontes e extensões | Feed | 3 |
| Fontes e extensões | +18 | 2 |
| Rastreadores | - | 26 |
| Backup e nuvem | Backup | 6 |
| Backup e nuvem | Google Drive | 6 |
| Armazenamento | Local | 2 |
| Armazenamento | Uso e cache | 4 |
| Importar e exportar | Livros locais | 2 |
| Importar e exportar | Importar | 3 |
| Importar e exportar | Exportar | 1 |
| Idioma e geral | Geral | 3 |
| Idioma e geral | Interface | 6 |
| Idioma e geral | Dicas | 3 |
| Privacidade e segurança | Incógnito por extensão | 2 |
| Privacidade e segurança | - | 5 |
| Avançado | Registros e depuração | 3 |
| Avançado | Segundo plano | 2 |
| Avançado | Bancos de dados | 3 |
| Avançado | Rede | 6 |
| Avançado | Informações de depuração | 10 |
| Sobre e ajuda | - | See sections 3 and 6 |

Total: 553 extracted entries = 543 kept + 10 dropped (repeated links and options, two expanders, and the one removed option).
