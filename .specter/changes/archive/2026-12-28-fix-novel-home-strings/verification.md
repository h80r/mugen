# Verification: fix-novel-home-strings

## Verdict
PASS

Checked on a physical phone in pt-BR, using a throwaway copy of debug build 446 with an empty library, since the real app has reading data and never shows the card. In Explorar (the renamed Home), Mangá and Novel show "Comece a ler" and Anime still shows "Comece a assistir". `aurora_open_source` is gone from all five locales and no code refers to it. All 339 Home tests, including the two new ones in `HomeHubWelcomeTitleTest`, and Spotless pass.

## CRITICAL
- None

## WARNING
- None

## SUGGESTION
- [completeness] With reading data, Explorar > Novel titles its history row "Assistidos recentemente" ("Recently watched"). It is the same kind of mistake, but other Home copy is out of scope here.
- [coherence] The welcome card keeps its video icon (`VideoLibrary`) in the manga and novel sections.
- [correctness] Only pt-BR was seen on the device. The new Arabic, Spanish and Russian titles were not reviewed by a native speaker.
