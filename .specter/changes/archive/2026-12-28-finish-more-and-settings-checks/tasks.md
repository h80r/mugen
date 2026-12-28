# Tasks

## 1. CI
**Branch:** `fix/retry-ci-downloads`
- [x] 1.1 Retry Gradle in the workflows when a dependency download fails

## 2. Texts
**Branch:** `fix/retry-ci-downloads`
- [x] 2.1 Apply the approved wording for incognito, seeking, trackers and repositories
- [x] 2.2 Give both copies of each repeated key the same text (episode-aware where approved) and test it, leaving `achievement_*` out
- [x] 2.3 Remove the strings the reorganization left unused, after confirming that nothing refers to them

## 3. Layout and data
**Branch:** `fix/retry-ci-downloads`
- [x] 3.1 Stop showing "null" under novel chapters
- [x] 3.2 Shrink long titles and bar labels to fit instead of cutting them
- [x] 3.3 Use one settings pane when the window is too narrow for two

## 4. Tests
**Branch:** `fix/retry-ci-downloads`
- [x] 4.1 Fix the unit tests that also fail on `develop`, or the code when the test is right

## 5. Device checks
**Branch:** `fix/retry-ci-downloads`
- [x] 5.1 Watch an episode to the end in incognito, and another with incognito turned on midway: position, seen mark and history follow the mode
- [x] 5.2 Downloads with an empty library and with a paused queue
- [x] 5.3 Tap the download and the update error notifications
- [x] 5.3.1 Open the errors screen from the update error notification, which opened a log file in another app
- [x] 5.4 Tracking shortcut from a title's page, and the Anixart import screen
- [x] 5.5 See the fixes of groups 2 and 3 on the screen
- [x] 5.6 Stop the search in Mais from freezing the app when the results change quickly, and start each new search at the top
