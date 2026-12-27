# Delta for Downloads

## ADDED Requirements

### Requirement: Novel read cleanup runs once per completed chapter
The system SHALL run the novel reader's automatic download removal only when a chapter goes from unread to read, and MUST NOT do its storage work on the main thread.

#### Scenario: Finishing a chapter
- GIVEN "After reading automatically delete" is set to the second to last read chapter
- WHEN the user reaches the end of an unread novel chapter
- THEN the download of the chapter before it is removed once

#### Scenario: Scrolling a chapter that is already read
- GIVEN automatic removal is enabled and the open novel chapter is already read
- WHEN the user scrolls through it
- THEN no download removal runs and scrolling stays as smooth as in an unread chapter
