# Testing

Every node ships a different jar compiled against a different Minecraft, so each one gets the same checklist. The first block is automated, the second needs a client.

## Automated per node

`python3 scripts/drop_test.py <node>` covers this in about a minute per node.

1. Server boots on the node's Java (17 / 21 / 25) and logs `Shut Up, Grass ready for Minecraft <mc> with 5 rules`.
2. No `Mixin apply failed`, `InjectionError` or `Critical injection` in the log: both injections (`BlockStateBase.getDrops`, `MinecraftServer.reloadResources`) resolved.
3. `config/shut-up-grass.json` is written with the five default rules.
4. Drop matrix over rcon with `non_player_breaks = APPLY_RULES` (rcon has no player entity):

| Block | Hand | Plain pickaxe | Hoe | Shears | Silk Touch |
|---|---|---|---|---|---|
| dirt (no rule) | vanilla | | | | |
| poppy | 0 | 0 | 1 | 1 | 1 |
| oak leaves | | | | 0 | 1 leaves |
| oak sapling | 0 | | 1 | | |
| wheat age 7 | 0 | | wheat + seeds | | |
| nether wart age 3 | 0 | | 2-4 | | |
| grass / short grass | 0 | | | 1 | |
| leaf litter (1.21.5+) | 0 | | 1 | 0 | |
| short dry grass (1.21.5+) | 0 | | | 1 | |
| bush (1.21.5+) | 0 | | 0 (vanilla needs shears) | 1 | 1 |
| poppy, armor stand as breaker | 0 | | | | |

5. `/reload` re-reads the config: flip `non_player_breaks` on disk, run `reload`, the poppy-by-hand result changes without a restart.

## Manual per node (client)

rcon cannot break a block as a player, so the `breaker instanceof Player` path and everything client-side is checked by hand. A survival world with cheats is enough.

1. Break oak leaves by hand: nothing. With a hoe: vanilla table (occasional sapling, stick, apple). With shears: nothing. With a Silk Touch tool: the leaves block.
2. Break a poppy by hand: nothing. With shears or a hoe: poppy.
3. Break a sapling by hand: nothing. With a hoe: sapling.
4. Break mature wheat by hand: nothing. With a hoe: wheat and seeds, Fortune still applies.
5. Break nether wart by hand: nothing. With a hoe: nether wart.
6. Break short grass with shears: grass. By hand: nothing (vanilla would give seeds sometimes).
6b. On 1.21.5+: break leaf litter by hand (nothing), with a hoe (drops), with shears (nothing, it counts as leaves). Break firefly bush by hand (nothing), with hoe or shears (drops). Note bush, short/tall dry grass and dead bush only drop with shears or Silk Touch even in vanilla, so a hoe yields nothing on them although the rule allows it — the mod only gates existing drops, it never adds any.
6c. On 1.21.5+: break sugar cane, a cactus or bamboo by hand: vanilla drops. Right-click a mature sweet berry bush: berries. These are intentionally left ungated.
7. Right-click a sweet berry bush: berries as in vanilla (harvesting does not go through block loot).
8. Non-player breaks with the default `VANILLA` policy stay vanilla: let leaves decay (saplings can drop), push a flower with a piston, flood a wheat field, blow up leaves with TNT.
9. Same four with `APPLY_RULES`: nothing drops.
10. Creative mode: no drops at all, as in vanilla.
11. Join the dev server from a vanilla client of the same version: the mod is server-side only, the client must not be asked for it.
12. Edit `config/shut-up-grass.json` (for example remove the `grass` rule), run `/reload`, verify the change is live.

## What changes between versions

- 1.20.1 / 1.20.4: Java 17 at runtime, enchantments stored as NBT (`{Enchantments:[...]}`), `#minecraft:tall_flowers` exists, `#minecraft:flowers` contains no leaves.
- 1.20.2 has `minecraft:grass`, 1.20.3+ has `minecraft:short_grass`; the `1.20.4` jar runs on both, so the default config lists both ids.
- 1.20.6: Java 21, item components, `[enchantments={levels:{...}}]` syntax, enchantments read through `ItemEnchantments`.
- 1.21.1: data-driven enchantments; check a Silk Touch book applied at an anvil still counts.
- 1.21.4: pale oak leaves and sapling, eyeblossoms, all covered by the vanilla tags.
- 1.21.5: `[enchantments={"minecraft:silk_touch":1}]` syntax, `#minecraft:flowers` now contains `cherry_leaves`, `flowering_azalea_leaves` and `mangrove_propagule` (rule order handles it: leaves and saplings win), `wildflowers` (in `#flowers`, so already gated). New ground plants NOT in any leaf/flower tag are gated by explicit id in the `leaves` and `foliage` rules: `leaf_litter`, `short_dry_grass`, `tall_dry_grass`, `bush`, `firefly_bush`. `#minecraft:tall_flowers` is gone and is ignored. `sugar_cane`, `cactus`, `bamboo`, `kelp`, `seagrass`, `cave_vines`, `sweet_berry_bush`, dripleaves and `lily_pad` are intentionally left vanilla.
- 1.21.11: `ResourceLocation` is `Identifier`, gamerules in a registry; nothing user-visible.
- 26.1.x: Java 25, unobfuscated game, `TOOL` is an `ItemInstance`, `copper_hoe` in `#minecraft:hoes`.
- 26.2.x: item and block id split; Vulkan backend is client-only and irrelevant to this mod.

## Minimum coverage before a release

Automated matrix on all 11 nodes. Manual pass on 1.20.1, 1.20.6, 1.21.5 and 26.2 at least: they sit on the Java, component, flower-tag and unobfuscated boundaries. Other nodes share their code paths.
