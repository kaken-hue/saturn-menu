# Saturn Menu (Fabric, Minecraft 1.21.11)

Press **7** in a world to open the red Saturn menu.

* Scroll (or press the < > buttons) to spin the ring. Buttons ride the ring; **Hand** starts hidden behind Saturn.
* **Hand** -> six 3D knives (Steel, Gold, Ruby, Emerald, Obsidian, Frost). Click one to turn it on: every sword
  becomes that knife. Click again (or "All knives off") to turn it off.
* **Z** (hold a sword) -> the active knife's trick: Steel Spin, Gold Flourish, Ruby Front Flip, Emerald Shake, Obsidian Slash Combo, Frost Frost Nova.
* **Settings** -> Swing Speed (idea from Fake Client, written from scratch).
* **Visuals** -> Info HUD with FPS and coordinates (idea from Fake Client's scoreboard module, real info only).
* **About** -> short credits page.

Pressing 7 also selects hotbar slot 7. Rebind either one in Options > Controls > Saturn Menu.

## Build with GitHub (nothing to install)
1. Make a free repository on github.com.
2. Upload EVERYTHING in this folder, including the hidden `.github` folder.
3. Open the **Actions** tab, wait for the green tick, download **Artifacts**.
4. Use `saturn-menu-1.0.0.jar` (not the -sources one). Put it in `.minecraft/mods` with Fabric API for 1.21.11.

## Build on your computer
Install JDK 21, then run `./gradlew build` (`gradlew.bat build` on Windows). The jar is in `build/libs/`.
