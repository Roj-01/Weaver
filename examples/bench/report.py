#!/usr/bin/env python3
"""Turns out/results.csv into a Markdown table of medians per variant."""
import csv
import statistics
import sys

path, mobs, warmup, measure, heap = sys.argv[1:6]
rows = list(csv.DictReader(open(path, encoding="utf-8")))
variants = []
for row in rows:
    if row["variant"] not in variants:
        variants.append(row["variant"])


def median(variant, column):
    values = []
    for row in rows:
        if row["variant"] == variant and row[column] not in ("", "nan"):
            values.append(float(row[column]))
    return (statistics.median(values), len(values)) if values else (None, 0)


def cell(value, digits=0):
    return "-" if value is None else f"{value:.{digits}f}"


print(f"Mods per loader: {max(int(r['mods']) for r in rows) if rows else 0}. Mobs: {mobs}. "
      f"Warm-up {warmup} s, measured {measure} s. Heap -Xms/-Xmx {heap}. Medians of the runs.\n")
print("| Server | Runs | Boot to \"Done\" (wall, s) | Server's own \"Done\" (s) | ms per tick (mean) | P50 | P95 "
      "| Heap after full GC (MiB) | Process RSS (MiB) | Listener calls (one mod) |")
print("|---|---|---|---|---|---|---|---|---|---|")
for variant in variants:
    boot, runs = median(variant, "boot_wall_ms")
    done, _ = median(variant, "boot_done_s")
    avg, _ = median(variant, "mspt_avg")
    p50, _ = median(variant, "mspt_p50")
    p95, _ = median(variant, "mspt_p95")
    used, _ = median(variant, "heap_used_mb")
    rss, _ = median(variant, "rss_mb")
    calls, _ = median(variant, "listener_calls")
    print(f"| {variant} | {runs} | {cell(boot / 1000 if boot else None, 1)} | {cell(done, 1)} | {cell(avg, 2)} "
          f"| {cell(p50, 2)} | {cell(p95, 2)} | {cell(used)} | {cell(rss)} | {cell(calls)} |")
