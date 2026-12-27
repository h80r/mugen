# Proposal: Fix scroll jank from novel read cleanup

## Intent
With "After reading automatically delete" (or "After manually marked as read") enabled, scrolling a novel chapter that is already read drops to 10-40 fps. The download cleanup runs again on every progress write, once per paragraph, and does its storage work on the main thread for about 90 ms each time. Measured on a Z Fold 8 with v0.77.38; turning the setting off removes the jank, and turning it on reproduces it on an S24 Ultra. It came to novels in v0.73.0 with the upstream sync, not with the next chapter button.

## Scope
- Run the cleanup once, when the chapter goes from unread to read
- Run it off the main thread
- Tests for both, and for deleting the right chapter
- Out of scope: the manga and anime readers, the deletion settings themselves, and the directory scan in `NovelDownloadManager`

## Approach
In `NovelProgressPersistenceController`, gate the cleanup on the write that carries the read event instead of on every write of a read chapter, and move it to the IO dispatcher. Rereading a chapter no longer deletes downloads.
