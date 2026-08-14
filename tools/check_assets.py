#!/usr/bin/env python3
"""Resolve every brewevolution: resource reference in the mod's assets and data.

A missing texture or a model pointing at a file that was renamed does not fail the build — it fails
in-game as a purple-and-black cube, or as a crash on world load for a bad recipe id. This walks the
resource tree and resolves the references instead.

Run: python3 tools/check_assets.py   (from the Fabric/ directory)
"""
import json
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources"
ASSETS = ROOT / "assets/brewevolution"
DATA = ROOT / "data/brewevolution"
NS = "brewevolution"


def exists(kind, ref):
    """kind is 'models' or 'textures'; ref looks like 'brewevolution:block/mug'."""
    namespace, path = ref.split(":", 1) if ":" in ref else ("minecraft", ref)
    if namespace != NS:
        return True  # vanilla references are the game's problem, not ours
    suffix = ".json" if kind == "models" else ".png"
    return (ASSETS / kind / path).with_suffix(suffix).exists()


def check_models(errors):
    for path in (ASSETS / "models").rglob("*.json"):
        model = json.loads(path.read_text())
        parent = model.get("parent")
        if parent and not exists("models", parent):
            errors.append(f"{path.name}: parent {parent} not found")
        for slot, texture in model.get("textures", {}).items():
            if not exists("textures", texture):
                errors.append(f"{path.name}: texture #{slot} -> {texture} not found")
        # A face pointing at a slot the texture map never defines renders untextured. A geometry
        # file with no texture map at all is the same bug, and is what a re-run of the asset
        # migration silently reintroduces, so it is checked rather than skipped.
        declared = set(model.get("textures", {}))
        if model.get("elements") and not declared:
            errors.append(f"{path.name}: has geometry but no texture map")
        for element in model.get("elements", []):
            for face in element.get("faces", {}).values():
                ref = face.get("texture", "")
                if ref.startswith("#") and ref[1:] not in declared:
                    errors.append(f"{path.name}: face uses undefined slot {ref}")


def check_blockstates(errors):
    for path in (ASSETS / "blockstates").glob("*.json"):
        for state, variant in json.loads(path.read_text()).get("variants", {}).items():
            variants = variant if isinstance(variant, list) else [variant]
            for entry in variants:
                if not exists("models", entry["model"]):
                    errors.append(f"blockstates/{path.name}[{state}]: model {entry['model']} missing")


def check_item_definitions(errors):
    for path in (ASSETS / "items").glob("*.json"):
        model = json.loads(path.read_text())["model"]
        if model.get("type") == "minecraft:model" and not exists("models", model["model"]):
            errors.append(f"items/{path.name}: model {model['model']} missing")


def collect_ids():
    """Every brewevolution: id the assets claim to define.

    Item models live in `items/` from 1.21.4 and in `models/item/` before it, so both are read —
    this script has to work unchanged on the 1.21.1 branch.
    """
    ids = {p.stem for p in (ASSETS / "items").glob("*.json")}
    ids |= {p.stem for p in (ASSETS / "models" / "item").glob("*.json")}
    ids |= {p.stem for p in (ASSETS / "blockstates").glob("*.json")}
    return ids


def check_paintings(errors):
    """A painting variant's asset_id names a texture under textures/painting/, not an item."""
    for path in (DATA / "painting_variant").glob("*.json"):
        asset = json.loads(path.read_text())["asset_id"]
        name = asset.split(":", 1)[1]
        if not (ASSETS / "textures" / "painting" / f"{name}.png").exists():
            errors.append(f"painting_variant/{path.name}: texture {asset} missing")


def check_data_ids(errors):
    known = collect_ids()
    for path in DATA.rglob("*.json"):
        if path.parent.name == "painting_variant":
            continue  # handled by check_paintings, whose ids are textures
        text = path.read_text()
        for token in set(part.split('"')[0] for part in text.split(f"{NS}:")[1:]):
            name = token.split("/")[-1].strip()
            # Skip tag/loot/recipe self-references and our own recipe type.
            if not name or "/" in token or name in {"fermenting", "brewevolution"}:
                continue
            if name not in known and name not in {"hops_crop", "machines", "alcoholic_drinks",
                                                  "drinking_vessels", "empty_vessels",
                                                  "distillery_fuel", "hops", "hops_seeds"}:
                errors.append(f"{path.relative_to(ROOT)}: unknown id {NS}:{name}")


def check_mod_metadata(errors):
    """Catch a branch's metadata being clobbered by a wholesale copy from the other one.

    Both of these have actually happened: taking `src/main/resources/` from the 1.21.11 branch
    brought its `"minecraft": "~1.21.11"` range and its mixin class name across, and the mod then
    refused to load on 1.21.1 — a failure that only shows up when the game boots.
    """
    src = ROOT.parent.parent.parent  # Fabric/, three up from src/main/resources
    properties = dict(
        line.split("=", 1) for line in (src / "gradle.properties").read_text().splitlines()
        if "=" in line and not line.startswith("#"))
    mc_version = properties["minecraft_version"].strip()

    mod_json = json.loads((ROOT / "fabric.mod.json").read_text())
    declared = mod_json["depends"]["minecraft"]
    if declared.lstrip("~>=< ") != mc_version:
        errors.append(f"fabric.mod.json depends on minecraft {declared} "
                      f"but gradle.properties builds {mc_version}")

    for config in mod_json.get("mixins", []):
        mixins = json.loads((ROOT / config).read_text())
        package = mixins["package"].replace(".", "/")
        for name in mixins.get("mixins", []) + mixins.get("client", []):
            if not (src / "src/main/java" / package / f"{name}.java").exists():
                errors.append(f"{config}: mixin {name} has no source file")


def check_lang(errors):
    langs = {p.stem: json.loads(p.read_text()) for p in (ASSETS / "lang").glob("*.json")}
    if "en_us" not in langs:
        errors.append("lang/en_us.json missing")
        return
    reference = set(langs["en_us"])
    for locale, entries in langs.items():
        missing = reference - set(entries)
        if missing and locale != "en_us":
            # Untranslated keys fall back to en_us in game, so this is a warning, not an error.
            print(f"  note: {locale} is missing {len(missing)} key(s), will fall back to English")


def main():
    errors = []
    check_models(errors)
    check_blockstates(errors)
    check_item_definitions(errors)
    check_paintings(errors)
    check_mod_metadata(errors)
    check_data_ids(errors)
    check_lang(errors)

    for error in errors:
        print(f"ERROR {error}")
    counts = (len(list((ASSETS / 'models').rglob('*.json'))),
              len(list((ASSETS / 'blockstates').glob('*.json'))),
              len(list(DATA.rglob('*.json'))))
    print(f"{'FAIL' if errors else 'OK'}: {counts[0]} models, {counts[1]} blockstates, {counts[2]} data files")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
