# What Hypixel shows for the Fiesta Flask

Findings from task 5 (December 2026), checked against the open source mods
[SkyHanni](https://github.com/hannibal002/SkyHanni) and [Skyblocker](https://github.com/SkyblockerMod/Skyblocker).
Lines marked **unconfirmed** still need a real recording (task 4).

## Known

| Where | What it looks like | Source |
|---|---|---|
| Item | SkyBlock ID `FIESTA_FLASK` in the item's custom data, lore line `Duration: 60m` | Hypixel SkyBlock Wiki |
| Effect name | `Fiesta Flask I` (gold) | SkyHanni `NonGodPotEffect.FIESTA_FLASK` |
| Tab list footer | Under an `Active Effects` heading, one line per effect such as ` Fiesta Flask I: 59m` or `Fiesta Flask I 59m`, plus `You have N non-god effects.` | SkyHanni `EffectApi` patterns `tab.effect`, `footer.effects-count` |
| Tab list widget | `Active Effects: (N)` when the widget is turned on in Hypixel's tab settings | SkyHanni `TabWidget.ACTIVE_EFFECTS` |
| /effects menu | Title `Active Effects` or `(1/2) Active Effects`. The Fiesta Flask item's lore has `Remaining: 59:12` (hh:mm:ss or mm:ss) | SkyHanni `EffectApi` patterns `inventory.title`, `inventory.effect-remaining` |
| Mining Fiesta | A mayor or minister perk named `Mining Fiesta` (Cole), or Foxy's `Extra Event (Mining)`. The event calendar calls it `Bonus Mining Fiesta` | SkyHanni `MayorData`, Skyblocker `EventNotifications` |

## Unknown (needs a recording)

- The chat message when you drink a Fiesta Flask. SkyHanni has no "gained" message for it, so it tracks the flask only from the tab list and /effects.
- The chat message when it runs out.
- Whether the tab list time pauses or disappears while no Mining Fiesta is running.
- How the sidebar or tab list shows that a Mining Fiesta is active right now.

## What this means for the timer

The tab list footer and the /effects menu already show the real time left, and Hypixel pauses them itself.
So the most reliable plan is to **read the time from the tab list** (minute accuracy) and count down
seconds locally between updates, snapping to `/effects` when you open it. The drink message, once known,
just makes the timer appear instantly.
