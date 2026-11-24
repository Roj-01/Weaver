# Benchmarks: Weaver, NeoForge and vanilla on one server

These measurements compare what each loader adds to a dedicated server: the
same synthetic pack of 120 mods on Weaver and on NeoForge 26.3.0.113, with
vanilla 26.3 and no mods as the floor. The harness, the pack and how to run it
on your own machine are in [`examples/bench`](../examples/bench/README.md).
Run it on your hardware before you decide anything. These numbers come from one
small cloud machine.

## Results

These numbers include the changes described in
[What changed in Weaver because of this](#what-changed-in-weaver-because-of-this).

| Server | Boot to "Done" (wall, s) | ms per tick, mean | P95 | Heap after full GC (MiB) | Process RSS (MiB) |
|---|---|---|---|---|---|
| vanilla, no mods | 13.5 | 7.34 | 10.20 | 276 | 2327 |
| **Weaver**, 120 mods, restart (boot cache warm) | **15.8** | 8.60 | 12.45 | 300 | 2381 |
| **Weaver**, 120 mods, first start (no boot cache) | 16.7 | **8.47** | **12.00** | 304 | 2391 |
| NeoForge, 120 mods | 18.6 | 9.35 | 12.94 | **292** | **2375** |

- **How to read it:** each value is the median of 3 runs, and the bold value is
  the best of the loaders.
- **Run order:** runs alternate vanilla, Weaver (first start), Weaver
  (restart), NeoForge, so slow drift on the machine hits all of them alike.
- **Every run:**

  | Run | Weaver, restart: boot / ms per tick | Weaver, first start: boot / ms per tick | NeoForge: boot / ms per tick |
  |---|---|---|---|
  | 1 | 15.8 s / 8.19 | 16.7 s / 8.47 | 21.6 s / 9.35 |
  | 2 | 15.2 s / 8.81 | 16.7 s / 8.64 | 18.6 s / 8.91 |
  | 3 | 16.0 s / 8.60 | 17.5 s / 8.12 | 18.2 s / 10.11 |

The run measured, for each server:

- **Load:** 400 cows in a closed pen in 81 force-loaded chunks, with 120
  entity-tick listeners (one per mod). Mod 1 counted about 1.5 million listener
  calls per run on each loader, so both did the same work.
- **Tick time:** `/tick query` was sampled every 5 s for 120 s, after a 60 s
  warm-up. Server pausing is turned off for the run. 26.3 stops ticking 60 s
  after the last player leaves, which would freeze an empty test server.
- **Memory:** read after a full GC (`jcmd GC.run`). Heap is the used heap; RSS
  is the whole process.

### What the numbers say

- **Boot:**
  - A Weaver restart reaches "Done" about 2.8 s before NeoForge; a first start
    about 1.9 s before. Weaver was ahead in every run, both ways.
  - Over vanilla, a Weaver restart costs about 2.3 s, a first start 3.2 s, and
    NeoForge 5.1 s.
  - The boot cache saves about 0.9 s per restart.
  - What is left on a first start:
    - about 0.9 s of Mixin preparing the 320 event mixins;
    - 0.25 s of Mixin's boot;
    - the weaving.
- **Tick time:**
  - Weaver adds 1.1 to 1.3 ms per tick to vanilla here, and NeoForge about 2.0
    ms. Both pay for the same 48,000 listener calls a tick (400 cows × 120
    listeners).
  - All six Weaver runs were faster than the NeoForge run they were paired
    with.
  - The spread between runs of the same server (up to 1.2 ms) is close to the
    gap, so "faster" holds on this machine, by a small margin.
- **Memory:**
  - NeoForge's live heap is still smaller, now by 8 to 12 MiB (292 vs 300 to
    304; it was 18 MiB before the after-boot trims). Weaver holds about 24 MiB
    more than vanilla.
  - Most of the rest is Sponge Mixin's own state for the 321 mixins: the
    `ClassInfo` cache and each mixin's class tree, which Mixin keeps for
    classes still to come.
  - The process RSS is about the same for both.

## What changed in Weaver because of this

The first measurements showed where Weaver was weaker. Each fix was measured
again:

- **Event dispatch** (tick time):
  - **Problem:** a CPU profile (JFR CPU-time sampling) put 14% of the server
    thread in `EventBus.dispatch`. Every listener call made an atomic increment
    of the bus statistics, and called the listener's filter even when the
    filter accepts everything.
  - **Fix:** calls are counted locally and added once per post, and listeners
    without a filter skip the filter call.
  - **Result:** in a microbenchmark with 120 listeners on JDK 26, a post went
    from about 12 ns per listener to about 7 ns. The listener's own work is
    part of both numbers.
- **Boot cache** (boot time): Weaver keeps the classes its mixins changed on
  disk, keyed by everything that decides them, and a restart reuses them. In
  the server proof, Mixin's time went from 1.4 to 1.5 s to about 0.6 s, with
  239 of 242 classes from the cache. See
  [server owners: boot cache](server-admins.md#boot-cache).
- **After-boot trims** (heap): once boot completes, Weaver drops the class
  bytes Mixin read while arming (about 7 MB) and the class names it recorded
  to answer "is this class loaded yet?". That is about 10 MiB of live heap.

## The test machine and its limits

- **Machine:** a cloud VM with 2 vCPUs (Intel Xeon @ 2.10 GHz) and 7.7 GiB of
  RAM. The kernel is Linux 6.18, and the JDK is Temurin 26.0.2.1 with G1 and
  `-Xms3G -Xmx3G`.
- **Noise:** two cores is very little for a Minecraft server, and the VM
  shares its host. Runs of the same server varied by up to 1.7 ms per tick.
  Treat differences under about 1 ms per tick as noise. The medians of 3 runs
  are what is reported.
- **Not measured:**
  - **A 24-hour run.** `examples/bench/soak.sh --hours 24` runs one, recording
    tick time, heap and RSS every minute, but only a one-hour run was done
    here (below).
  - **Real mods.** Real mods run their own code, and that costs the same on
    either loader. These numbers are what the loader adds around it.
  - **Clients and graphics cards.** Client frame times were not measured. The
    Linux client tests use software OpenGL. CI can run the client tests on
    self-hosted machines with graphics cards (the `gpu` job).
  - **More than one machine.** These numbers come from one VM. The CI matrix
    builds and tests on Linux, Windows and macOS runners, but no benchmark ran
    there.

## Long run

This test ran Weaver (the build before the boot cache and the after-boot trims)
with the 120-mod pack and 400 cows for one hour
(`soak.sh --hours 1`), with one sample a minute. The heap column is the
smallest used heap in the window, which is close to the live set (the used
heap includes garbage between collections).

| Window | ms per tick, mean | P95 | Smallest used heap (MiB) | RSS (MiB) |
|---|---|---|---|---|
| 2 to 15 min | 8.00 | 11.10 | 239 | 2382 to 2392 |
| 15 to 30 min | 7.95 | 10.35 | 335 | 2392 to 2393 |
| 30 to 45 min | 8.22 | 11.16 | 341 | 2394 |
| 45 to 60 min | 8.67 | 11.70 | 312 | 2394 |

- **Memory:** RSS stops growing after the first quarter of an hour. The live
  heap settles at 310 to 340 MiB and does not keep climbing, so there is no
  sign of a leak in an hour.
- **Tick time:** it drifts up by about 0.7 ms in the last quarter. On this
  machine that is within the run-to-run noise, but a 24-hour run is what would
  show whether it keeps going.
- **The 24-hour run:** it was not run here. `soak.sh --hours 24` does it.

## Reproducing

```bash
bash examples/bench/fetch-neoforge.sh
bash examples/bench/build.sh
bash examples/bench/run.sh --runs 3
bash examples/bench/soak.sh --hours 24
```

The raw per-run rows are in `examples/bench/out/results.csv`. Class
histograms after the full GC are in `out/logs/*-histogram.txt`.
