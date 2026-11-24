#!/usr/bin/env python3
"""Reads the /tick query lines a run collected and prints the mean of the
average milliseconds per tick, and of P50 and P95, over the samples."""
import re
import statistics
import sys

avg, p50, p95 = [], [], []
with open(sys.argv[1], encoding="utf-8", errors="replace") as lines:
    for line in lines:
        found = re.search(r"Average time per tick: ([0-9.]+)ms", line)
        if found:
            avg.append(float(found.group(1)))
        found = re.search(r"P50: ([0-9.]+)ms P95: ([0-9.]+)ms", line)
        if found:
            p50.append(float(found.group(1)))
            p95.append(float(found.group(2)))


def mean(values):
    return f"{statistics.fmean(values):.2f}" if values else "nan"


print(mean(avg), mean(p50), mean(p95))
