# Terminar as verificações de Mais e Configurações

**Captured:** 2026-12-28
**Source:** `reorganize-more-and-settings`, arquivada com estas verificações pendentes a pedido do usuário

## Idea
A reorganização de Mais e Configurações foi arquivada e publicada na v0.80.9 antes de alguns testes no aparelho. Falta fazê-los e corrigir o que aparecer.

## Notes
### Testes que faltam
1. **Incógnito no player, com rastreador conectado (tarefa 9.6).** Ligar o modo incógnito, assistir a um episódio até o fim no player interno e confirmar que posição, marca de visto, histórico e rastreador não mudam. Precisa de uma conta de rastreador conectada e de um anime que possa ser alterado se houver falha. Só os testes automáticos (`PlayerIncognitoTest`) cobrem isso hoje. Fazer também sem rastreador e com o incógnito ligado no meio do episódio.
2. **Atualização e restauração (tarefa 9.3, dispensada).** Atualizar da v0.77.38 com valores personalizados e restaurar um backup antigo. Só foi conferido no código que as chaves de preferência são as mesmas.
3. **Biblioteca vazia:** o botão Downloads continua acessível em Títulos.
4. **Fila pausada:** o ícone de Downloads continua em Títulos.
5. **Toque nas notificações:** a de download abre a fila e a de erro de atualização abre os erros.
6. **Atalho de rastreadores:** o botão nas páginas de mangá, anime e novel abre Rastreadores.
7. **Importação do Anixart:** a tela não foi aberta, porque exige um arquivo CSV. Nas do AniList e do Shikimori, faltou o estado conectado (escolha de status e fontes).
8. **Tablet de verdade:** só foi testado o modo tablet forçado em um celular.

### Achados que não foram corrigidos
- **Textos trocados em silêncio:** 166 chaves em inglês e 112 em pt-BR existem em `i18n` e `i18n-aniyomi` com textos diferentes. O Android usa a cópia de `i18n`, então a de `i18n-aniyomi` nunca aparece, por exemplo "Limpar o cache de capítulos" em vez de "capítulos e episódios".
- **8 testes que falham também em `develop`:** AnimeExtensionApiTest, MangaLibraryScreenModelSeriesTest, NovelSelectedTextTranslationScreenModelTest, MultilingualQueryHelperTest (2), NovelReaderScreenModelTest (2) e NovelReaderPreferencesTest. Há outros instáveis, que passam ao repetir.
- Capítulos de novel mostram "null" embaixo do nome.
- "Interface de tablet: Sempre" em um celular em pé deixa as duas colunas estreitas demais.
- O título "Erros de atualização da biblioteca" aparece cortado.
- "Atualizações" aparece cortado na barra com as seis abas ligadas.
- Textos fora da lista aprovada que ainda destoam: "Modo anônimo" em Tela segura, "Buscar" nas ações de toque duplo, "Ativar Gesto de Busca Horizontal", "monitoradores" na explicação de Rastreadores e "repositório(s)" em Lojas de extensões.
- Textos sem uso depois da reorganização, a confirmar antes de apagar: `novel_reader_tab_translation`, `label_player_settings`, `action_search_player_settings`, `aurora_categories`, `aurora_help`, `pref_library_summary`, `pref_discovery_title`, `pref_discovery_summary`, `pref_category_home_screen`, `action_timeout_settings` e os nomes das antigas abas de Avançado.
