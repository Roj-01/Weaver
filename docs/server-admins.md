# For server owners

These are the Weaver features made for people who run servers. None of them
needs a mod, and none of them is in NeoForge.

| Feature | What it does | Default |
|---|---|---|
| [Mod sync](#mod-sync) | Players who join without your mods get them from your server, after agreeing | Off (turn it on) |
| [`/weaver lag`](#weaver-lag-which-mod-costs-the-tick) | Says which mod costs how much of each tick | Always there, costs nothing until you run it |
| [Safe mode](#safe-mode-a-mod-that-breaks-the-start) | A mod that keeps the server from starting is left out of the next start | On |
| [Crash suspects](#crash-reports-name-the-mod) | Crash reports and the log name the mod behind a crash | On |
| [Boot cache](#boot-cache) | A restart with the same mods skips most of the mixin work | On |

## Mod sync

See [network: mod sync](network.md#mod-sync-getting-a-servers-mods-while-joining).

In short: set `serve-mods=true` (and, if you want, `serve-configs=true`) in
`weaver-sync.properties`. A player missing your mods then sees the list, agrees,
downloads the files (each checked by SHA-256), restarts, and joins.

## `/weaver lag`: which mod costs the tick

```text
/weaver lag            profile for 10 seconds
/weaver lag 30         profile for 30 seconds (1 to 120)
/weaver lag stop       stop early and print what was measured
```

**Who can run it:** operators (gamemaster level), or the server console.

**What it measures, per mod, in milliseconds per tick:**

- **Events:** the mod's event listeners. Each listener is timed, and the time
  goes to the mod whose jar holds the listener.
- **Entities:** ticking the entities whose type the mod registered.
- **Block entities:** ticking the block entities whose type the mod registered.

The report goes to whoever ran the command and to the log (`[weaver] LAG`
lines):

```text
Weaver lag report: 200 ticks in 10.0 s, average tick 12.72 ms (of 50)
mod: ms per tick (events + entities + block entities), share of the average tick
minecraft: 9.166 ms (0.000 + 9.161 + 0.006), 72.0%
bench_m068: 0.056 ms (0.056 + 0.000 + 0.000), 0.4%
...
```

- **Nothing is counted twice.** Listener time spent inside an entity's tick
  counts for the listener's mod, not for the entity's.
- **Vanilla content shows as `minecraft`.**
- **Cost:** when no profile runs, it costs one check per event post and per
  tick. While a profile runs, timing every listener and tick makes the server a
  little slower; the report includes that cost.

## Safe mode: a mod that breaks the start

If a mod crashes the server while it starts, Weaver names the mod and leaves it
out of the next start. The server comes up, and the log says what happened:

```text
[weaver] CRASH SUSPECT mod=crashtest version=1.0.0 how=mixin net.weaver.crashtest.mixin.BootstrapMixin at=... context=server-start during-boot=true
... next start:
[weaver] SAFE MODE the last start crashed in mod=crashtest version=1.0.0 reason=... action=skip-until-its-jar-changes
[weaver] SAFE MODE skipped mod=crashtest jar=crashtest.jar ...
```

- **Mods that need it:** mods that require the skipped mod are rejected for a
  missing dependency, as always.
- **How it comes back:** the mod is loaded again as soon as its jar changes (you
  update it). To bring it back now, delete its line from
  `<data>/safe-mode/skipped.txt`.
- **Turning it off:** `-Dweaver.safeMode=off`.
- **Only start crashes count.** A crash after the server is up only gets named
  in the log and the crash report; the mod stays.
- **When no mod is named, nothing is skipped.** A crash whose stack only shows
  the game, with no mod named in the error, leaves every mod in.

Tested with `examples/safe-mode-proof`: a mod whose mixin throws at the start of
`Bootstrap.bootStrap`.

## Crash reports name the mod

Every crash report gets a `Weaver suspects` line. The log gets a
`[weaver] CRASH SUSPECT` line. Weaver finds the mod in this order:

1. The first stack frame from a mod's jar.
2. A method that a mod's **mixin** added to a game class. A plain stack trace
   shows only the game class there. Mixin marks those methods with
   `@MixinMerged`, which names the mixin, and Weaver finds the mod from the
   mixin's jar.
3. A loaded mod's id used in the error message, as a namespace (`mymod:thing`)
   or in a translation key (`itemGroup.mymod`). This covers crashes where the
   game rejects something a mod registered.

## Boot cache

Weaver keeps the classes its mixins changed in `<data>/cache/mixin`. A restart
with the same mods reuses them instead of running Mixin again.

**When the cache is replaced:** it is keyed by everything that decides the
result: the Weaver build, every mod jar, the Mixin version, the side, the Java
version, and every mixin config with its classes. Any change starts a new cache
and deletes the old one. Each entry is also checked against its SHA-256 when
read.

**Classes that are woven again every start:**

- classes whose result depends on the start itself (methods Mixin renames with
  a per-start id, or helper classes Mixin generates);
- classes whose configs have a Mixin plugin;
- classes that failed or partly failed.

**Turning it off:** `-Dweaver.mixin.cache=false`.

**Measured:** the server proof (Weaver's 320 event mixins plus the proof mod's
mixin) spends 1.4 to 1.5 s in Mixin on a first start and about 0.6 s on a
restart. 239 of 242 woven classes come from the cache. See
[benchmarks](benchmarks.md) for whole-server numbers.

After boot, Weaver also drops its boot-only caches: about 7 MB of class bytes
Mixin read while arming, and the class names it recorded to answer "is this
class loaded yet?".
