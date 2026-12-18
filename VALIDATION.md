# CloverBadges 1.15.0 validation

Local runs on 18 December 2026 used Temurin 25.0.5.1 and the Gradle 9.9.4 wrapper. The production file was built against Paper API `26.4.build.71-alpha`. Two clean builds with the build cache disabled produced identical bytes. The second reused the configuration cache.

| File | SHA-256 |
| --- | --- |
| CloverBadges-1.15.0.jar | `b1c324cf8455978c27b29363adeb8920051d082da7cab026a9471c10bede0c2e` |
| Cardboard-26.4.1.jar | `518486d3156979914e6d65e08733d67fad05c4fbb6cbaf2622fc6ee3667ea8dc` |
| TAB.v6.3.0.jar | `cc3abae189503a34d4d70aa869a9d9e85f9b6328b55588d26c0fbb52bf2a2000` |

## Disposable servers

Each row used a separate world on loopback and the same production JAR. The two counts show successful assertions during the initial run and after a complete shutdown and restart. These include repeated checks of individual menu items.

| Minecraft server | Other plugins | Initial | Restart |
| --- | --- | ---: | ---: |
| Paper 26.4 build 71 alpha | None | 126 | 19 |
| Paper 26.4 build 71 alpha | PlaceholderAPI 2.12.3, TAB 6.3.0 | 131 | 24 |
| Fabric 26.4 with Cardboard 26.4.1 | PlaceholderAPI 2.12.3, TAB 6.3.0, UltraPermissions 5.6.21 | 133 | 25 |
| Paper 26.3 build 277 | None | 126 | 19 |
| Paper 26.3 build 277 | PlaceholderAPI 2.12.3, TAB 6.3.0 | 131 | 24 |
| Paper 26.2 build 110 | None | 126 | 19 |

The Fabric server used Loader 0.20.1 and Fabric API 0.169.4+26.4. Cardboard rejected the TextDisplay passenger on the disconnected test player. AUTO removed the unsuccessful display, selected ArmorStand and completed the movement and cleanup tests. Paper exercised both renderers.

## Upgrading and recovering data

The released [1.14.4 JAR](https://github.com/slyphmp4/CloverBadges/releases/tag/v1.14.4) created sample data on Paper 26.3 build 277. A copy of the CloverBadges folder and the expected test state went into a new Cardboard 26.4.1 server with 1.15.0. All 25 restoration assertions passed, including ownership, selected badges and colors, expired grants, formatting and placeholders.

Three additional cold starts on Paper 26.4 used a malformed copy of one player file at a time. CloverBadges refused to enable and left the damaged file byte-for-byte unchanged after shutdown for each of `players.yml`, `nickname-colors-data.yml` and `message-colors-data.yml`. A separate invalid `gui.yml` reload retained the previous in-memory configuration and the original invalid file.

## Coverage and limits

- Verified the production ZIP CRCs, all seven YAML resources, author `slyph`, `api-version: '1.16'`, Java 25 bytecode and isolation of the 61 plugin classes from the smoke fixture and dependencies.
- Compiled production and test sources against Paper APIs 26.2 build 110, 26.3 build 277 and 26.4 builds 64 and 71.
- Checked all three menus, Adventure item metadata and serialization, texture URL validation, local JSON parsing, badge ownership at click time, permission revocation and restoration, duration bounds, command suggestions and PlaceholderAPI output.
- The GUI checks call the menu manager with synthetic players. Live client clicks, TAB prefix and visibility changes for connected players, proxy traffic and an authenticated Minecraft-Heads lookup remain unverified. These checks cover specific regressions and do not certify the absence of other bugs.
- Offline-mode test servers logged Mojang service lookup warnings. The invalid reload and Cardboard fallback warnings were expected. No production world or player files were used.

GitHub Actions runs the Paper cases. The Fabric, migration and damaged-file startup checks were separate local runs. See the [build and test commands](README.md#compatibility-checks).
