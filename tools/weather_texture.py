#!/usr/bin/env python3
"""Paint the exposed, weathered and oxidized versions of a copper texture.

Vanilla draws each oxidation stage of a copper block over the same picture as the fresh block: every
pixel keeps its place, and each tone of the fresh copper ramp becomes one of a few patina tones,
greener the older the stage. The tables below are that mapping, measured pixel for pixel between
vanilla 1.21.11's copper_block.png and its exposed, weathered and oxidized textures: for each fresh
tone, which aged tones vanilla paints over it and how often.

This script applies the same mapping to a texture of ours. Only pixels in vanilla's fresh copper ramp
change, so iron, glass and fire keep their colours at every stage. Which aged tone a pixel gets is
picked by a fixed noise, so the result is the same every run, and the patina gathers in patches
rather than salting the copper one pixel at a time.

Usage:
    python3 tools/weather_texture.py PATH/alambic.png
        writes exposed_alambic.png, weathered_alambic.png and oxidized_alambic.png next to it.

Rerun it after any change to the fresh texture; the aged ones are never edited by hand.
"""
import hashlib
import sys
from pathlib import Path

from PIL import Image

# Vanilla's fresh copper ramp, darkest first (textures/block/copper_block.png, 1.21.11).
FRESH = ["904931", "9a5038", "a75a40", "b26247", "c26b4c", "c87456", "d67b5b", "e3826c"]

# For each fresh tone, the aged tones vanilla puts over it and how many of copper_block's pixels do.
STAGES = {
    "exposed": {
        "904931": {"796454": 9, "7f7257": 2},
        "9a5038": {"7f7257": 20, "796454": 3},
        "a75a40": {"947661": 13, "7f7257": 5, "a87762": 2},
        "b26247": {"a87762": 19, "988c69": 7, "ba8277": 4, "7f7257": 3, "947661": 3, "796454": 1},
        "c26b4c": {"988c69": 17, "a87762": 12, "ba8277": 8, "7f7257": 5, "7a9869": 3},
        "c87456": {"a87762": 19, "ba8277": 13, "988c69": 12, "7a9869": 2, "947661": 1},
        "d67b5b": {"ba8277": 15, "988c69": 9, "a87762": 8, "947661": 6},
        "e3826c": {"ce8d83": 28, "947661": 5, "a87762": 2},
    },
    "weathered": {
        "904931": {"497164": 11},
        "9a5038": {"6a7147": 18, "64a077": 4, "748d57": 1},
        "a75a40": {"748d57": 6, "6c975c": 5, "64a077": 4, "497164": 3, "8d8770": 2},
        "b26247": {"748d57": 18, "64a077": 9, "8d8770": 4, "6c975c": 3, "66a977": 3},
        "c26b4c": {"6c975c": 26, "64a077": 6, "66a977": 5, "8d8770": 4, "748d57": 2, "7ab799": 2},
        "c87456": {"64a077": 30, "66a977": 6, "8d8770": 6, "6c975c": 4, "748d57": 1},
        "d67b5b": {"66a977": 27, "8d8770": 4, "64a077": 4, "6c975c": 2, "7ab799": 1},
        "e3826c": {"7ab799": 29, "64a077": 2, "66a977": 2, "6c975c": 2},
    },
    "oxidized": {
        "904931": {"3b6655": 11},
        "9a5038": {"396e59": 14, "3e816b": 4, "4fab90": 3, "53a178": 1, "59b292": 1},
        "a75a40": {"53a178": 7, "4fab90": 4, "59b292": 3, "3b6655": 3, "3e816b": 1, "4c9484": 1, "396e59": 1},
        "b26247": {"4c9484": 16, "53a178": 10, "59b292": 6, "4fab90": 5},
        "c26b4c": {"4fab90": 17, "59b292": 16, "53a178": 11, "4c9484": 1},
        "c87456": {"59b292": 16, "4fab90": 12, "53a178": 12, "4c9484": 7},
        "d67b5b": {"59b292": 20, "4fab90": 7, "4c9484": 5, "53a178": 5, "6ec59f": 1},
        "e3826c": {"6ec59f": 25, "59b292": 4, "4fab90": 3, "53a178": 3},
    },
}


def rgb(hex_colour):
    return tuple(int(hex_colour[i:i + 2], 16) for i in (0, 2, 4))


def noise(x, y, stage):
    """A fixed value in [0, 1): mostly shared by a 2x2 patch, a little by the pixel itself."""
    def h(*key):
        digest = hashlib.sha256(repr(key).encode()).digest()
        return int.from_bytes(digest[:4], "big") / 2**32
    return 0.7 * h(stage, x // 2, y // 2) + 0.3 * h(stage, x, y)


def pick(choices, value):
    """The aged tone at `value` along the choices, ordered from the least patina to the most."""
    ordered = sorted(choices.items(), key=lambda kv: rgb(kv[0])[1] - rgb(kv[0])[0])
    total = sum(count for _, count in ordered)
    running = 0
    for colour, count in ordered:
        running += count
        if value * total < running:
            return colour
    return ordered[-1][0]


def weather(image, stage):
    table = {rgb(fresh): aged for fresh, aged in STAGES[stage].items()}
    out = image.copy()
    for y in range(image.height):
        for x in range(image.width):
            r, g, b, a = image.getpixel((x, y))
            if a and (r, g, b) in table:
                out.putpixel((x, y), rgb(pick(table[(r, g, b)], noise(x, y, stage))) + (a,))
    return out


def main(argv):
    if len(argv) != 2:
        sys.exit(__doc__)
    fresh = Path(argv[1])
    image = Image.open(fresh).convert("RGBA")
    if not any(image.getpixel((x, y))[:3] in {rgb(c) for c in FRESH}
               for y in range(image.height) for x in range(image.width)):
        sys.exit(f"{fresh}: no pixel is in vanilla's copper ramp, so nothing would age")
    for stage in STAGES:
        target = fresh.with_name(f"{stage}_{fresh.name}")
        weather(image, stage).save(target)
        print(f"wrote {target}")


if __name__ == "__main__":
    main(sys.argv)
