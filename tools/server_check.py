#!/usr/bin/env python3
"""Boot each loader's dev server, run every machine for real, and fail on a wrong batch or a stray log line.

    python3 tools/server_check.py                 # every loader in this checkout
    python3 tools/server_check.py --loader fabric --port 25790

Until the game tests exist this is the one check that runs the mod's server code: it loads two beer
barrels (beer, and mead in a goat horn), an alambic and two presses with `/data merge`, sprints
160,000 ticks, reads each machine back and compares slot for slot; then it rolls the short-grass loot
table a hundred times and counts the hops seeds (10% each, so a run with none is a broken loot hook, not bad luck: 0.9^100 < 1 in 37,000).

The mead horn must carry the goat horn brewed in it, a Sing horn so the default Ponder one would show;
a placed mead horn holding a horn and one serving, broken, must drop exactly that.

The alambic is copper. Lightning striking an oxidized alambic must turn it back into the bright one
with its contents still inside (a change of block the block entity has to survive), and a broken
alambic must drop its own stage. Where the game random-ticks a chunk no player is near (1.21.11, not
1.21.1), the sprint also runs with a hundred times vanilla's random ticks: the vodka alambic then
oxidises through every stage while it distils, must end oxidized and still hand over its bottle, and
a waxed alambic beside it must not age at all. Where it cannot, the summary says the check was skipped.

The server's log is read too. Any WARN or ERROR nobody listed in EXPECTED_LOG fails the run, because a
datapack file the game refuses, a tag that resolves to nothing and a recipe that does not parse say so
only there, while everything else looks fine.
"""
import argparse
import os
import queue
import re
import subprocess
import sys
import threading
import time

import layout

SING_HORN = '{"minecraft:instrument":"minecraft:sing_goat_horn"}'
# (x, z) of each machine, what goes in (slot, id, count[, components]), and exactly what must be left
# in it afterwards.
MACHINES = [
    ("beer barrel, a batch of beer", 1, "beer_barrel",
     [(0, "brewevolution:hops", 16), (1, "minecraft:wheat", 1), (2, "brewevolution:mug", 4),
      (3, "minecraft:water_bucket", 1)],
     {(3, "minecraft:bucket", 1), (4, "brewevolution:beer_mug", 4)}),
    ("alambic, a bottle of vodka", 3, "alambic",
     [(0, "minecraft:baked_potato", 16), (1, "minecraft:wheat", 2), (2, "brewevolution:empty_bottle", 1),
      (3, "minecraft:water_bucket", 1), (5, "minecraft:blaze_powder", 2)],
     {(3, "minecraft:bucket", 1), (4, "brewevolution:vodka_bottle", 1), (5, "minecraft:blaze_powder", 1)}),
    ("press, crushed apples", 5, "press",
     [(0, "minecraft:apple", 20)],
     {(4, "brewevolution:crushed_apple", 5)}),
    ("press, apple juice", 7, "press",
     [(0, "minecraft:apple", 16), (1, "minecraft:bucket", 1)],
     {(4, "brewevolution:apple_juice_bucket", 1)}),
    # Mead is served in the goat horn that went in; a Sing horn, so a horn that came back as the
    # default Ponder one would show.
    ("beer barrel, mead in a goat horn", 9, "beer_barrel",
     [(0, "minecraft:honey_bottle", 2), (1, "minecraft:goat_horn", 1, SING_HORN), (3, "minecraft:water_bucket", 1)],
     {(3, "minecraft:bucket", 1), (4, "brewevolution:mead_horn", 1)}),
]
# Which machine's output must carry the horn it was brewed in, and what that horn must say.
VESSEL_CHECK = ("beer barrel, mead in a goat horn", 9, ("minecraft:goat_horn", "minecraft:sing_goat_horn"))
# Bedrock at -64, two dirt, grass at -61; the machines stand on the grass.
FLAT = ('{"layers"\\:[{"block"\\:"minecraft\\:bedrock","height"\\:1},'
        '{"block"\\:"minecraft\\:dirt","height"\\:2},'
        '{"block"\\:"minecraft\\:grass_block","height"\\:1}],"biome"\\:"minecraft\\:plains"}')
Y = -60
SPRINT = 160000
# Vanilla's 3 random ticks per section per tick gives one block ~117 random ticks in the sprint, and a
# copper stage passes with p ~0.05 per tick: too close to call three stages. A hundred times as many
# makes "still not oxidized" a broken weathering hook, not bad luck.
RANDOM_TICK_SPEED = 300
MINECRAFT = tuple(map(int, layout.properties()["minecraft_version"].split(".")))
# 1.21.11 renamed the game rules to snake case.
RANDOM_TICK_RULE = "random_tick_speed" if MINECRAFT >= (1, 21, 11) else "randomTickSpeed"
# 1.21.1 random-ticks only the chunks a player is close enough to spawn mobs in (ServerChunkCache.tickChunks,
# anyPlayerCloseEnoughForSpawning), so a server with nobody on it never ages copper; 1.21.11 ticks every
# block-ticking chunk, force-loaded ones included.
AGES_WITHOUT_PLAYERS = MINECRAFT >= (1, 21, 11)
# Copper slows down beside older copper and stops beside younger, within 4 blocks: these stand apart.
WAXED_AT = (1, 12)
LIGHTNING_AT = (7, 12)
# What sits in the struck alambic, and must still be there afterwards.
LIGHTNING_CONTENTS = {(0, "minecraft:baked_potato", 5), (5, "minecraft:blaze_powder", 2)}
DROP_AT = (13, 12)
# A placed mead horn holding a Dream horn and one serving: broken, it must drop exactly that.
MEAD_HORN_AT = (11, 12)
PLACED_MEAD = ('{vessel:{id:"minecraft:goat_horn",count:1,'
               'components:{"minecraft:instrument":"minecraft:dream_goat_horn"}},servings:1}')
DROPPED_MEAD = ('{Item:{id:"brewevolution:mead_horn",components:{"brewevolution:servings":1,'
                '"brewevolution:vessel":{components:{"minecraft:instrument":"minecraft:dream_goat_horn"}}}}}')
GRASS_ROLLS = 100

EXPECTED_LOG = [
    # the dev server runs in offline mode, and says so in four lines
    re.compile(r"\*\*\*\* SERVER IS RUNNING IN OFFLINE/INSECURE MODE!"),
    re.compile(r"The server will make no attempt to authenticate usernames"),
    re.compile(r'To change this, set "online-mode" to "true"'),
    re.compile(r"While this makes the game possible to play without internet access"),
    # a slow machine running the first tick of a sprint
    re.compile(r"Can't keep up! Is the server overloaded\?"),
]
# What only one loader's dev server says. NeoForge's dev run sets SharedConstants.IS_RUNNING_IN_IDE, so
# vanilla checks every command for ambiguous arguments at start and lists its own /tp and /waypoint ones.
EXPECTED_LOG_BY_LOADER = {
    "neoforge": [
        re.compile(r"\[minecraft/Commands\]: Ambiguity between arguments \[(teleport|waypoint), "),
        # NeoForge 21.1 serves vanilla's own resources out of its union filesystem, a scheme vanilla
        # does not expect
        re.compile(r"\[minecraft/VanillaPackResourcesBuilder\]: Assets URL 'union:.*' uses unexpected schema"),
    ],
}

# Fabric API warns once about item tags no language names, which a recipe viewer then shows as a raw
# id; the server is asked for the list, and only these may be on it. Hops seeds sit in c:seeds
# itself, which the 1.21.1 line's Fabric API does not name; they belong in a subtag of it.
KNOWN_UNTRANSLATED_TAGS = {"c:seeds"}
TAG_WARNING = "(TranslationConventionLogWarnings)"


class Server:
    def __init__(self, loader, port):
        run = (layout.ROOT / loader if layout.SPLIT else layout.ROOT) / "run"
        run.mkdir(parents=True, exist_ok=True)
        (run / "eula.txt").write_text("eula=true\n")
        (run / "server.properties").write_text(
            # server-ip: this box has IPv6 off, and NeoForge's server binding the wildcard address dies
            # with "Address family not supported".
            f"server-port={port}\nserver-ip=127.0.0.1\nonline-mode=false\nlevel-type=minecraft\\:flat\n"
            # The classic flat layers, spelt out: left empty, the game logs an ERROR and falls back.
            f"generator-settings={FLAT}\n"
            "generate-structures=false\nspawn-monsters=false\nspawn-protection=0\nmotd=server-check\n")
        # A fresh world every run, so nothing a previous run left behind is counted.
        subprocess.run(["rm", "-rf", str(run / "world")], check=True)
        task = f":{loader}:runServer" if layout.SPLIT else "runServer"
        env = dict(os.environ, JAVA_TOOL_OPTIONS="-Dfabric-tag-conventions-v2.missingTagTranslationWarning=VERBOSE")
        self.proc = subprocess.Popen(["./gradlew", "--console=plain", task], cwd=layout.ROOT, env=env,
                                     stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                                     stderr=subprocess.STDOUT, text=True, bufsize=1)
        self.log = []
        self.lines = queue.Queue()
        threading.Thread(target=self._pump, daemon=True).start()

    def _pump(self):
        for line in self.proc.stdout:
            line = line.rstrip("\n")
            self.log.append(line)
            self.lines.put(line)
        self.lines.put(None)

    def wait_for(self, pattern, timeout=900):
        pattern = re.compile(pattern)
        end = time.time() + timeout
        while time.time() < end:
            try:
                line = self.lines.get(timeout=1)
            except queue.Empty:
                continue
            if line is None:
                raise SystemExit(f"the server stopped while waiting for {pattern.pattern!r}")
            if pattern.search(line):
                return line
        raise SystemExit(f"timed out waiting for {pattern.pattern!r}")

    def run(self, command, answer=None):
        """Sends a console command; with `answer`, waits for and returns the line matching it."""
        self.proc.stdin.write(command + "\n")
        self.proc.stdin.flush()
        return self.wait_for(answer) if answer else None

    def stop(self):
        self.run("stop")
        return self.proc.wait(timeout=300)


def stack_snbt(slot, item, count, components=None):
    extra = f",components:{components}" if components else ""
    return f'{{Slot:{slot}b,id:"{item}",count:{count}{extra}}}'


def top_level_stacks(text):
    """Each stack of a printed item list, with what is nested in it (its components) cut out, so the
    slot, id and count read are the stack's own and not those of an item stored inside it."""
    stacks, depth, current = [], 0, ""
    for char in text:
        if char == "{":
            depth += 1
        if depth == 1:
            current += char
        if char == "}":
            depth -= 1
            if depth == 0:
                stacks.append(current)
                current = ""
    return stacks


def slots(line):
    """The (slot, id, count) of every stack a `data get block ... Items` line shows."""
    found = set()
    for stack in top_level_stacks(line.split("block data:", 1)[1]):
        slot = re.search(r"Slot: (\d+)b", stack)
        item = re.search(r'id: "([^"]+)"', stack)
        count = re.search(r"count: (\d+)", stack)
        found.add((int(slot.group(1)), item.group(1), int(count.group(1))))
    return found


def untranslated_tags(log):
    """The item tags Fabric API listed as having no name, read from the lines under its warning."""
    tags, reading = set(), False
    for line in log:
        if line.startswith("Untranslated item tags:"):
            reading = True
        elif reading and line.startswith("     "):
            tags.add(line.strip())
        else:
            reading = False
    return tags


def is_block(server, x, z, block):
    return "passed" in server.run(f"execute if block {x} {Y} {z} {block}", r"Test (passed|failed)")


def copper(server):
    """The alambic's copper, after the sprint. Returns (checks run, problems)."""
    problems, run = [], 0
    if AGES_WITHOUT_PLAYERS:
        run += 2
        vodka_x = next(x for name, x, *_ in MACHINES if name.startswith("alambic"))
        if not is_block(server, vodka_x, 1, "brewevolution:oxidized_alambic"):
            problems.append("the vodka alambic did not oxidise during the sprint")
        if not is_block(server, *WAXED_AT, "brewevolution:waxed_alambic"):
            problems.append("the waxed alambic changed during the sprint")
    # A bolt cleans the copper block it strikes back to its first stage (LightningBolt
    # .clearCopperOnLightningStrike); copper round a struck rod only gets random single scrapes.
    run += 1
    x, z = LIGHTNING_AT
    server.run(f"setblock {x} {Y} {z} brewevolution:oxidized_alambic", "Changed the block")
    items = ",".join(stack_snbt(*stack) for stack in LIGHTNING_CONTENTS)
    server.run(f"data merge block {x} {Y} {z} {{Items:[{items}]}}", "Modified block data")
    server.run(f"summon minecraft:lightning_bolt {x + 0.5} {Y + 1} {z + 0.5}", "Summoned")
    time.sleep(2)
    if not is_block(server, x, z, "brewevolution:alambic"):
        problems.append("lightning striking the oxidized alambic did not turn it bright")
    else:
        got = slots(server.run(f"data get block {x} {Y} {z} Items", "has the following block data"))
        if got != LIGHTNING_CONTENTS:
            problems.append(f"the struck alambic lost its contents: expected {sorted(LIGHTNING_CONTENTS)}, "
                            f"found {sorted(got)}")
    run += 1
    x, z = DROP_AT
    server.run(f"setblock {x} {Y} {z} brewevolution:waxed_weathered_alambic", "Changed the block")
    server.run(f"setblock {x} {Y} {z} minecraft:air destroy", "Changed the block")
    time.sleep(1)
    dropped = server.run('execute if entity @e[type=item,nbt={Item:{id:"brewevolution:waxed_weathered_alambic"}}]',
                         r"Test (passed|failed)")
    if "passed" not in dropped:
        problems.append("a broken waxed weathered alambic did not drop itself")
    return run, problems


def mead(server):
    """The goat horn rides on the mead horn: from the barrel, and through a placed horn broken. Returns
    (checks run, problems)."""
    problems = []
    name, x, wanted = VESSEL_CHECK
    stored = server.run(f'data get block {x} {Y} 1 Items[{{Slot:4b}}].components."brewevolution:vessel"',
                        r"has the following block data|Found no elements")
    if not all(part in stored for part in wanted):
        problems.append(f"{name}: the mead horn does not carry the horn brewed in it ({stored.strip()})")
    x, z = MEAD_HORN_AT
    server.run(f"setblock {x} {Y} {z} brewevolution:mead_horn", "Changed the block")
    server.run(f"data merge block {x} {Y} {z} {PLACED_MEAD}", "Modified block data")
    server.run(f"setblock {x} {Y} {z} minecraft:air destroy", "Changed the block")
    time.sleep(1)
    dropped = server.run(f"execute if entity @e[type=item,nbt={DROPPED_MEAD}]", r"Test (passed|failed)")
    if "passed" not in dropped:
        problems.append("a broken mead horn did not drop with its horn and its one serving left")
    return 2, problems


def check(loader, port):
    problems = []
    server = Server(loader, port)
    server.wait_for(r"Done \(\d")
    server.run("forceload add 0 0 15 15", "force loaded|forceloaded|Marked chunk")
    for _, x, block, contents, _ in MACHINES:
        server.run(f"setblock {x} {Y} 1 brewevolution:{block}", "Changed the block")
        items = ",".join(stack_snbt(*stack) for stack in contents)
        server.run(f"data merge block {x} {Y} 1 {{Items:[{items}]}}", "Modified block data")
    server.run(f"setblock {WAXED_AT[0]} {Y} {WAXED_AT[1]} brewevolution:waxed_alambic", "Changed the block")
    server.run(f"gamerule {RANDOM_TICK_RULE} {RANDOM_TICK_SPEED}", "is now set to")
    server.run(f"tick sprint {SPRINT}", "Sprint completed")
    server.run(f"gamerule {RANDOM_TICK_RULE} 3", "is now set to")
    copper_run, copper_problems = copper(server)
    problems += copper_problems
    mead_run, mead_problems = mead(server)
    problems += mead_problems
    for name, x, _, _, expected in MACHINES:
        got = slots(server.run(f"data get block {x} {Y} 1 Items", "has the following block data"))
        if got != expected:
            problems.append(f"{name}: expected {sorted(expected)}, found {sorted(got)}")
    for _ in range(GRASS_ROLLS):
        server.run(f"loot spawn 9 {Y + 1} 9 loot minecraft:blocks/short_grass")
    time.sleep(2)
    seeds = server.run('execute if entity @e[type=item,nbt={Item:{id:"brewevolution:hops_seeds"}}]',
                       r"Test (passed|failed)")
    if "passed" not in seeds:
        problems.append(f"{GRASS_ROLLS} rolls of the short-grass loot table gave no hops seeds")
    code = server.stop()
    if code != 0:
        problems.append(f"the server exited with {code}")
    unnamed = untranslated_tags(server.log)
    problems += [f"item tag {tag} has no translation" for tag in sorted(unnamed - KNOWN_UNTRANSLATED_TAGS)]
    unexpected = [line for line in server.log if re.search(r"/(WARN|ERROR)\]", line)
                  and not any(p.search(line) for p in EXPECTED_LOG + EXPECTED_LOG_BY_LOADER.get(loader, []))
                  and not (TAG_WARNING in line and unnamed <= KNOWN_UNTRANSLATED_TAGS)]
    problems += [f"log: {line}" for line in unexpected]
    skipped = "" if AGES_WITHOUT_PLAYERS else " (ageing skipped: this Minecraft random-ticks no chunk without a player)"
    print(f"{loader}: {len(MACHINES)} machines run, {copper_run} copper checks{skipped}, {mead_run} mead horn checks, {GRASS_ROLLS} grass rolls, "
          f"{sum(1 for l in server.log if re.search(r'/(WARN|ERROR)]', l))} WARN/ERROR line(s) read, "
          f"{len(problems)} problem(s)")
    for problem in problems:
        print("  " + problem)
    return problems


def main():
    parser = argparse.ArgumentParser(description=__doc__.split("\n\n")[0])
    parser.add_argument("--loader", choices=layout.LOADERS, action="append")
    parser.add_argument("--port", type=int, default=25790)
    args = parser.parse_args()
    failed = False
    for offset, loader in enumerate(args.loader or layout.LOADERS):
        failed |= bool(check(loader, args.port + offset))
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
