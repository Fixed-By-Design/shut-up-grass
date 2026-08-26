package com.akitain.harvesttools.config;

import com.akitain.harvesttools.HarvestTools;
import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class HarvestToolsConfig {
    private static final Gson GSON = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .setPrettyPrinting()
            .create();
    private static final String FILE_NAME = HarvestTools.MOD_ID + ".json";

    public NonPlayerBreaks nonPlayerBreaks = NonPlayerBreaks.VANILLA;
    public List<DropRule> rules = defaultRules();

    public enum NonPlayerBreaks { VANILLA, APPLY_RULES }

    public static HarvestToolsConfig load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
        if (!Files.exists(file)) return writeDefaults(file);
        try {
            HarvestToolsConfig config = GSON.fromJson(Files.readString(file), HarvestToolsConfig.class);
            if (config == null) return writeDefaults(file);
            if (config.rules == null) config.rules = new ArrayList<>();
            if (config.nonPlayerBreaks == null) config.nonPlayerBreaks = NonPlayerBreaks.VANILLA;
            return config;
        } catch (IOException | RuntimeException e) {
            HarvestTools.LOGGER.error("Could not read {}, falling back to defaults", file, e);
            return new HarvestToolsConfig();
        }
    }

    private static HarvestToolsConfig writeDefaults(Path file) {
        HarvestToolsConfig config = new HarvestToolsConfig();
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(config));
        } catch (IOException e) {
            HarvestTools.LOGGER.error("Could not write default config to {}", file, e);
        }
        return config;
    }

    private static List<DropRule> defaultRules() {
        List<String> silkTouch = List.of("minecraft:silk_touch");
        List<String> hoe = List.of("#minecraft:hoes");
        List<String> hoeOrShears = List.of("#minecraft:hoes", "minecraft:shears");
        List<DropRule> rules = new ArrayList<>();
        rules.add(new DropRule("leaves", List.of("#minecraft:leaves"), hoe, silkTouch));
        rules.add(new DropRule("saplings", List.of("#minecraft:saplings"), hoe, silkTouch));
        rules.add(new DropRule("flowers", List.of("#minecraft:flowers", "#minecraft:small_flowers", "#minecraft:tall_flowers"), hoeOrShears, silkTouch));
        rules.add(new DropRule("crops", List.of("#minecraft:crops", "minecraft:nether_wart"), hoe, silkTouch));
        rules.add(new DropRule("grass", List.of("minecraft:grass", "minecraft:short_grass", "minecraft:tall_grass", "minecraft:fern", "minecraft:large_fern"), hoeOrShears, silkTouch));
        return rules;
    }
}
