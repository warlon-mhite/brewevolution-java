#!/usr/bin/env python3
"""Run every gate a change has to pass, in order, and print one table of what each said.

    python3 tools/gates.py            # every gate
    python3 tools/gates.py --quick    # leave out the build and the servers

Cheapest first, so a failure shows early:
  - resources: tools/check_assets.py, every resource reference resolved, the recipes against the
    machines' tags, the mod's metadata against gradle.properties;
  - build: every project, and each loader's jar holding what a player's game loads first (the
    manifest, the entry point, the mixin config, the platform implementations);
  - data: NeoForge's data run, from cold, leaving its committed output unchanged (the compost data map
    and the copper data maps are written from the same calls Fabric's registries take);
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
    "neoforge": ["META-INF/neoforge.mods.toml", "brewevolution.mixins.json",
                 "ch/brewevolution/neoforge/BrewevolutionNeoForge.class",
                 "ch/brewevolution/neoforge/client/BrewevolutionNeoForgeClient.class",
                 "META-INF/services/ch.brewevolution.platform.Registration",
                 "META-INF/services/ch.brewevolution.platform.Events",
                 "META-INF/services/ch.brewevolution.platform.Menus",
                 "META-INF/services/ch.brewevolution.platform.client.ClientRegistration",
                 "data/neoforge/data_maps/item/compostables.json",
                 "data/neoforge/data_maps/block/oxidizables.json",
                 "data/neoforge/data_maps/block/waxables.json",
                 "ch/brewevolution/Brewevolution.class"],
}
# The files only NeoForge reads, written by its data run from the calls the mod makes at start: the run
# is repeated from cold and must leave the committed copy exactly as it is.
NEOFORGE_GENERATED = "neoforge/src/generated/resources"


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


def gate_data():
    if "neoforge" not in layout.LOADERS:
        return True, "no neoforge project on this line", 0.0
    generated = layout.ROOT / NEOFORGE_GENERATED
    subprocess.run(["rm", "-rf", str(generated / ".cache")], check=True)
    ok, output, took = run("data", ["./gradlew", "--console=plain", ":neoforge:runData"])
    if not ok:
        return False, "neoforge runData failed", took
    files = [p for p in generated.rglob("*") if p.is_file() and ".cache" not in p.parts]
    if not files:
        return False, f"{NEOFORGE_GENERATED} is empty after the data run", took
    # Against the index, so the gate also runs before the files are committed, once they are staged;
    # an untracked file shows as "??", a changed one with its second column set.
    status = subprocess.run(["git", "status", "--porcelain", "--untracked-files=all", "--", NEOFORGE_GENERATED],
                            cwd=layout.ROOT, capture_output=True, text=True).stdout
    changed = [line for line in status.splitlines() if line[1] != " " and ".cache/" not in line]
    if changed:
        return False, "the data run changed the committed files: " + "; ".join(changed), took
    return True, f"{len(files)} NeoForge data file(s) regenerated, none changed", took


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
        gates += [("build", gate_build), ("data", gate_data), ("server", gate_server)]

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
