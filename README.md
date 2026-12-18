# Fiesta Flask Timer

A small Fabric mod for **Hypixel SkyBlock** that shows a countdown for the **Fiesta Flask** on your screen, starts by itself when you drink one, and pops up an alert when it runs out.

> Status: test version. Timer, pause, warning, end pop-up and settings all work.

- Minecraft **26.4** with Fabric (a separate **26.2** build lives on the [`mc26.2` branch](https://github.com/Bilbobaggins376/fiesta-flask-timer/tree/mc26.2); pick the jar ending in `+mc26.2` or `+mc26.4` to match your game)
- Client side only: it never sends anything to the server and never clicks, types or drinks for you
- Shows only what you could already see in game (the effect timer in `/effects`), which is what Hypixel's [Allowed Modifications](https://support.hypixel.net/hc/en-us/articles/6472550754962/) rules permit for HUD mods. As with any mod, use it at your own risk.

## Install (for you and your friends)

You need three things: Fabric Loader, Fabric API, and this mod. You **don't** need to install Java, because the Minecraft launcher brings its own.

### 1. Install Fabric Loader

1. Close Minecraft.
2. Go to <https://fabricmc.net/use/installer/> and download the installer. On Windows, pick the **.exe** version.
3. Run it. On the **Client** tab, set:
   - **Minecraft Version:** 26.4
   - **Loader Version:** 0.20.1 (or newer)
   - leave **Create profile** ticked
4. Click **Install**.
5. Open the Minecraft Launcher. A new profile called **fabric-loader-26.4** is now there. Start it once, then close the game. This creates the `mods` folder.

### 2. Add Fabric API

1. Go to <https://modrinth.com/mod/fabric-api/versions>.
2. Download the newest version that says **26.4** (a file named like `fabric-api-0.169.3+26.4.jar`).
3. Put it in your `mods` folder (see below).

### 3. Add Fiesta Flask Timer

1. Go to this project's **Releases** page on GitHub and download the newest `fiesta-flask-timer-....jar`.
   (Don't download the file ending in `-sources.jar`, if there is one.)
2. Put it in your `mods` folder too.

### Where is the mods folder?

- **Windows:** press `Win + R`, type `%appdata%\.minecraft\mods` and press Enter.
- **macOS:** in Finder press `Cmd + Shift + G` and go to `~/Library/Application Support/minecraft/mods`.
- **Linux:** `~/.minecraft/mods`

If you use Prism Launcher, Modrinth App or CurseForge instead: make a Fabric **26.4** instance, then drop both jars into that instance's mods folder (right-click the instance and choose its folder).

### 4. Play

Start the **fabric-loader-26.4** profile and join `mc.hypixel.net`.

**Checking it loaded:** on the title screen, if you have Mod Menu installed, click **Mods** and look for Fiesta Flask Timer. Without Mod Menu, open `.minecraft/logs/latest.log` and search for `Fiesta Flask Timer loaded`.

### Updating

Delete the old `fiesta-flask-timer-....jar` from your mods folder and put in the new one.

### Something's wrong?

- **Game crashes on start saying Fabric API is missing:** step 2 was skipped, or the Fabric API file is for another Minecraft version.
- **The mod doesn't show up:** make sure you started the **fabric-loader-26.4** profile, not the normal one, and that both jars are in `mods` (not inside a subfolder).
- **"Incompatible mods" screen:** you're on a different Minecraft version. This mod is for 26.4.

## How the timer works

- **Starts by itself** when you drink a Fiesta Flask, or as soon as the flask shows up in your tab list or `/effects`.
- **Shows a box** in the top left: `Fiesta Flask 42:17`. The time turns red under 5 minutes.
- **Pauses by itself.** Hypixel only counts the flask down during a Mining Fiesta. When the tab list time stops moving, the box says `(paused)`, and it carries on when the tab list moves again.
- **Stays correct.** It keeps its seconds inside what the tab list shows (for example `59m` means 59:00 to 59:59). Opening `/effects` sets the exact time.
- **Remembers** the time left when you log out, and only counts while you are in SkyBlock.
- **5 minutes before the end** you get a warning title, a ping and a chat line.
- **When it runs out** a big **Fiesta Flask over!** title pops up in the middle of the screen with a sound and a chat line.

For the tab list part to work, Hypixel's **Active Effects** must be visible in your tab list footer (it is by default).

## Settings

Type `/fiestatimer settings`, or if you have [Mod Menu](https://modrinth.com/mod/modmenu), open **Mods**, pick Fiesta Flask Timer and click the settings icon. You can:
- show or hide the timer box
- change the label colour
- turn the warning on or off, and pick when it comes (1, 2, 3, 5, 10 or 15 minutes left)
- turn the sounds on or off
- **move the timer box**: click *Move timer box...* (or type `/fiestatimer move`) and drag it anywhere
- try the warning and end pop-ups

Mod Menu is optional. The mod works without it.

Commands (these run only in your game and are never sent to Hypixel):
- `/fiestatimer` shows the time left
- `/fiestatimer settings` opens the settings
- `/fiestatimer move` lets you drag the timer box, `/fiestatimer reset` puts it back in the top left
- `/fiestatimer hide` and `/fiestatimer show` hide or show the box
- `/fiestatimer start` starts a 60 minute timer by hand
- `/fiestatimer stop` stops it
- `/fiestatimer test end` and `/fiestatimer test warning` show the pop-ups so you can see and hear them
- `/fiestatimer warning on|off` turns the 5 minute warning on or off
- `/fiestatimer sound on|off` turns the alert sounds on or off

## Recorder mode (for testing)

This version records how Hypixel shows the Fiesta Flask, so the timer can be built around the real messages.
It is **off** by default. Turn it on with `/fiestatimer recorder on`. It only works while you are on Hypixel.

It saves a line to `.minecraft/config/fiestaflasktimer/recordings/<date>.log` when:
- any chat, tab list or sidebar line mentions Fiesta, Flask or Active Effects
- you use a Fiesta Flask (then it also saves every server message for the next 15 seconds, which may include other players' chat)
- you open `/effects` yourself and it contains the Fiesta Flask

What to do:
1. Type `/fiestatimer recorder on`.
2. Drink a Fiesta Flask (ideally during a Mining Fiesta), and look at the tab list (hold Tab) for a few seconds.
3. Type `/effects` and look at the Fiesta Flask entry.
4. If you can, check again later, including once when no Mining Fiesta is running.
5. Send the log file from the recordings folder.

Recorder commands:
- `/fiestatimer recorder` shows whether it's on and where files go
- `/fiestatimer recorder off` turns it off, `/fiestatimer recorder on` turns it back on

## Testing a new version

See [docs/TESTING.md](docs/TESTING.md) for the in-game checklist.

## Building it yourself

You need **Java 25** (JDK). Then:

```
./gradlew build
```

On Windows use `gradlew.bat build`. The mod jar lands in `build/libs/`. Every push to GitHub also builds it automatically: open the **Actions** tab, pick the newest run, and download the `fiesta-flask-timer` artifact.

## License

MIT. See [LICENSE](LICENSE).
