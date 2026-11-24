# Weaver vs NeoForge vs vanilla: boot, memory, tick time

The same synthetic pack is loaded into Weaver and into NeoForge on one dedicated
server, and vanilla runs with no mods as the floor. Published results are in
[docs/benchmarks.md](../../docs/benchmarks.md).

## The pack

`gen-pack.py` writes N mods (120 by default) twice, once for each loader. Each
mod does the same work through its loader's own API:

| Per mod | Weaver | NeoForge |
|---|---|---|
| 8 items | `Registry.register(BuiltInRegistries.ITEM, ...)` | `DeferredRegister.Items.registerSimpleItem` |
| 4 blocks and their items | `Registry.register` of `Block` and `BlockItem` | `registerSimpleBlock`, `registerSimpleBlockItem` |
| A listener on every entity tick | `EntityTickEvent` | `EntityTickEvent.Pre` |
| A listener on block break | `BlockBreakEvent` | `BreakBlockEvent` |
| A listener on player join | `PlayerJoinEvent` | `PlayerEvent.PlayerLoggedInEvent` |

For 120 mods, that is 1,440 items, 480 blocks, and 360 listeners, 120 of which
run on every entity tick. Mod 1 prints how many times its listeners ran when the
server stops (`BENCH LISTENER CALLS`). That line shows the entity-tick
listeners really ran on both loaders.

## Running it

```bash
bash tools/fetch-game/fetch-game.sh && bash tools/fetch-game/fetch-server.sh   # the game, from Mojang
echo "eula=true" > work/server-26.3/eula.txt   # only if you accept https://aka.ms/MinecraftEULA
./gradlew :core:agentJar :api-game:jar
bash examples/bench/fetch-neoforge.sh          # NeoForge 26.3.0.113, checked by SHA-1
bash examples/bench/build.sh                   # the pack (120 mods per loader)
bash examples/bench/run.sh --runs 3            # about 4 minutes per server per run
bash examples/bench/soak.sh --hours 24         # the long run (Weaver by default)
```

`run.sh` runs vanilla, Weaver twice (first start without its boot cache, then a restart with it) and NeoForge in turn, three times. Each run:

1. Starts from a copy of one world. Vanilla generates it once, with the seed
   `weaver-bench`.
2. Times the boot from process start to `Done`.
3. Force-loads a 9×9-chunk area, builds a closed pen, and summons 400 cows in
   it.
4. Warms up for 60 s, then samples `/tick query` every 5 s for 120 s.
5. Runs a full GC, then records the used heap, the process RSS and a class
   histogram.

The results go to `out/results.csv` and `out/results.md` (medians).

All three servers run with the same JVM: JDK 26, G1, and `-Xms3G -Xmx3G` (a
fixed heap, so the used heap is comparable). They also run from the same
folder: `work/server-26.3`, which holds your `eula.txt`. For the run, the
script sets `server.properties` to a fixed seed, offline mode, no whitelist, no pausing when empty and
no watchdog, and restores it afterwards. The NeoForge run's `mods/` and
`config/` folders there are removed afterwards.

## What it does not show

- **Real mods.** Real mods do more work in their own code than these do, and
  that cost is the same on any loader. These numbers show what each loader adds
  around the mods.
- **Clients.** It does not measure rendering or client boot. The client tests
  under Xvfb use software OpenGL, so their frame times say nothing about a
  graphics card.
- **Other machines.** It measures one machine at a time. Run it on yours.
