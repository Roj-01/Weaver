# Tools

- `gradle-plugin/` — game classpath, `weaverBuild`, `weaverStage`, `runClient`,
  `runServer`, `runDatagen`.
- `launcher/` — launches the client or dedicated server with the agent attached
  (`launch.ps1` on Windows, `launch.sh` on Linux and macOS).
- `fetch-game/` — downloads the 26.3 client, libraries, assets, and the real
  server jar (`fetch-server.ps1`, or `fetch-server.sh` which unpacks the server
  without starting it).
- `jdk.ps1`, `jdk.sh` — print the JDK 26 homes the scripts can use.
- `datagen/` — standalone data generator.
- `generator/` — creates a new mod project from the starter template.
- `installer/` — copies the agent and mods into a game directory.

The Gradle plugin is an included build:

```kotlin
pluginManagement {
    includeBuild("../../tools/gradle-plugin")
}
```

```kotlin
plugins { id("net.weaver.gradle") }

weaver {
    mainClass.set("com.example.MyMod")
    modId.set("my-mod")
    modVersion.set("1.0.0")
    minecraftVersion.set("26.3")
    gameDir.set(rootProject.file("work/game-26.3").absolutePath)
}
```

`gradle weaverBuild` produces the mod jar. `gradle runClient` and
`gradle runServer` launch the game with the agent and the built mod. Use
`-Pweaver.dryRun=true` to print the launch command without starting the game.

## Linux and macOS

The dedicated-server proof runs without PowerShell:

```bash
bash tools/fetch-game/fetch-game.sh --only meta,client,libs
bash tools/fetch-game/fetch-server.sh
# put eula=true in work/server-26.3/eula.txt once you accept https://aka.ms/MinecraftEULA
./gradlew :api-game:jar :core:agentJar
bash examples/proof/build.sh
bash examples/proof/run-server.sh
```

`run-server.sh` passes when the server prints `PROOF RESULT ok=true side=server`
and `GAME EVENTS PROOF RESULT ok=true`. `launch.sh` takes the same options as
`launch.ps1` in lower-case form (`--side`, `--server-dir`, `--mods-dir`,
`--wait-for`, `--timeout`, `--debug`, `--dry-run`, ...).
