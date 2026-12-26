# Delta for Reading Novel

## ADDED Requirements

### Requirement: Scroll mode offers the next chapter at the end of the text
The system SHALL show a "Próximo capítulo" button after the last content block in scroll reading mode when a next chapter exists, and SHALL show nothing in its place otherwise.

#### Scenario: Next chapter exists
- GIVEN the reader is in scroll mode on a chapter that has a next chapter
- WHEN the user scrolls to the end of the text
- THEN a "Próximo capítulo" button is visible, and tapping it opens that chapter

#### Scenario: Last chapter
- GIVEN the reader is in scroll mode on the last available chapter
- WHEN the user scrolls to the end of the text
- THEN no button or end message is shown

#### Scenario: Button does not affect progress
- GIVEN the button is present
- WHEN reading progress is calculated
- THEN it is based only on chapter content, with the same result as without the button
