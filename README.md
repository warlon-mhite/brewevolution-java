# Brewevolution — Fabric and NeoForge

Grow hops, ferment beer, cider, mead and kvass in the beer barrel, distil vodka, rum, liqueur and
calvados in the alambic, and deal with the consequences.

This is a rewrite of the original Brewevolution 0.2.1, an MCreator mod for Forge.

## Learning by brewing

Brewevolution is meant to be learned at the barrel, not from a wiki. You find out how a brew
behaves by making it: a batch that goes wrong tells you something, and the next one comes out
better for it. Trying, getting it wrong, changing one thing and trying again is the game, not an
obstacle in front of it.

JEI and REI are supported and list every recipe: what goes into a machine and what comes out.
They are there for when you need to look something up. A recipe tells you what to load; how to
brew it well is yours to work out.

## Branches

One branch per Minecraft version, which is the strategy the Fabric docs recommend for a small
number of targets.

| Branch | Minecraft | Parchment | Fabric Loader | Fabric API | NeoForge |
|---|---|---|---|---|---|
| `main` | 1.21.11 | 2025.12.20 | 0.18.2 | 0.139.4+1.21.11 | 21.11.45 |
| `1.21.1` | 1.21.1 | 2024.11.17 | 0.16.5 | 0.103.0+1.21.1 | 21.1.209 |

The code is written in Mojang's names, with Parchment's parameter names and javadoc on top: the
names NeoForge uses too, so one common module serves both loaders.

Develop on `main` and cherry-pick back. The two branches diverge in registration, food components,
block-entity persistence, the `Recipe` interface and client rendering — 1.21.1 predates both the
consumable-component rework (1.21.2) and the storage API (1.21.6). The `1.21.1` commit message
lists every difference. **Diff the branches after every fix**: a bug fixed here is not fixed there.

The build is three projects. `common/` is the mod on plain Minecraft and compiles against vanilla
alone, so nothing in it can reach a loader by accident; what a loader does its own way (a block
entity type, a creative tab, a menu that carries data, a loot table as it loads, compost chances)
is asked of the interfaces in `ch.brewevolution.platform`. `fabric/` and `neoforge/` each hold their
loader's entry points and its side of those interfaces, and compile common's sources into their own
jar. A change to the mod is made once, in `common/`, and both jars carry it; a new platform method is
implemented on both loaders in the same commit.

```
./gradlew build                 # fabric/build/libs/brewevolution-fabric-<ver>+<mcver>.jar
                                # neoforge/build/libs/brewevolution-neoforge-<ver>+<mcver>.jar
./gradlew :fabric:runClient     # name the project: a bare runClient starts both loaders in turn
./gradlew :neoforge:runClient
./gradlew :fabric:runServer     # boots a dedicated server: the cheapest proof every registration works
./gradlew :neoforge:runServer
./gradlew :neoforge:runData     # NeoForge's compost data map, from the same calls Fabric's registry takes
python3 tools/check_assets.py   # resolves every resource reference; run before committing
python3 tools/gates.py          # every gate in one table: resources, both jars, the data run, each loader's server running every machine
python3 tools/twins.py 1.21.1   # what one Minecraft line has that the other has not taken yet
```

A change made on one line is carried to the other as a twin under the same subject; a change that
belongs to one Minecraft only says so with a `Line-only: <version>` trailer. `tools/jar_compare.py`
compares two builds class by class, for a change that should not change the mod.

There is no `runDatagen`. Every model here is hand-authored geometry inherited from the MCreator
workspace, which no provider can express, so the blockstates, models, loot tables and recipes are
maintained as JSON and `tools/check_assets.py` is what keeps them honest — it resolves every
reference, flags textures nothing points at, and checks the recipes against the tags the machines
route by.

## Integrating with this mod

Neither hook needs a compile-time dependency on Brewevolution — a datapack is enough.

**Make your drink intoxicating.** Add its item to `#brewevolution:alcoholic_drinks`:

```json
// data/brewevolution/tags/item/alcoholic_drinks.json
{ "replace": false, "values": ["yourmod:elderflower_wine"] }
```

How hard it hits comes from the `brewevolution:alcohol_strength` component on the item (an int,
roughly 5 for a small beer and 28 for a liqueur); items without it use 15. Intoxication scales with
how full the player is, caps at five minutes, decays down through its tiers as you sober up, and is
cleared by milk like any other effect.

**Add a beverage.** Recipes for all three machines are data, of type `brewevolution:fermenting`:

```json
{
  "type": "brewevolution:fermenting",
  "machine": "beer_barrel",
  "inputs": [
    { "ingredient": "yourmod:elderflower", "count": 6 },
    { "ingredient": "minecraft:sugar", "count": 1 },
    { "ingredient": "brewevolution:glass", "count": 4 }
  ],
  "liquid": "minecraft:water_bucket",
  "result": { "id": "yourmod:elderflower_wine", "count": 4 },
  "container": { "id": "minecraft:bucket", "count": 1 },
  "time": 18000
}
```

`machine` is `beer_barrel`, `alambic` or `press`. There are three solid slots and they match in any
order. `liquid` and `container` are optional, and absent `liquid` means the liquid slot must be
*empty* — that is how the press crushes apples. A part-poured bottle never matches a `liquid`: the
machines want a full container. `time` is in ticks; the shipped beverages take 12,000–72,000.

If you give a recipe a `liquid`, add that item to `#brewevolution:machine_liquids` as well. The
machines route hopper input by that tag: liquids to the liquid slot, fuel to the fuel slot,
everything else to the ingredient slots. The liquid slot accepts nothing outside the tag, by hand
or by hopper, so a liquid left out of it can never be loaded and the recipe never runs.

On 1.21.1, ingredients are `{ "item": "..." }` objects rather than plain strings.

**Other tags:** `#brewevolution:distillery_fuel` (what the alambic burns),
`#brewevolution:machine_liquids`, `#brewevolution:hops` (the beer recipe reads this one, so another
mod's hops brews beer), and the block tag `#brewevolution:machines`. Hops is also in `#c:crops` and
its seeds in `#c:seeds`.

## How a batch works

Load the ingredients *and the vessels* — a barrel brewing beer takes four hops, one wheat, a water
bucket and four mugs, and hands back four mugs of beer plus the empty bucket. A batch serves a
round; you are running a tavern, not filling one glass at a time.

Brewing takes 15 minutes (18,000 ticks) and distilling 60 (72,000), the times the mod has always
advertised. Two beverages are quicker: kvass runs 12,000 and calvados and liqueur 36,000, because
each is a second pass over something already fermented. Distilling burns **one blaze powder per
batch**, which is what the original charged per bottle. Blaze *rods* are not fuel — one rod crafts
into two powder, so burning rods directly would have made crafting them first a free doubling.

Ingredient prices are the original's: four hops to a beer, four crushed apples to a cider, sixteen
baked potatoes or sixteen molasses to a bottle of spirit, thirty-two sweet berries to a liqueur.
A barrel serves four at a time, so it takes sixteen hops to fill four mugs.

The liquid slot holds one bucket or bottle at a time, and the machine hands the empty container
back into it when the batch finishes. Take it out (a hopper underneath will) before the next batch.

**Bottles pour four glasses.** Spirits and cider come out of the machines bottled, never in a glass.
Set an empty glass on a table and right-click it with a full bottle: the glass fills, the bottle
spends one of its four servings — the durability bar shows what is left — and the fourth pour hands
back an empty bottle. This is the only way to fill a glass, and it is where most of the drinks in a
bottle actually come from. Calvados distils a bottle of cider, so cider is what starts that chain.

The press has two recipes and picks between them by whether you gave it a bucket: four apples become
one crushed apple, and sixteen apples with a bucket become apple juice. The original produced both
from one cycle; one output slot cannot hand back two things, so the halves are priced separately at
the same rate.

Hops seeds drop from grass and tall grass at 10%, minus shearing and minus explosions, the way wheat
seeds do. Ferns give nothing. Bone meal does not work on hops.

The tavern sign comes two ways, as it always has, and goes up the way vanilla's hanging signs do:
click the underside of a block and it hangs centred on two iron chains; click the side of a block and
it mounts flat against it. Take away what holds it and it drops. Two chains over planks, a mug and
planks make one.

**Drinking.** Right-click drinks; **sneak**-right-click sets the vessel down on a table (and sneak
also lets you place a bottle beside a glass instead of pouring into it). That is
the opposite of vanilla cake, on purpose: a `BlockItem` places first and drinks only if placement
was refused, so aiming anywhere placeable — the floor, a table, a wall — would put the mug down
instead of drinking it. Right-clicking a vessel that is already on a table picks it back up.

**Cheers.** Press **K** with a drink in hand to raise it; everyone around sees you do it. The key is
under Controls → Brewevolution. None of the following mods is needed, but with them:

- **Player Emotes**: a *Cheers* emote in a Brewevolution section of its emote list, raising whatever
  you hold in your right hand (an empty hand raises an empty fist).
- **Emotecraft**: the first time the game starts with it, a *Cheers* emote and its picture are copied
  into its `emotes` folder. It is yours from then on: delete or change it and it is never copied again
  (delete `config/brewevolution/emotecraft-cheers-added.txt` to have it back).
- **Controlify**: a *Cheers* binding with no default button, and the beer mug in its radial menu.

## Notes

Machines run like a furnace: no start button, so there is no packet to forge. They tick server-side
only, cache their recipe lookup through the same one-entry `MatchGetter` vanilla furnaces use, and
expose a sided inventory so hoppers feed the inputs from the sides and take the drinks — and the
spent containers — from underneath.

Progress crosses the wire as permille, not as a tick count. A property delegate is a signed short,
so a 72,000-tick distillation would arrive as 6,464 and a 36,000-tick one as −29,536.

**Known cost, not yet paid:** the hops crop models are inherited MCreator geometry — 66 cuboids at
stage 7 against vanilla wheat's two crossed planes — and `hops_crop.png` is 128×128 for a 16×16
crop. A large hops farm is by a wide margin this mod's biggest client-side cost. Fixing it is an
art decision, not a code one.
