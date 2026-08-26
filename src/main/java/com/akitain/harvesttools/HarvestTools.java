package com.akitain.harvesttools;

import com.akitain.harvesttools.config.HarvestToolsConfig;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HarvestTools implements ModInitializer {
    public static final String MOD_ID = "harvest-tools";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final String MINECRAFT = /*$ minecraft*/ "26.2";

    @Override
    public void onInitialize() {
        reload();
    }

    public static void reload() {
        HarvestToolsConfig config = HarvestToolsConfig.load();
        DropRules.reload(config);
        LOGGER.info("Harvest Tools ready for Minecraft {} with {} rules", MINECRAFT, config.rules.size());
    }
}
