# Delta for Localization

## ADDED Requirements

### Requirement: Repeated keys agree
When a string key exists in both `i18n` and `i18n-aniyomi`, the system SHALL give it the same text in both, because Android always shows the `i18n` copy. The `achievement_*` keys are excluded until they are removed.

#### Scenario: Copies that differ
- GIVEN a key in both modules with different texts, in English or Brazilian Portuguese
- WHEN the unit tests run
- THEN the test fails and names the key

### Requirement: Shared options mention every media type
The system SHALL word options that act on chapters and episodes so that both are mentioned.

#### Scenario: Clear the cache
- GIVEN the user is in Armazenamento
- WHEN they read the option that clears the cache
- THEN it says "capítulos e episódios"
