# ColWater

ColWater adds colored water and glowing colored water to Minecraft Java Edition.

## Requirements

- Minecraft **26.4.1**
- [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or later
- [Fabric API](https://modrinth.com/mod/fabric-api) 0.170.0+26.4.1 or later for Minecraft 26.4.1
- Java 25

Place the ColWater and Fabric API jars in your Minecraft `mods` folder. Both the
client and server need the mod when playing multiplayer.

This update changes how fluids are registered to match Minecraft 26.4. Back up
existing worlds before opening them in a newer Minecraft version. Worlds from
1.19.3 have not yet been tested with this version of the mod.

## Mixing

When flowing green and yellow water meet, their contact becomes light-blue
water. The mixture retains the previous flow level and lasts while both colors
touch it. Sources are not consumed; after contact ends, the mixed water
disappears and any outgoing light-blue flow drains normally. No other color
combinations currently react.

## Building and development

Use a Java 25 JDK:

```sh
./gradlew build
./gradlew runClient
```

The built mod jar is in `build/libs/`. An optional client game test is available
with `./gradlew runClientGameTest`; it creates a temporary singleplayer world.

## License

See [LICENSE](LICENSE).
