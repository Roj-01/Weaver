# Release notes: 2.3.3

Weaver 2.3.3 is a release for **mod developers, server owners, and testers**.
It is early software: read the limitations before running a public server. The
loader now hands a server's mods to joining players, profiles per-mod tick
cost, and keeps a mod that breaks the start from stopping the server.

## The API is frozen

Since 2.3.2 the API is stable: a mod built against it keeps linking
and working on every later 2.x release. Additions are allowed; removals and
changes are not, and the gate checks that against a recorded baseline (4789
types and members at 2.3.2). Entry points Weaver itself calls are
marked `@Internal` and are not part of it. See
[API stability](api-stability.md).

## Changes in 2.3.3

- **69 events NeoForge does not have** ("beyond NeoForge", batches 8 to 8d): leaves
  decay, blocks burning, fire spreading, ice and snow melting, grass decaying
  and spreading, farmland drying, sponges, dispensers and droppers, hopper
  moves, TNT priming, bells, falling blocks starting and landing, sign edits,
  weather changes, ice and snow formed by weather, the server-list status,
  entities set on fire, fireworks, item stacks merging, vehicle damage and
  breaking, paintings and item frames breaking, egg hatching, mobs picking up
  items, love mode, wool regrowing, charged creepers, piglin bartering,
  merchant trades, food gained, exhaustion and durability loss; then
  composters, furnace fuel, raids starting, waves and endings, natural
  lightning, experience bottles, villager professions and restocks, allay
  duplication, elytra gliding, Mending, recipe unlocks and kicks; then
  shearing, cauldron levels, furnace and campfire results and item frames;
  then brewing fuel, cook times, block-interaction loot, crafters, beehives,
  vaults, container loot, hanging items, splash and lingering potions, sheep
  dyeing, creeper lighting, door breaking, endermen, beacons, book edits,
  sprinting, sneaking and armor stands. See
  [hooks](hooks.md#beyond-neoforge-batch-8). API additions only (467 lines
  recorded in the baseline).
- **49 more beyond NeoForge** (batch 9, 118 in all): lectern books and pages,
  copper weathering, waxing, tool block transforms (stripping, scraping, paths,
  tilling), concrete hardening and snow golem trails, coral dying, turtle and
  sniffer eggs hatching and turtle eggs trampled, sculk sensors, shriekers,
  warden summons and catalysts, trial spawner mobs, rewards and omens, jukebox
  songs, respawn anchor charges, redstone dust power, dragon egg teleports,
  lighting fires (flint and steel, fire charges, lava, lightning), anvils
  wearing out, fishing bites, catches and pulls, bucket filling and emptying,
  picking up arrows and tridents, riptide, firework boosts, loom, stonecutter
  and cartography results, lodestone compasses, spectating, resource pack
  answers, area effect clouds, golem and wither building, the wandering trader,
  new maps, world border changes, structure starts, world clock changes, end
  portals opening, end gateway teleports, ender dragon phases, warden anger,
  mount jumps, goat rams and armadillo scutes and rolls; `BlockFadeEvent` gets
  a `CORAL_DEATH` cause. See [hooks](hooks.md#beyond-neoforge-batch-9). API
  additions only (360 lines recorded in the baseline).
- **11 more** (batch 10, 129 in all): lightning cleaning copper, enchantment
  effects replacing blocks (Frost Walker and data-driven ones), sculk spreading
  and growing, bundle inserts and removals, chiseled bookshelves, finished
  brushing, decorated pot inserts and shattering, creaking spawns, resin
  growth and copper golems moving items. `RedstoneWirePowerEvent` now fires
  with the experimental redstone too. See
  [hooks](hooks.md#beyond-neoforge-batch-10). API additions only (93 lines).
- **5 more** (batch 11, 134 in all): sniffers digging up seeds, wind charges
  bursting (thrown or from a breeze), mace smash damage, vault keys (with a
  way to reward a player again) and ominous item spawners. See
  [hooks](hooks.md#beyond-neoforge-batch-11). API additions only (43 lines).
- **19 more** (batch 12, 153 in all): dried ghasts getting wet and hatching
  ghastlings, copper golems turning into statues and back, shelves, spear jabs
  and charges, Lunge and other enchantment pushes, leashes tied, untied and
  snapping, babies growing up, golden dandelions, spawn variants (cows, pigs,
  chickens, wolves, cats, frogs, zombie nautiluses), deflected projectiles,
  conduits turning on, giving Conduit Power and attacking, goat horns, copper
  bulbs, big dripleaves, panda sneezes and saddles, armor and harnesses put on
  mobs. See [hooks](hooks.md#beyond-neoforge-batch-12). API additions only
  (148 lines).
- **For server owners** (see [server owners](server-admins.md)):
  - **`/weaver lag`** profiles every mod for a few seconds. It reports
    milliseconds per tick for each mod's event listeners, entities and block
    entities, with nothing counted twice. It costs one check per event or tick
    when not running.
  - **Safe mode:** a mod that crashes the start is named and left out of the
    next start. It comes back when its jar changes. `-Dweaver.safeMode=off`
    turns this off. `examples/safe-mode-proof` checks it on a real server.
  - **Crash reports name the mod** (`Weaver suspects`). Weaver looks, in order,
    at:
    - stack frames from mod jars;
    - methods a mod's mixin added to game classes (through `@MixinMerged`);
    - a mod id used in the error message.
  - **Boot cache:** woven classes are kept in `<data>/cache/mixin`, keyed by
    the Weaver build, the mod jars, the Mixin version and every config. A
    restart reuses them. The server proof spends 1.4 to 1.5 s in Mixin on a
    first start and about 0.6 s on a restart. `-Dweaver.mixin.cache=false`
    turns it off.
  - **Less memory after boot:** the boot-only class-byte cache (about 7 MB) and
    the recorded class names are dropped once boot completes.
  - **Measured against NeoForge 26.3.0.113** with the same 120 mods (see
    [benchmarks](benchmarks.md)):
    - a Weaver restart boots 2.8 s sooner and a first start 1.9 s sooner;
    - ticks are about 0.8 ms faster;
    - NeoForge's live heap is 8 to 12 MiB smaller.

- **Mod sync: a server can hand players its mods.** Neither vanilla nor
  NeoForge can do this: they name the missing mods and stop. When a Weaver
  server's mods differ from a joining player's, it can offer its own jars and
  config files over the game connection.
  - The player sees the list with sizes and decides.
  - Each file is checked against its SHA-256 and staged.
  - On the next start, Weaver installs the files before loading mods. Replaced
    jars go to `mods-disabled/` and replaced configs are backed up.
  - Sharing is off until the owner turns on `serve-mods` or `serve-configs` in
    `weaver-sync.properties`.
  - Declining, or a server that shares nothing, leaves the join exactly as it
    was.
  - Tested with real clients and a real server on Linux: decline, accept,
    restart and join, and an upgrade from another version.

  See [network](network.md#mod-sync-getting-a-servers-mods-while-joining).
- **Linux end to end:** the two-process multiplayer test has a Bash twin
  (`examples/multiplayer/run.sh`) that runs real clients under Xvfb with Mesa
  software OpenGL. All eight checks pass on Ubuntu 24.04. `launch.sh` and
  `launch.ps1` take extra JVM options (`--jvm-arg`, `WEAVER_JVM_ARGS`). See
  [compatibility](compatibility.md#linux-and-macos).
- **CI matrix:**
  - The build and unit tests run on Linux, Windows and macOS.
  - Opt-in jobs download the game from Mojang and run the real server proof on
    Linux and Windows. The Linux job also runs the multiplayer and mod sync
    test with real clients. They run only when the repository owner sets
    `WEAVER_ACCEPT_MINECRAFT_EULA`.
  - A `gpu` job runs the client tests on self-hosted machines with real
    graphics cards (`WEAVER_GPU_RUNNERS`).
- **Event dispatch is faster.** `EventBus` counts listener calls once per post
  instead of once per listener, and it skips the filter call for listeners
  that have no filter. With 120 listeners, a post costs about 7 ns per listener
  instead of 12 (microbenchmark on JDK 26). It matters for events fired per
  entity per tick. The statistics are the same after each post.
- **Benchmarks against NeoForge:** `examples/bench` builds the same 120-mod
  pack for Weaver and NeoForge 26.3.0.113 and measures boot time, heap, RSS and
  tick time on one server. `soak.sh` runs a long session. Results and caveats
  are in [benchmarks](benchmarks.md).
- **Mixin configs: `injectors` is read.** The parser looked up a key literally
  named `injectors.defaultRequire`, so a config's `injectors` object was never
  checked; a malformed one (not an object, a `defaultRequire` that is not a
  whole number of 0 or more) now rejects the config with a reason, and a
  missing custom injection point class is reported (`MIXIN CONFIG WARN
  reason=injection-point-missing`). The handler audit used 1 for a config that
  declares no `defaultRequire`; Mixin's default is 0, so handlers Mixin treats
  as optional are no longer reported as absent.
- **Boot:** "is this class loaded?" no longer scans every loaded class per
  question (`LoadedClassIndex`); a server boot asks it about 450 times.
- **Linux and macOS scripts:** `tools/jdk.sh`, `tools/launcher/launch.sh`,
  `tools/fetch-game/fetch-server.sh`, `examples/proof/build.sh` and
  `examples/proof/run-server.sh` run the dedicated-server proof without
  PowerShell. The server fetch does not accept the Minecraft EULA for you.
- **Proof fixes:** the proof position comes from the terrain generator instead
  of the live heightmap (blocks a run left behind moved every position and made
  a world pass only once), the proofs wait for the area's entities to load
  before spawning into it, the biome data-map check follows the biome at the
  proof position instead of assuming a forest, and the `/spreadplayers` check
  searches 64 blocks and reports an ocean spawn with nowhere to go as
  audit-only instead of failing. The proof forces the chunks around its
  position while it runs (nothing keeps their entities loaded on a server
  without players; entities added there were invisible to lookups) and
  releases them after. The experience bottle check counts merged experience
  orbs (vanilla raises an orb's count instead of adding a second orb, so the
  sum came out short now and then). Checked on many fresh worlds.

### Verified for 2.3.3

- **Unit tests:** 1,061 passed (`api` 326, `core` 549, `api-game` 186) against
  the real Minecraft 26.3 classpath; 0 failures.
- **Dedicated-server proof:** `GAME EVENTS PROOF RESULT ok=true checks=621`,
  `PROOF RESULT ok=true side=server checks=20`, and 272 mixin-applied checks;
  0 failures.
- **API baseline:** 5,930 lines, additions only; no removals and no descriptor
  changes.
- **Licenses:** `LICENSE`, `NOTICE`, and `README-LICENSE.md` are byte-identical
  to the 2.3.2 source on GitHub (LGPL-2.1-only); no legal files were changed.
- The client and two-process multiplayer proofs were not rerun for this build;
  the macOS game run and a 24-hour soak remain unrecorded.

## Changes in 2.3.2

- **`weaver-nf`, the NeoForge-shaped library.** `net.weaver.nf` ships in the
  agent `lib`: NeoForge's class names and shapes for registration, config,
  packets, entity data, multipart entities, biome modifiers, and client
  registrations, built on Weaver's API. It takes the place of the per-mod `nf`
  copies. Its `DeferredHolder` is the registry's own holder for registries
  without intrusive holders, which fixes attribute and effect lookups that
  missed the copies' holders. See [the library](nf.md).
- **API additions** (recorded in the baseline, now 4807 lines):
  `EnvironmentRenderers` (per-dimension sky, clouds, weather),
  `BlockEntityValidBlocks`, `ModPacks.addExtraPack`, and a self-sizing
  `PartEntity(parent, name)` constructor.
- Mod ids no longer trip the data fixer schema check in development runs.
- The shared class space (experimental) defines `net.weaver.nf` classes
  itself, like `api-game`, so the library sees the game there too.
- **Fixes found by porting the AOSO mods onto `weaver-nf`:**
  - **`EntityAttributes.register` waited for nothing.** It ran at once, while the
    mod's entity types and vanilla's attributes were still unbound, so a mod that
    registered from `onInitialize` failed to load (`unbound value
    minecraft:max_health`). Registrations now wait for the first common setup, as
    NeoForge's event fires after the registries are filled.
  - **`ClientKeys` before the options existed.** A key registered from
    `onClientSetup` threw, because the game makes its options later. Keys now wait
    for the options, get their category, and read the binding saved in
    `options.txt`.
  - **`PersistentData` on death.** It copied the whole tag to the respawned
    player. It now copies only the `PlayerPersisted` sub-tag, as NeoForge does.

Tested with the full gate (`tools\verify-ci.ps1`, 19/19): 1,015 unit tests,
and the dedicated-server proof at 294 checks, among them a mod written the
NeoForge way against `weaver-nf` (holders, codecs, config, persistent data and
what a respawned player keeps, attributes registered from `onInitialize`,
multipart parts, a `neoforge:add_spawns` file). Not yet covered by a test:
`weaver-nf` packets, complex spawn data, client commands, and the sky,
cloud, and weather renderers (their mixins load in the client proof). The
`ClientKeys` fix was checked by reading the code, not by a test.

## Changes since earlier previews

Sixteen NeoForge mods were ported to Weaver; these are the gaps they found,
now closed in Weaver itself (on top of the entity APIs, raw mouse events,
structure modifiers, instancing, and stable mod worlds already added):

- **A cancelable death.** `LivingDeathEvent` (`api-game`, `.living`) fires at
  the start of `LivingEntity#die` and `ServerPlayer#die`; canceling it skips
  the death. `LivingEntityDeathEvent` and `PlayerDeathEvent` stay
  observation-only.
- **A respawn event on the new player.** `PlayerRespawnedEvent` (`.player`)
  fires when `PlayerList#respawn` is done, with the player that plays on.
  `PlayerRespawnEvent` still fires earlier, on the old player.
- **A dying player's items in `LivingDropsEvent`.** His inventory and what he
  wears are in `drops()`, as in NeoForge.
- **Larger saved data.** An attachment declared `sync(CapabilitySync.NONE)`
  is saved with its holder and never sent, so it may declare up to 1 MiB
  (others keep 16 KiB); entities, block entities, levels and chunks hold up to
  2 MiB of Weaver data in all. Item stacks keep their 16 KiB limits.
- **Readable mod failures.** A mod that fails to load, initialize or handle an
  event now logs its stack trace and causes under the one-line summary, not
  only the exception's name.
- **Hiding parts of the HUD.** `HudLayerRenderEvent` with the
  `VanillaHudLayers` ids leaves out any part of the game's HUD (hearts, food,
  hotbar, crosshair, chat, ...) or another mod's `HudRenderRegistry` listener.
- **Stopping or replacing a screen before it opens.** `ScreenOpeningEvent`.
- **Critical damage.** `CriticalHitEvent#setDamageMultiplier`.
- **Render pipeline modifiers.** `PipelineModifiers` and `RenderPipelineCopy`
  change the pipelines the game draws with while a modifier is pushed (shader
  swaps, defines, blending).

An earlier preview was built and its unit tests (1,021) run on Linux. There the
dedicated-server game-events proof passed 254 checks, including the new ones;
two checks that depend on the test world's terrain (a forest at spawn, room
for `/spreadplayers`) failed the same way with the earlier preview on the same world.
The new events were also driven in a client with a test mod, and the sixteen
ported mods ran together on the new agent. The Windows release gate
(`tools\verify-ci.ps1`) was not run for that preview.

Version: build `2.3.3`, binary API `2.1.0`, feature level `2.2`
(see [compatibility](compatibility.md) for what those numbers promise).

## What is in it

**The loader.**

- A Java agent that discovers, orders, and loads mods into one shared class
  space.
- Mixin and access transformers.
- Mod metadata, dependencies, and side policies.

See [architecture](architecture.md).

**Game events.** All 267 event types NeoForge offers have a Weaver event; the
9 level render stages are the ten draw stages of `LevelDrawRegistry`. That is about 580 hook points: 59
core game hooks and about 520 mixin injection points. They cover:

- living entities and combat;
- players;
- blocks and the world, including mob griefing at all 38 vanilla sites;
- menus;
- the client (input, rendering stages, screens, sound, chat);
- registration-time events.

What the partly covered ones lack is in [hook inventory](hook-inventory.md).

**Systems for mod authors.**

| System | What it does | Docs |
|---|---|---|
| Registries | Vanilla registries plus `DeferredRegister`, tags, and data-driven Weaver registries loaded from data packs and synced to clients | [registry](registry.md) |
| Conventional tags | Vanilla entries of the shared `c:` tags (ingots, ores, dyes, storage blocks, water, ...) in Weaver's own built-in pack, so mods find each other's materials | [registry](registry.md#conventional-tags) |
| Load conditions | Data files skipped unless their conditions hold (mod loaded, item exists, and/or/not); NeoForge, Forge, and Fabric condition files work unchanged | [registry](registry.md#load-conditions) |
| Mod jars as packs | Each mod's `data/` and `assets/` load as built-in packs, just above vanilla | [registry](registry.md#mod-jars-as-packs) |
| Creative tabs | Mod tabs on their own pages; a builder mod code can compile against | [registry](registry.md#creative-tabs) |
| Capabilities | Typed values on item stacks, entities, block entities, chunks, and levels. Saved with the world, copied on respawn (`copyOnDeath`), optionally synced; attached on first use, versioned with migration, and requested from the client with a server check | [capabilities](capabilities.md) |
| Extensions | `BlockExtension`, `ItemExtension`, and `EntityExtension`: climbing, friction, plant soil, explosion resistance, fire sources, sticky blocks, redstone connection, dropped item lifespan and ticking, piglin currency, sneak-use, undroppable items, re-equip animation, farmland trampling, powder snow, shearing with any item (`ItemAction.SHEAR`), trapdoor ladders, flammability, swing and attack cancel, mining progress, crafting remainders, custom item entities, mob path types, enchanting power, block particle effects, beacon colors, stopping item use, harvesting by position, entity tracking, standing riders, hotbar names, fluid overlays, block sounds by position, neighbor face hiding, item arm poses and added poses, custom armor models | [extensions](extensions.md) |
| Extensible enums | New constants for vanilla enums from `META-INF/enumextensions.json`, in `values()`, `valueOf`, codecs, and id maps | [enums](enums.md) |
| Entities | Attributes and spawn rules for any type, multipart entities, incoming damage changes, cancelled spawns | [entities](entities.md) |
| Fluid types | Swimming, drag, drowning, currents, fog, and bucket sounds for modded fluids; state ids and caches for modded blocks and fluids | [fluids](fluids.md) |
| Lookups | Item, fluid, and energy handlers on blocks, entities, and stacks; vanilla containers and cauldrons included; buckets through `FluidContainers` | [lookups](lookups.md) |
| Loot, biome, and structure modifiers, data maps | Data pack files that change loot, biome features and spawns, and structures (biomes, mobs inside, step, terrain) without replacing vanilla files; per-entry registry values | [world modifiers](world-modifiers.md) |
| Game tests | Tests registered from code, run headless by `weaverGameTest`, JUnit-style report | [game tests](gametest.md) |
| Networking | Channels over the game connection. A join check refuses missing or mismatched mods and mismatched registries, before world data, with a readable reason | [network](network.md) |
| Config, commands, client | Typed config with sync and a generated in-game settings screen (translated labels), a Mods list on the title screen and pause menu, client commands, raw mouse events, sending to the players that see an entity, Brigadier commands with permissions, and client registries (keys, screens, HUD, rendering, ten draw stages, GPU instancing, guide screens, item tints, custom model loaders, block entity renderers, machine and contraption rendering) | [config](config.md), [commands](commands.md), [client](client.md) |
| Toolchain | Gradle plugin (`weaverBuild`, `runClient`, `runServer`, `weaverGameTest`, jar-in-jar), project generator, installer, datagen | [toolchain](toolchain.md) |

Start with [getting started](getting-started.md).

**Robustness.** A full audit fixed about thirty ways a broken mod, a hostile
peer, or an odd setup could crash the game or lose data: one bad mixin config or
jar no longer stops the boot, listener values are validated before vanilla uses
them, log floods are throttled, world saves survive failing mod data, a crash
shield keeps one failing entity, block entity, world-generation feature,
renderer, or screen from stopping the game (it is suspended or skipped and
reported), each mod's problems are summarized in the log and in crash reports,
and the launcher passes vanilla's native-stack flag (it removed random client crashes on
the test machine) and works from folders with spaces. The list is in
[hooks: what a broken mod can no longer take down](hooks.md#what-a-broken-mod-can-no-longer-take-down).

## How it was tested

The release gate is `tools\verify-ci.ps1`. Its 19 steps:

- build with and without the game;
- unit tests (1,061 in `api`, `core`, and `api-game` on the 2.3.3 run; the
  gate also runs the Gradle plugin and `sync` tests);
- a dedicated-server proof with 621 in-game checks on 2.3.3;
- a client proof in a single-player world;
- game tests (`examples/gametest`);
- a two-process multiplayer test (`examples/multiplayer`);
- performance budgets, the patcher, and hygiene checks.

The multiplayer test runs a dedicated server and separate clients over
`127.0.0.1`:

- a matching client joins, and registries, data maps, a capability, and a
  channel all arrive over the network;
- a client with an extra item, another mod version, or no mod is refused
  with the right reason.

## Known limitations

- **Tested environments.** Windows 11 with JDK 26, Minecraft 26.3, and an
  NVIDIA RTX 5070 Ti; Ubuntu 24.04 for the server proof and the two-process
  client test (Xvfb/Mesa); and a 2-vCPU cloud VM for the benchmarks. CI builds
  on Linux, Windows, and macOS. No macOS game run, no other GPU, and no server
  across a real network have been recorded.
- **Client crashes on the test machine.** The client used to die now and then
  with a native access violation and no `hs_err` file. The launcher now passes
  vanilla's `-XX:StackShadowPages=32`, and no such crash has happened since, but
  that is a handful of runs on one machine, not proof. A JVM crash file is now
  written next to the log if it happens again.
- **Few real mods yet.** Besides the test mods written alongside Weaver,
  sixteen real mods (the AOSO family, Kazanov, Aosium, and others) have run on
  it together. Porting more will find more gaps in the APIs.
- **Versions on join.** The join check needs the same version of each shared
  mod unless the mod declares `compatibleVersions`.
- **Not compatible with NeoForge or Fabric mods.** Weaver has its own API.
  Code written the NeoForge way ports by moving to `weaver-nf`
  ([the library](nf.md)); NeoForge's event bus (`NeoForge.EVENT_BUS`) is not
  part of it yet.
- **Distribution.** The loader feed is served from the Weaver site; there is no
  Minecraft Launcher, Prism, Modrinth, or CurseForge integration. Games start
  through `tools/launcher/launch.ps1` or the Weaver Hub.
- Each guide's Limitations section lists the rest; for example, biome
  feature changes need a restart.

## Reporting problems

Include:
- the game log and `weaver` lines from it;
- the `[weaver] MOD READ` lines (your mod list);
- what you expected.

For a join refusal, include the reason the client showed and the server's
`NETWORK BRIDGE` lines.
