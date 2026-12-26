package com.akitain.shutupgrass.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class DropRule {
    public String name = "";
    public List<String> blocks = new ArrayList<>();
    public List<String> tools = new ArrayList<>();
    public List<String> enchantments = new ArrayList<>();

    public DropRule() {
    }

    public DropRule(String name, List<String> blocks, List<String> tools, List<String> enchantments) {
        this.name = name;
        this.blocks = blocks;
        this.tools = tools;
        this.enchantments = enchantments;
    }

    // Gson leaves null wherever the JSON says null or has a trailing comma.
    void dropMissingEntries() {
        blocks = withoutNulls(blocks);
        tools = withoutNulls(tools);
        enchantments = withoutNulls(enchantments);
    }

    private static List<String> withoutNulls(List<String> entries) {
        if (entries == null) return new ArrayList<>();
        entries.removeIf(Objects::isNull);
        return entries;
    }
}
