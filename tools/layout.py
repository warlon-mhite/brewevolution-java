"""Where a checkout keeps its sources, resources, manifests and jars, in either shape.

Before the split the mod was one Gradle project (`src/main/...`); since, it is `common/` plus one
project per loader. Every script asks this module rather than spelling a path, so the same script
runs on a line that is split and on one that is not yet.
"""
import pathlib

ROOT = pathlib.Path(__file__).resolve().parent.parent
SPLIT = (ROOT / "common").is_dir()
LOADERS = [name for name in ("fabric", "neoforge") if (ROOT / name).is_dir()] if SPLIT else ["fabric"]


def _project(name):
    return ROOT / name if SPLIT else ROOT


# The mod's own resources: assets, data, the mixin config.
RESOURCES = (ROOT / "common" if SPLIT else ROOT) / "src/main/resources"
# Every directory of main Java sources: common's and each loader's.
JAVA_DIRS = [_project(name) / "src/main/java" for name in (["common"] + LOADERS if SPLIT else ["fabric"])]
FABRIC_MOD_JSON = _project("fabric") / "src/main/resources/fabric.mod.json"
# Absent on a line that has no NeoForge project.
NEOFORGE_MODS_TOML = ROOT / "neoforge/src/main/resources/META-INF/neoforge.mods.toml"


def properties():
    """gradle.properties as a dict."""
    return dict(
        (key.strip(), value.strip())
        for key, value in (line.split("=", 1) for line in (ROOT / "gradle.properties").read_text().splitlines()
                           if "=" in line and not line.lstrip().startswith("#")))


def jars():
    """The shipped jar of each loader: {loader: path}, sources jars left out."""
    found = {}
    for loader in LOADERS:
        for jar in sorted((_project(loader) / "build/libs").glob("*.jar")):
            if not jar.name.endswith("-sources.jar"):
                found[loader] = jar
    return found


def java_file(package_path, name):
    """The source of class `name` in `package_path` (slashes), from whichever project holds it."""
    for directory in JAVA_DIRS:
        path = directory / package_path / f"{name}.java"
        if path.exists():
            return path
    return None
