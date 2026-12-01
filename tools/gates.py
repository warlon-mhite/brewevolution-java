#!/usr/bin/env python3
"""Run every gate a change has to pass, in order, and print one table of what each said.

    python3 tools/gates.py            # every gate
    python3 tools/gates.py --quick    # leave out the build and the servers

Cheapest first, so a failure shows early:
  - resources: tools/check_assets.py, every resource reference resolved, the recipes against the
    machines' tags, the mod's metadata against gradle.properties;
  - build: every project, and each loader's jar holding what a player's game loads first (the
    manifest, the entry point, the mixin config, the platform implementations);
  - server: tools/server_check.py on each loader's dev server -- every machine run for real, the grass
    loot hook rolled, and any WARN or ERROR nobody expected in the log fails it.

Each gate's full output is kept in build/gates/<gate>.log. Exits 1 if any gate failed. Every gate says
how much it saw: a gate that checked nothing is a gate that passes on anything.
"""
import argparse
import re
import subprocess
import sys
import time
import zipfile

import layout

LOGS = layout.ROOT / "build/gates"

# What each loader's jar must hold for the game to load the mod at all.
JAR_ENTRIES = {
    "fabric": ["fabric.mod.json", "brewevolution.mixins.json",
               "ch/brewevolution/fabric/BrewevolutionFabric.class",
               "META-INF/services/ch.brewevolution.platform.Registration",
               "META-INF/services/ch.brewevolution.platform.Events",
               "META-INF/services/ch.brewevolution.platform.Menus",
               "META-INF/services/ch.brewevolution.platform.client.ClientRegistration",
               "ch/brewevolution/Brewevolution.class"],
}


def run(name, command):
    """Runs one gate's command, keeps its output, and returns (ok, output)."""
    LOGS.mkdir(parents=True, exist_ok=True)
    started = time.time()
    proc = subprocess.run(command, cwd=layout.ROOT, capture_output=True, text=True)
    output = proc.stdout + proc.stderr
    (LOGS / f"{name}.log").write_text(output)
    return proc.returncode == 0, output, time.time() - started


def gate_resources():
    ok, output, took = run("resources", [sys.executable, "tools/check_assets.py"])
    summary = next((l for l in output.splitlines() if l.startswith(("OK:", "FAIL:"))), "no summary line")
    return ok, summary, took


def gate_build():
    ok, output, took = run("build", ["./gradlew", "--console=plain", "build"])
    if not ok:
        return False, "gradle build failed", took
    jars = layout.jars()
    missing = []
    for loader in layout.LOADERS:
        jar = jars.get(loader)
        if jar is None:
            missing.append(f"{loader}: no jar")
            continue
        names = set(zipfile.ZipFile(jar).namelist())
        missing += [f"{jar.name}: {entry}" for entry in JAR_ENTRIES.get(loader, []) if entry not in names]
    if missing:
        return False, "; ".join(missing), took
    return True, ", ".join(f"{jar.name} ({len(zipfile.ZipFile(jar).namelist())} entries)"
                           for jar in jars.values()), took


def gate_server():
    ok, output, took = run("server", [sys.executable, "tools/server_check.py"])
    lines = [l for l in output.splitlines() if re.match(r"^\w+: \d+ machines run", l)]
    return ok, "; ".join(lines) or output.strip().splitlines()[-1:] or "no output", took


def main():
    parser = argparse.ArgumentParser(description=__doc__.split("\n\n")[0])
    parser.add_argument("--quick", action="store_true", help="leave out the build and the servers")
    args = parser.parse_args()

    gates = [("resources", gate_resources)]
    if not args.quick:
        gates += [("build", gate_build), ("server", gate_server)]

    results = []
    for name, gate in gates:
        print(f"... {name}", flush=True)
        results.append((name, *gate()))

    print()
    width = max(len(name) for name, *_ in results)
    for name, ok, summary, took in results:
        print(f"{'ok  ' if ok else 'FAIL'}  {name:<{width}}  {took:6.1f}s  {summary}")
    print(f"\nlogs: {LOGS.relative_to(layout.ROOT)}/")
    return 0 if all(ok for _, ok, *_ in results) else 1


if __name__ == "__main__":
    sys.exit(main())
