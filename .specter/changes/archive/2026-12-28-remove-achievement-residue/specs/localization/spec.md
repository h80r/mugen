# Delta for Localization

## MODIFIED Requirements

### Requirement: Repeated keys agree
When a string key exists in both `i18n` and `i18n-aniyomi`, the system SHALL give it the same text in both, because Android always shows the `i18n` copy. (Previously: the `achievement_*` keys were excluded until they were removed.)

#### Scenario: Copies that differ
- GIVEN a key in both modules with different texts, in English or Brazilian Portuguese
- WHEN the unit tests run
- THEN the test fails and names the key
