# Design

## What the mod does

One mixin, `BlockStateBaseMixin`, injects at the head of `BlockBehaviour.BlockStateBase.getDrops(LootParams.Builder)`. That method is the single entry point vanilla uses to resolve block loot (player breaks, explosions, pistons, leaf decay, `Block.dropResources` in general). `DropRules.allows` decides whether the drops go through; when they don't, the mixin returns an empty list and the vanilla loot table never runs.

Decision order in `DropRules.allows`:

1. Find the first configured rule whose `blocks` match the block (by id or tag). No rule: vanilla behaviour.
2. Look at `LootContextParams.THIS_ENTITY`. If the breaker is not a player and `non_player_breaks` is `VANILLA`, vanilla behaviour. This keeps leaf decay, pistons, flowing water and TNT unchanged by default.
3. Read `LootContextParams.TOOL` (empty stack when absent). The drop is allowed if the tool matches a `tools` entry (item id or `#tag`) or has any enchantment listed in `enchantments`.

Right-click harvesting (sweet berries, cave vines, etc.) does not go through block loot and is untouched.

Default rules, in order: leaves + `leaf_litter` (hoe), saplings (hoe), flowers (hoe or shears), crops + nether wart (hoe), foliage (hoe or shears). All accept Silk Touch. The `foliage` rule covers grass, ferns, dry grass, bushes, `firefly_bush`, `dead_bush`, moss carpets, vines, `hanging_roots` and `glow_lichen` by explicit id, because no single vanilla tag groups ground vegetation. Leaves come before flowers on purpose: since 1.21.5 `#minecraft:flowers` contains `cherry_leaves`, `flowering_azalea_leaves` and `mangrove_propagule`, and `leaf_litter` is in neither `#leaves` nor `#flowers` so it needs the explicit id. Sugar cane, cactus, bamboo, kelp, seagrass, cave vines, sweet berry bush, dripleaves and lily pads are left vanilla by choice.

Config is plain Gson (`config/shut-up-grass.json`), loaded in `onInitialize` and again whenever `MinecraftServer.reloadResources` runs (`/reload`, datapack changes) through `MinecraftServerMixin`. Ids that do not resolve on the running version are skipped with a warning, so the same file works from 1.20 to 26.2.

## Multi-version layout

Stonecutter 0.9.7 with `loom-back-compat` 0.4.2, which picks `fabric-loom-remap` for obfuscated versions (< 26.1) and `fabric-loom` for unobfuscated ones (26.1+), so one `build.gradle.kts` serves both. Mojang mappings everywhere, so class and method names are the same across versions except where Mojang renamed them.

| Node | Ships for | Java |
|---|---|---|
| `1.20.1` | 1.20 – 1.20.1 | 17 |
| `1.20.4` | 1.20.2 – 1.20.4 | 17 |
| `1.20.6` | 1.20.5 – 1.20.6 | 21 |
| `1.21.1` | 1.21 – 1.21.1 | 21 |
| `1.21.4` | 1.21.2 – 1.21.4 | 21 |
| `1.21.5` | 1.21.5 | 21 |
| `1.21.8` | 1.21.6 – 1.21.8 | 21 |
| `1.21.10` | 1.21.9 – 1.21.10 | 21 |
| `1.21.11` | 1.21.11 | 21 |
| `26.1.x` | 26.1 – 26.1.2 | 25 |
| `26.2.x` | 26.2 | 25 |

The shipped range per node lives in `stonecutter.properties.toml` (`mod.mc_compat`, `mod.mc_releases`) and is expanded into `fabric.mod.json`.

The shared source in `src/` is written in the state of the active version (`stonecutter active` in `stonecutter.gradle.kts`, currently `26.2.x`). Stonecutter derives every other version from it, so version-specific code must be authored against the active version and adapted downward. Rule of thumb: keep `26.2.x` active and write new code for 26.2 first.

Version differences that actually matter for this mod, all verified with `javap` on the Loom jars:

- `ResourceLocation` became `Identifier` and `ResourceKey.location()` became `identifier()` in 1.21.11. Handled by global string replacements in `stonecutter.gradle.kts`; the source uses the new names.
- `LootContextParams.TOOL` is a `ContextKey<ItemInstance>` from 26.1 (an interface `ItemStack` implements). `DropRules.tool` narrows it back to `ItemStack` behind `//? if >=26.1`.
- Enchantments on an item are a `Map<Enchantment, Integer>` before 1.20.5 and `ItemEnchantments` of `Holder<Enchantment>` from 1.20.5. Handled in `CompiledRule.hasEnchantment` behind `//? if <1.20.5`.
- `LootContextParam<T>` became `ContextKey<T>` in 1.21.2, but `getOptionalParameter` kept its name, so no change in source.
- `BlockStateBase.getDrops(LootParams.Builder)`, `MinecraftServer.reloadResources(Collection<String>)`, `Registry.getKey`, `Holder.unwrapKey`, `TagKey.create`, `Identifier.tryParse` and `is(TagKey)` on items and block states are identical on every node.

Mixin `compatibilityLevel` and the Java toolchain follow the node (17 / 21 / 25), each subproject gets its own `run/<node>/` directory so worlds are never opened by an older version by accident.

## Adding a version

1. Add it to `settings.gradle.kts` (`versions(...)` or `version("name", "mc")`).
2. Add a `["name"]` section in `stonecutter.properties.toml` with `mod.mc_compat` and `mod.mc_releases`.
3. `./gradlew :name:build`. Fix what breaks with `//? if` conditions or a replacement, checking signatures with `javap -cp ~/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft/minecraft-merged/<mc>-*/*.jar <class>` (or `~/.gradle/caches/fabric-loom/<mc>/minecraft-merged.jar` for 26.1+).
