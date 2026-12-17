# Publishing on Modrinth (optional)

Modrinth lets friends find the mod in launchers like Prism, the Modrinth App and CurseForge-style browsers, and get updates automatically.
Only the account owner can do this, because Modrinth needs your login.

## One-time setup
1. Sign in at <https://modrinth.com> (GitHub sign-in works).
2. Click **+** (top right) and choose **Project**.
3. Fill in:
   - **Name:** Fiesta Flask Timer
   - **URL:** `fiesta-flask-timer`
   - **Summary:** A countdown for the Fiesta Flask in Hypixel SkyBlock, with a pop-up when it runs out.
   - **Visibility:** Unlisted to start (only people with the link can see it), Public later.
4. In the project settings:
   - **Environment:** Client side only
   - **Categories:** Utility, Game Mechanics
   - **License:** MIT
   - **Source code:** the GitHub link (only if the repo is public)
   - **Icon:** `src/main/resources/assets/fiestaflasktimer/icon.png`
   - **Description:** copy the top of the README (What it does, How the timer works, Settings, Commands). Keep the line about Hypixel's rules.

## Each new version
1. On the project page, click **Versions**, then **Create a version**.
2. Upload `fiesta-flask-timer-X.Y.Z+mc26.4.jar` (from the GitHub release, not the `-sources` jar).
3. **Version number:** X.Y.Z. **Release channel:** Beta until it has been tested on Hypixel, then Release.
4. **Loaders:** Fabric. **Game versions:** 26.4.
5. **Dependencies:** Fabric API, *required*. Mod Menu, *optional*.
6. Paste the changes from the GitHub release notes, then publish.

New projects are reviewed by Modrinth's moderators before they go public, which can take a few days.
