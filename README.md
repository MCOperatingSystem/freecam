# Freecam

A client-side Fabric mod that lets you fly the camera around, even through walls, while your
player stays where it is. Nothing about the camera is sent to the server.

Minecraft 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3 and 26.4. Requires Fabric API.

- **F4** turns it on and off (change the key in Controls).
- The movement keys fly, jump goes up, sneak goes down, and sprint goes 2.5 times faster.
- The scroll wheel changes the speed.
- It turns itself off when your player gets hurt, dies or changes dimension.

The camera can go as far as your render distance around your player, because the server only
sends the chunks there. Some servers count freecam as cheating, so check their rules.

Settings are behind the settings button in Mod Menu (saved in `config/freecam.properties`): speed, flying
through blocks, turning off when hurt, and whether clicking still works while flying.

## Building

`./gradlew build` builds a jar for every Minecraft version into `versions/<mc>/build/libs`
(JDK 25). `./smoketest.sh 26.3 1.21.11` starts the game headless, flies around in a real world
and checks what happens (src/gametest). Every merge to `main` publishes a release with all jars
and `builds.json`.

## License

GPL-3.0-or-later
