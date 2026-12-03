#!/usr/bin/env python3
"""Resolve every brewevolution: resource reference in the mod's assets and data.

A missing texture or a model pointing at a file that was renamed does not fail the build — it fails
in-game as a purple-and-black cube, or as a crash on world load for a bad recipe id. This walks the
resource tree and resolves the references instead.

Run: python3 tools/check_assets.py   (from the repository root)
"""
import json
import re
import sys

import layout

ROOT = layout.RESOURCES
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


def collect_tag_names():
    """Tag names are ids too — read them off disk so adding a tag needs no edit here."""
    return {p.stem for p in (DATA / "tags").rglob("*.json")}


def check_orphan_textures(errors):
    """The other direction: a texture nothing references is dead weight in the jar.

    26 GUI sprites survived the port this way — the frames of the legacy progress bar, replaced by
    one synced integer and then never deleted. Referencing checks alone cannot see them.
    """
    referenced = set()
    for path in (ASSETS / "models").rglob("*.json"):
        for texture in json.loads(path.read_text()).get("textures", {}).values():
            if texture.startswith(f"{NS}:"):
                referenced.add(texture.split(":", 1)[1])
    # GUI backgrounds and sprites are named in Java, not in any model.
    for path in (p for directory in layout.JAVA_DIRS for p in directory.rglob("*.java")):
        text = path.read_text()
        for part in text.split('id("textures/')[1:]:
            referenced.add(part.split('"')[0].removesuffix(".png"))
    for path in (ASSETS / "textures").rglob("*.png"):
        name = path.relative_to(ASSETS / "textures").with_suffix("").as_posix()
        if name not in referenced and not name.startswith("painting/"):
            errors.append(f"textures/{name}.png is referenced by nothing")


def check_paintings(errors):
    """A painting variant's asset_id names a texture under textures/painting/, not an item."""
    for path in (DATA / "painting_variant").glob("*.json"):
        asset = json.loads(path.read_text())["asset_id"]
        name = asset.split(":", 1)[1]
        if not (ASSETS / "textures" / "painting" / f"{name}.png").exists():
            errors.append(f"painting_variant/{path.name}: texture {asset} missing")


def collect_component_names():
    """Data component ids, as `ModComponents` registers them; a loot table copies them by name."""
    names = set()
    for path in (p for directory in layout.JAVA_DIRS for p in directory.rglob("ModComponents.java")):
        for part in path.read_text().split('register("')[1:]:
            names.add(part.split('"')[0])
    return names


def check_data_ids(errors):
    known = collect_ids() | collect_tag_names() | collect_component_names() | {"hops_crop", "hops_seeds"}
    for path in DATA.rglob("*.json"):
        if path.parent.name == "painting_variant":
            continue  # handled by check_paintings, whose ids are textures
        text = path.read_text()
        for token in set(part.split('"')[0] for part in text.split(f"{NS}:")[1:]):
            name = token.split("/")[-1].strip()
            # Skip tag/loot/recipe self-references and our own recipe type.
            if not name or "/" in token or name in {"fermenting", "brewevolution"}:
                continue
            if name not in known:
                errors.append(f"{path.relative_to(ROOT)}: unknown id {NS}:{name}")


def ingredient_ids(value):
    """An ingredient as the ids it names, '#'-prefixed for tags, in either syntax.

    1.21.2 turned ingredients into plain strings (`"minecraft:apple"`, `"#c:crops"`); 1.21.1 still
    writes objects (`{"item": ...}`, `{"tag": ...}`). Both can also be a list of alternatives.
    """
    if isinstance(value, list):
        return [i for v in value for i in ingredient_ids(v)]
    if isinstance(value, dict):
        return ["#" + value["tag"]] if "tag" in value else [value["item"]]
    return [value]


def check_fermenting_recipes(errors):
    """The machine routes items by tag, so a recipe and the tags have to agree.

    A `liquid` outside #brewevolution:machine_liquids cannot be loaded at all — the liquid slot
    filters on that tag for players and hoppers alike; a `container` with no `liquid` has
    nothing to hand back and would be minted from nothing.
    """
    liquids = set(json.loads(
        (DATA / "tags/item/machine_liquids.json").read_text())["values"])
    for path in (DATA / "recipe").glob("*.json"):
        recipe = json.loads(path.read_text())
        if recipe.get("type") != f"{NS}:fermenting":
            continue
        liquid = recipe.get("liquid")
        for name in ingredient_ids(liquid) if liquid else []:
            if name not in liquids:
                errors.append(f"recipe/{path.name}: liquid {name} is not in #{NS}:machine_liquids")
        if "container" in recipe and not liquid:
            errors.append(f"recipe/{path.name}: has a container but no liquid to return it for")
        for entry in recipe.get("inputs", []):
            for ingredient in ingredient_ids(entry["ingredient"]):
                if not ingredient.startswith("#") and ingredient in liquids:
                    errors.append(f"recipe/{path.name}: {ingredient} is a liquid, so it can never "
                                  f"reach a solid slot")


def check_mod_metadata(errors):
    """Catch a branch's metadata being clobbered by a wholesale copy from the other one.

    Both of these have actually happened: taking `src/main/resources/` from the 1.21.11 branch
    brought its `"minecraft": "~1.21.11"` range and its mixin class name across, and the mod then
    refused to load on 1.21.1 — a failure that only shows up when the game boots.
    """
    properties = layout.properties()
    mc_version = properties["minecraft_version"]

    mod_json = json.loads(layout.FABRIC_MOD_JSON.read_text())
    declared = mod_json["depends"]["minecraft"]
    if declared == "${minecraft_range}":
        # Filled in from gradle.properties when the jar is built.
        declared = properties["fabric_minecraft_range"]
    if mc_version not in declared:
        errors.append(f"fabric.mod.json depends on minecraft {declared} "
                      f"but gradle.properties builds {mc_version}")

    for config in mod_json.get("mixins", []):
        mixins = json.loads((ROOT / config).read_text())
        package = mixins["package"].replace(".", "/")
        for name in mixins.get("mixins", []) + mixins.get("client", []):
            # A name is relative to the package and may sit in a sub-package of it (client.X).
            if layout.java_file(package, name.replace(".", "/")) is None:
                errors.append(f"{config}: mixin {name} has no source file")

    # NeoForge's manifest: the same Minecraft, and the same mixin configs as Fabric's -- a config one
    # loader forgets is a mechanic that silently does nothing there.
    if layout.NEOFORGE_MODS_TOML.exists():
        neo_range = properties["neo_minecraft_range"]
        if not neo_range.startswith(f"[{mc_version},"):
            errors.append(f"neo_minecraft_range {neo_range} does not start at {mc_version}")
        toml = layout.NEOFORGE_MODS_TOML.read_text()
        neo_mixins = set(re.findall(r'^config="([^"]+)"', toml, re.MULTILINE))
        if neo_mixins != set(mod_json.get("mixins", [])):
            errors.append(f"neoforge.mods.toml lists mixin configs {sorted(neo_mixins)}, "
                          f"fabric.mod.json {sorted(mod_json.get('mixins', []))}")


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
    check_orphan_textures(errors)
    check_fermenting_recipes(errors)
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
