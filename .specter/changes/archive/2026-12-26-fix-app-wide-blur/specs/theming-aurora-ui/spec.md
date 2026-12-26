# Delta for Theming & Aurora UI

## ADDED Requirements

### Requirement: Panels and dialogs blur the screen behind them
The system SHALL blur the screen behind Aurora panels and dialogs on API 31+ without depending on the device's cross-window blur support.

#### Scenario: Device without cross-window blur
- GIVEN a device on API 31 or later where `isCrossWindowBlurEnabled` is false
- WHEN an Aurora panel or dialog opens
- THEN the screen behind it is blurred

#### Scenario: Panel closed
- GIVEN a panel or dialog is open with the screen behind it blurred
- WHEN it is closed in any way
- THEN the screen behind is sharp again

#### Scenario: Dialog over a panel
- GIVEN a panel is open
- WHEN a dialog opens over it and is then closed
- THEN the panel is blurred while the dialog is open, and the screen behind the panel stays blurred afterwards

### Requirement: Panels stay readable without blur
Where blur is unavailable, the system SHALL use an opaque container for Aurora panels and dialogs, never a translucent one over sharp content.

#### Scenario: Blur unavailable
- GIVEN a device below API 31, E-Ink mode, or battery saver on
- WHEN an Aurora panel or dialog opens
- THEN its background is opaque and the content behind cannot be read through it
