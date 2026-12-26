# Proposal: Fix Background Blur Across the App

## Intent
Panels and dialogs are meant to blur the screen behind them, but on the user's Galaxy S24 Ultra and Galaxy Z Fold none do. Some become see-through with sharp content behind, which makes them hard to read; others fall back to a solid background. The same screens blurred on a Pixel 6. The reader menus never had blur at all.

## Scope
- One shared in-app blur for everything that currently asks the system for window blur: reader sheets (manga and novel), `AuroraFrostDialog`, and the individual dialogs and sheets listed in `design.md`.
- A readable opaque fallback, used the same way everywhere, where blur is unavailable.
- Blur behind the reader menu bars, in manga and novel.
- Out of scope: surfaces that already blur inside the app with Haze (navigation bar, title cards, import screens), which work on the affected device; redesigning any panel or dialog.

## Approach
Stop using `FLAG_BLUR_BEHIND` / `setBackgroundBlurRadius`. While a panel or dialog is open, blur the content of the window underneath with a `RenderEffect`, through one shared component. See `design.md`.
