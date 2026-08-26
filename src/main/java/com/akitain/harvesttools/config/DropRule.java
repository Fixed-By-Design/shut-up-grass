package com.akitain.harvesttools.config;

import java.util.ArrayList;
import java.util.List;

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
}
