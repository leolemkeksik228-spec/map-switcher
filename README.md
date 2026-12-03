# Map Swap (Fabric, Minecraft Java 1.21.11)

Press M to cycle map pictures: your PNGs one by one, then back to the real map.
Only your screen changes.

## Build
1. Install JDK 21.
2. Install Gradle 9.2.1 or a later 9.x (gradle.org/releases). This zip has no Gradle wrapper.
3. In this folder run:  gradle build
4. The mod is build/libs/mapswap-1.0.0.jar (not the "-sources" jar).

## Install
1. Install Fabric Loader for 1.21.11.
2. Put mapswap-1.0.0.jar and Fabric API for 1.21.11 in your mods folder.
3. Start the game once, then put PNG files in .minecraft/config/mapswap/
   (square images look best, e.g. 128x128 or 512x512).
4. Hold a map (or look at one in an item frame) and press M.

Rebind the key in Options > Controls > Key Binds.

## Notes
- While a picture is active, every map shows it, and map markers are hidden.
- Files are used in name order.
- Check a server's rules before using client mods on it.
