#!/usr/bin/env python3
"""Compare two builds of the mod entry by entry: classes by their bytecode, everything else by bytes.

    python3 tools/jar_compare.py OLD.jar NEW.jar [--show N]

For a change that should not change the mod -- a toolchain bump, a move to other mappings, a project
split -- build the jar before and after and compare: the report names every class and file that
differs, and shows the first N differing classes as a diff. Both jars must be in the same names (two
Fabric jars are both remapped to intermediary, so they compare; a Fabric and a NeoForge jar do not).

Classes are compared as `javap -c -p` listings with constant-pool indices, bytecode offsets and jump
targets normalised away, so two classes that compile the same code from differently laid out or
commented sources compare equal. Names the compiler makes up (a switch map's synthetic field, a
lambda's number) do show as differences: read them, they never leave the jar.
"""
import difflib, re, subprocess, sys, tempfile, zipfile, pathlib

if len(sys.argv) < 3:
    sys.exit(__doc__)
a, b = sys.argv[1], sys.argv[2]
show = int(sys.argv[sys.argv.index("--show") + 1]) if "--show" in sys.argv else 5

def listing(jar, name, tmp):
    path = pathlib.Path(tmp) / name
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(zipfile.ZipFile(jar).read(name))
    out = subprocess.run(["javap", "-c", "-p", str(path)], capture_output=True, text=True).stdout
    out = re.sub(r"#\d+(,\s*\d+)?", "#", out)          # constant-pool refs
    out = re.sub(r"^\s*\d+: ", "  ", out, flags=re.M)   # instruction offsets
    out = re.sub(r"\b(goto|if\w*|jsr)\s+\d+", r"\1 _", out)  # jump targets
    out = re.sub(r"^\s*\d+: \d+$", "", out, flags=re.M)  # tableswitch/lookupswitch arms
    out = re.sub(r"^\s*(default|-?\d+): \d+$", "", out, flags=re.M)
    return out.splitlines()

za, zb = zipfile.ZipFile(a), zipfile.ZipFile(b)
na, nb = set(za.namelist()), set(zb.namelist())
only_a, only_b = sorted(na - nb), sorted(nb - na)
same = diff = 0
diffs = []
with tempfile.TemporaryDirectory() as ta, tempfile.TemporaryDirectory() as tb:
    for name in sorted(na & nb):
        if name.endswith("/"):
            continue
        if name.endswith(".class"):
            la, lb = listing(a, name, ta), listing(b, name, tb)
            equal = la == lb
        elif name == "META-INF/MANIFEST.MF":
            equal = True  # build tool versions live here
        else:
            equal = za.read(name) == zb.read(name)
            la = lb = None
        if equal:
            same += 1
        else:
            diff += 1
            diffs.append((name, la, lb))

print(f"identical {same}, different {diff}, only in A {len(only_a)}, only in B {len(only_b)}")
for n in only_a:
    print("  only A:", n)
for n in only_b:
    print("  only B:", n)
for name, la, lb in diffs:
    print("  differs:", name)
for name, la, lb in diffs[:show]:
    if la is None:
        continue
    print(f"--- {name}")
    for line in list(difflib.unified_diff(la, lb, lineterm="", n=1))[2:60]:
        print("   ", line)
