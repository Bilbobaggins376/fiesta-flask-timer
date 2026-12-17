# In-game test checklist

Run through this on Hypixel before sharing a new version. Tick each box, and note anything odd.
Everything here can be done with **one** Fiesta Flask. Steps marked *(no flask)* need none.

## Setup *(no flask)*
- [ ] The game starts with Fabric Loader 0.20.1+, Fabric API and the mod in `mods`, with no crash.
- [ ] Mod Menu (if you have it) lists **Fiesta Flask Timer** with the gold flask icon and a settings button.
- [ ] Turn the recorder on for this test: `/fiestatimer recorder on`.

## Outside SkyBlock *(no flask)*
- [ ] In a singleplayer world or the Hypixel main lobby, `/fiestatimer start` does **not** show the box.
- [ ] `/fiestatimer stop` afterwards.

## Pop-ups and settings *(no flask, in SkyBlock)*
- [ ] `/fiestatimer test warning` shows a gold title and plays a ping.
- [ ] `/fiestatimer test end` shows a big red **Fiesta Flask over!**, plays a level-up sound and adds a chat line.
- [ ] `/fiestatimer settings` opens the settings. Each button changes when clicked.
- [ ] *Move timer box...*: drag the box somewhere else, press Done. The box stays there after rejoining.
- [ ] `/fiestatimer start`: the box shows **Fiesta Flask 59:59** and counts down. `/fiestatimer stop` removes it.

## With a real flask (during a Mining Fiesta)
- [ ] Drink the flask. The box appears within a couple of seconds, near 60:00.
- [ ] Hold Tab. The footer under **Active Effects** shows the Fiesta Flask with roughly the same time.
- [ ] Open `/effects`. The box matches the flask's **Remaining** time to within a few seconds.
- [ ] Leave and rejoin SkyBlock. The box comes back with about the same time.
- [ ] Change islands (for example the Hub and back to the Dwarven Mines). The time carries on.

## Pausing (if you can catch a time with no Mining Fiesta)
- [ ] With no Mining Fiesta running, within about 2 minutes the box says **(paused)** and the time stops.
- [ ] When the Mining Fiesta runs again, it carries on counting.

## The end
- [ ] At your warning time (5 minutes by default), the warning pop-up shows once.
- [ ] At 0:00 the end pop-up shows, the box disappears, and the flask is gone from the tab list.

## Afterwards
- [ ] Send the file from `.minecraft/config/fiestaflasktimer/recordings/` so the exact Hypixel messages can be added.
- [ ] `/fiestatimer recorder off`.
