# Legendary Weapons (Fabric, Minecraft 1.21.11)

## Build with GitHub (no installs)
1. Make a free GitHub account and create a new empty repository.
2. Click "uploading an existing file" and drag in everything inside this folder (including the hidden `.github` folder).
3. Open the repo's **Actions** tab, wait for the green check, open the run, and download **legendaryweapons-jar** from Artifacts. Unzip it to get the .jar.
4. If the run is red, open it, copy the error lines, and send them to Claude.

## Build on your own computer
1. Easiest: generate a blank Fabric 1.21.11 project at https://fabricmc.net/develop/template/ (Yarn, Java 21),
   then copy this project's `src/` folder over its `src/` and replace `gradle.properties` / `build.gradle` with these.
2. Or in this folder run `gradle wrapper --gradle-version 9.2.1`, then `./gradlew build`.
3. The jar is in `build/libs/legendaryweapons-1.0.0.jar`.

## Install (Aternos)
- Server: Fabric + Fabric API + this jar.
- Every player: Fabric + Fabric API + this jar (needed for the keybinds, textures and spear projectile).

## Controls
| Weapon | Key R | Key G | Other |
|---|---|---|---|
| Frostbite | 10 block upward lunge | - | hits = Slowness I, freeze every 60s |
| Void Walker | throw ender pearl (15s) | launch 15 blocks up | |
| Lifesteal Sword | - | - | +1 sharpness (max 7) and +1 heart per kill |
| Trident of All Enchants | cycle Loyalty / Riptide / Channeling | - | 10 damage, 0.6s swing |
| Legendary Spear | throw (60s, returns) | - | right click = lunge, hits = Wither + fire |

## Ritual
Place a Ritual Altar. Sneak + right click with an empty hand to choose a weapon, right click with materials to deposit them.
When complete the 10 minute ritual starts: Y is announced at 3:00, X at 6:00, Z at 9:00, weapon drops at 10:00.
Breaking the altar cancels the ritual and refunds the materials.

## Commands (op)
`/legendary give <weapon>`   `/legendary reset <weapon>` (use if a weapon is lost, e.g. falls in the void)
