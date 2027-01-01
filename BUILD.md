# Building Tweakin-N

The build reads the tree `ffb2095e84e4978ab78fb95252cf1671377262bc` from the [upstream commit](https://github.com/sachingorkar102/Tweakin/commit/8921ad8ce28a8edaffae67273baaa0c982a41634). It applies the changes under `patches/` to a fresh copy in `.port/source-*/src/main/` and adds the Java files from this repository. It leaves the upstream checkout alone.

Each `.ed` file contains line edits in reverse order. The reader accepts append, change and delete commands. Paths under `patches/java/` are relative to `com/github/sachin/tweakin/`. Resource paths are relative to `src/main/resources/`.

For an offline build, supply an existing Git checkout that contains the pinned tree and a local copy of JetBrains annotations 26.0.2 from Maven Central.

```powershell
./build-paper.ps1 -Paper 'D:\Paper' -Original 'D:\Downloads\Tweakin-9.0.1.jar' -Upstream 'D:\src\Tweakin' -Annotations 'D:\Downloads\annotations-26.0.2.jar'
```

The script checks both input JARs by SHA-256. It compiles gameplay code from source. The original distribution supplies ACF, locales, MorePersistentDataTypes, compatibility classes and the WorldGuard flag base classes. Keep the upstream sources, server libraries and local builds out of Git.

## Language checks

Run `./lab-tests/build.ps1` after building the plugin. It checks both languages against the packaged JAR, verifies all 57 default switches and checks that custom item names and messages survive a language change. It then builds the separate test plugin without starting a server.

## Server tests

**The test plugin changes blocks, inventories and settings. Only run it on a disposable local world.** It is built separately with `./lab-tests/build.ps1`. The lab guard expects a dedicated server on `127.0.0.1:25589`, a `.noblecraft-lab` marker file and a world named `lab-world`. The test plugin writes to an area around 104, 80, 104 and places a block at cloud height.

Use a separate copy of the generated configuration. Stop the test server before preparing it.

- Enable all 57 tweaks and the individual recipe switches in `more-recipes/more-recipes.yml`.
- Set the chances for confetti creepers, poisonous potatoes and head drops to `1.0`. Set leaf decay duration to `1`.
- Use `lab-world|lab-world_nether` for the portal world pair. Set both height ranges in `storm-channeling` to `70-100`.
- Load the plugin and `.port/TweakinLab.jar` in the disposable server. Wait for `TWNQA PASS re-enable all 57`, stop the server and check the log with `node lab-tests/check.cjs path/to/latest.log`. Review other warnings separately.

The [checklist](lab-tests/checks.txt) records the behavior exercised for each switch. The 100 checkpoints include setup and cleanup. The water bucket test takes the anvil output and uses the survival item handling code. It ticks the cooldown tracker of the test player directly because the simulated connection does not tick.
