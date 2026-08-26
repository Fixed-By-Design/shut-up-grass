# Shut Up, Grass

Vegetation only drops when you break it with the right tool. Leaves, saplings, flowers, crops and grass need a hoe (or shears for flowers and grass, or any Silk Touch tool); otherwise the block drops nothing. Every rule is configurable.

Fabric, Minecraft 1.20 through 26.2, one codebase built with [Stonecutter](https://stonecutter.kikugie.dev/). No Fabric API dependency.

## Configuration

`config/shut-up-grass.json` is written on first launch. Rules are checked in order and the first one whose `blocks` match wins. A drop is allowed when the held item matches any entry in `tools` or carries any enchantment listed in `enchantments`. Entries starting with `#` are tags.

```json
{
  "non_player_breaks": "VANILLA",
  "rules": [
    {
      "name": "leaves",
      "blocks": ["#minecraft:leaves", "minecraft:leaf_litter"],
      "tools": ["#minecraft:hoes"],
      "enchantments": ["minecraft:silk_touch"]
    }
  ]
}
```

The config is re-read on `/reload`. `non_player_breaks` is `VANILLA` (leaf decay, pistons, water, explosions keep vanilla drops) or `APPLY_RULES` (those breaks drop nothing). Unknown ids and tags are ignored, so one config works on every supported version. Add `minecraft:air` to `tools` to allow bare hands.

See [docs/DESIGN.md](docs/DESIGN.md) for how the mod works and how the multi-version build is laid out.

## Building

```
./gradlew build                 # every supported version, jars in versions/*/build/libs/
./gradlew :1.21.11:build        # one version
./gradlew :26.2.x:runClient     # run a version (run dir: run/26.2.x/)
./gradlew "Set active project to 1.20.1"
```

Java 17, 21 and 25 must be installed; Gradle picks the toolchain per version.

## Testing

`scripts/drop_test.py <node>` prepares `run/<node>` (eula, rcon, `non_player_breaks` set to `APPLY_RULES` because rcon has no player entity), boots the dev server and runs `/loot spawn ... mine ...` against poppies, leaves, saplings, wheat, nether wart and grass with a hand, a hoe, shears, a plain pickaxe and a Silk Touch pickaxe, printing what dropped, then flips `non_player_breaks` on disk and checks `/reload` picks it up. Item syntax and block ids follow the node's Minecraft version.
