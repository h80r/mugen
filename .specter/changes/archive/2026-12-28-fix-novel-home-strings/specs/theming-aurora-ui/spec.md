# Delta for Theming & Aurora UI

## ADDED Requirements

### Requirement: Home hub welcome empty state uses media-appropriate wording
The system SHALL show reading-appropriate wording ("read"/"ler") on the Home hub empty-state welcome card for the manga and novel sections, and watching-appropriate wording ("watch"/"assistir") only for the anime section.

#### Scenario: Manga and Novel empty state does not say "watch"
- GIVEN a user has no manga (or no novel) in their library
- WHEN the Home > Manga (or Home > Novel) empty-state welcome card renders
- THEN its title reads "Comece a ler" / "Start reading", not "Comece a assistir" / "Start watching", and its subtitle does not mention watching

#### Scenario: Anime empty state keeps watching wording
- GIVEN a user has no anime in their library
- WHEN the Home > Anime empty-state welcome card renders
- THEN its title and subtitle retain the existing watching-appropriate wording, unaffected by the manga/novel change
