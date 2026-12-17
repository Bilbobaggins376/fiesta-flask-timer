# Fiesta Flask Timer

A small Fabric mod for **Hypixel SkyBlock** that shows a countdown for the **Fiesta Flask** on your screen, starts by itself when you drink one, and pops up an alert when it runs out.

> Status: early. The mod has a **recorder mode** that saves what Hypixel shows about the Fiesta Flask, but it doesn't show a timer yet.

- Minecraft **26.4** with Fabric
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

## Recorder mode (for testing)

This version records how Hypixel shows the Fiesta Flask, so the timer can be built around the real messages.
It is **on** by default and only works while you are on Hypixel.

It saves a line to `.minecraft/config/fiestaflasktimer/recordings/<date>.log` when:
- any chat, tab list or sidebar line mentions Fiesta, Flask or Active Effects
- you use a Fiesta Flask (then it also saves every server message for the next 15 seconds, which may include other players' chat)
- you open `/effects` yourself and it contains the Fiesta Flask

What to do:
1. Drink a Fiesta Flask (ideally during a Mining Fiesta), and look at the tab list (hold Tab) for a few seconds.
2. Type `/effects` and look at the Fiesta Flask entry.
3. If you can, check again later, including once when no Mining Fiesta is running.
4. Send the log file from the recordings folder.

Commands (these run only in your game and are never sent to Hypixel):
- `/fiestatimer recorder` shows whether it's on and where files go
- `/fiestatimer recorder off` turns it off, `/fiestatimer recorder on` turns it back on

## Building it yourself

You need **Java 25** (JDK). Then:

```
./gradlew build
```

On Windows use `gradlew.bat build`. The mod jar lands in `build/libs/`. Every push to GitHub also builds it automatically: open the **Actions** tab, pick the newest run, and download the `fiesta-flask-timer` artifact.

## License

MIT. See [LICENSE](LICENSE).
