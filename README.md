# Brewevolution — Fabric

Grow hops, ferment beer, cider, mead and kvass in the beer barrel, distil vodka, rum, liqueur and
calvados in the alambic, and deal with the consequences.

This is a rewrite of the Forge 1.17.1 MCreator mod that lives in `../MCreator-old-version/`. What
the old version did, and what was wrong with it, is documented in `../okf/`.

## Branches

One branch per Minecraft version, which is the strategy the Fabric docs recommend for a small
number of targets.

| Branch | Minecraft | Yarn | Loader | Fabric API |
|---|---|---|---|---|
| `main` | 1.21.11 | 1.21.11+build.2 | 0.18.2 | 0.139.4+1.21.11 |
| `1.21.1` | 1.21.1 | 1.21.1+build.3 | 0.16.5 | 0.103.0+1.21.1 |

Develop on `main` and cherry-pick back. The two branches diverge in registration, food components,
block-entity persistence, the `Recipe` interface and client rendering — 1.21.1 predates both the
consumable-component rework (1.21.2) and the storage API (1.21.6). The `1.21.1` commit message
lists every difference.

```
./gradlew build      # jar in build/libs, named brewevolution-<ver>+<mcver>.jar
./gradlew runClient
./gradlew runDatagen # boots the game far enough to prove every registration works
python3 tools/check_assets.py   # resolves every resource reference; run before committing
```

## Integrating with this mod

Neither hook needs a compile-time dependency on Brewevolution — a datapack is enough.

**Make your drink intoxicating.** Add its item to `#brewevolution:alcoholic_drinks`:

```json
// data/yourmod/tags/item/... no — put it in ours:
// data/brewevolution/tags/item/alcoholic_drinks.json
{ "replace": false, "values": ["yourmod:elderflower_wine"] }
```

How hard it hits comes from the `brewevolution:alcohol_strength` component on the item (an int,
roughly 5 for a small beer and 28 for a liqueur); items without it use 15. Intoxication scales with
how full the player is, caps at five minutes, and is cleared by milk like any other effect.

**Add a beverage.** Recipes for all three machines are data, of type `brewevolution:fermenting`:

```json
{
  "type": "brewevolution:fermenting",
  "machine": "beer_barrel",
  "inputs": [
    { "ingredient": "yourmod:elderflower", "count": 6 },
    { "ingredient": "minecraft:sugar", "count": 1 },
    { "ingredient": "brewevolution:glass", "count": 1 }
  ],
  "liquid": "minecraft:water_bucket",
  "result": { "id": "yourmod:elderflower_wine", "count": 1 },
  "container": { "id": "minecraft:bucket", "count": 1 },
  "time": 6000
}
```

`machine` is `beer_barrel`, `alambic` or `press`. Solid inputs match in any slot order. `liquid`
and `container` are optional — the press uses neither for crushing apples. `time` is in ticks; the
shipped beverages take 4,000–9,600.

On 1.21.1, ingredients are `{ "item": "..." }` objects rather than plain strings.

**Other tags worth knowing:** `#brewevolution:distillery_fuel` (what the alambic burns),
`#brewevolution:drinking_vessels`, `#brewevolution:empty_vessels`, `#brewevolution:hops`,
`#brewevolution:machines`. Hops is also in `#c:crops` and its seeds in `#c:seeds`.

## How a batch works

Load the ingredients *and the vessels* — a barrel brewing beer takes four hops, one wheat, a water
bucket and four mugs, and hands back four mugs of beer plus the empty bucket. A batch serves a
round; you are running a tavern, not filling one glass at a time.

Brewing takes 15 minutes and distilling 60, which is what the mod has always advertised. Both live
in the recipe JSON. Distilling burns one blaze powder per 15 minutes, so four per batch.

Cider is the one beverage that comes in two forms depending on what you load: glasses give you
glasses, empty bottles give you bottles. Calvados distils a bottle of cider, so the bottled recipe
is what starts that chain.

Hops seeds drop from grass at 10%, the same way wheat seeds do. Bone meal does not work on hops.

## Notes

Machines run like a furnace — no start button, so there is no packet to forge — tick server-side
only, cache their recipe lookup against inventory changes, and expose a sided inventory so hoppers
feed the inputs and pull only from the output.

Distilling took 72,000 ticks (a real hour) per batch in the legacy version and takes 9,600 here;
brewing went from 18,000 to 6,000. Both numbers live in the recipe JSON if you want them back.
