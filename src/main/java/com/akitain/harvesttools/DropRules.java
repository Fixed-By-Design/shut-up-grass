package com.akitain.harvesttools;

import com.akitain.harvesttools.config.DropRule;
import com.akitain.harvesttools.config.HarvestToolsConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
//? if >=26.1
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class DropRules {
    private static List<CompiledRule> rules = List.of();
    private static boolean applyToNonPlayerBreaks = false;

    private DropRules() {
    }

    public static void reload(HarvestToolsConfig config) {
        List<CompiledRule> compiled = new ArrayList<>();
        for (DropRule rule : config.rules) compiled.add(CompiledRule.of(rule));
        rules = List.copyOf(compiled);
        applyToNonPlayerBreaks = config.nonPlayerBreaks == HarvestToolsConfig.NonPlayerBreaks.APPLY_RULES;
    }

    public static boolean allows(BlockBehaviour.BlockStateBase state, LootParams.Builder params) {
        CompiledRule rule = find(state);
        if (rule == null) return true;
        Entity breaker = params.getOptionalParameter(LootContextParams.THIS_ENTITY);
        if (!(breaker instanceof Player) && !applyToNonPlayerBreaks) return true;
        return rule.acceptsTool(tool(params));
    }

    private static ItemStack tool(LootParams.Builder params) {
        //? if >=26.1 {
        ItemInstance tool = params.getOptionalParameter(LootContextParams.TOOL);
        return tool instanceof ItemStack stack ? stack : ItemStack.EMPTY;
        //?} else {
        /*ItemStack tool = params.getOptionalParameter(LootContextParams.TOOL);
        return tool == null ? ItemStack.EMPTY : tool;
        *///?}
    }

    private static CompiledRule find(BlockBehaviour.BlockStateBase state) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        for (CompiledRule rule : rules) {
            if (rule.matchesBlock(state, id)) return rule;
        }
        return null;
    }

    private record CompiledRule(
            String name,
            Set<Identifier> blockIds,
            List<TagKey<Block>> blockTags,
            Set<Identifier> toolIds,
            List<TagKey<Item>> toolTags,
            Set<Identifier> enchantmentIds
    ) {
        static CompiledRule of(DropRule rule) {
            Set<Identifier> blockIds = new HashSet<>();
            List<TagKey<Block>> blockTags = new ArrayList<>();
            Set<Identifier> toolIds = new HashSet<>();
            List<TagKey<Item>> toolTags = new ArrayList<>();
            Set<Identifier> enchantmentIds = new HashSet<>();
            for (String entry : rule.blocks) collect(rule, entry, blockIds, blockTags, Registries.BLOCK);
            for (String entry : rule.tools) collect(rule, entry, toolIds, toolTags, Registries.ITEM);
            for (String entry : rule.enchantments) {
                Identifier id = parse(rule, entry);
                if (id != null) enchantmentIds.add(id);
            }
            return new CompiledRule(rule.name, blockIds, blockTags, toolIds, toolTags, enchantmentIds);
        }

        private static <T> void collect(DropRule rule, String entry, Set<Identifier> ids, List<TagKey<T>> tags, ResourceKey<? extends Registry<T>> registry) {
            boolean isTag = entry.startsWith("#");
            Identifier id = parse(rule, isTag ? entry.substring(1) : entry);
            if (id == null) return;
            if (isTag) tags.add(TagKey.create(registry, id));
            else ids.add(id);
        }

        private static Identifier parse(DropRule rule, String raw) {
            Identifier id = Identifier.tryParse(raw);
            if (id == null) HarvestTools.LOGGER.warn("Rule '{}': ignoring invalid id '{}'", rule.name, raw);
            return id;
        }

        boolean matchesBlock(BlockBehaviour.BlockStateBase state, Identifier id) {
            if (blockIds.contains(id)) return true;
            for (TagKey<Block> tag : blockTags) {
                if (state.is(tag)) return true;
            }
            return false;
        }

        boolean acceptsTool(ItemStack tool) {
            if (toolIds.contains(BuiltInRegistries.ITEM.getKey(tool.getItem()))) return true;
            for (TagKey<Item> tag : toolTags) {
                if (tool.is(tag)) return true;
            }
            return hasEnchantment(tool);
        }

        private boolean hasEnchantment(ItemStack tool) {
            if (enchantmentIds.isEmpty()) return false;
            //? if <1.20.5 {
            /*for (Enchantment enchantment : EnchantmentHelper.getEnchantments(tool).keySet()) {
                if (enchantmentIds.contains(BuiltInRegistries.ENCHANTMENT.getKey(enchantment))) return true;
            }
            *///?} else {
            for (Holder<Enchantment> holder : tool.getEnchantments().keySet()) {
                if (holder.unwrapKey().map(key -> enchantmentIds.contains(key.identifier())).orElse(false)) return true;
            }
            //?}
            return false;
        }
    }
}
