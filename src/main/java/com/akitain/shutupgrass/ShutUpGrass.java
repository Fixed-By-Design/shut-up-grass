package com.akitain.shutupgrass;

import com.akitain.shutupgrass.config.ShutUpGrassConfig;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShutUpGrass implements ModInitializer {
    public static final String MOD_ID = "shut-up-grass";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final String MINECRAFT = /*$ minecraft*/ "26.2";

    @Override
    public void onInitialize() {
        reload();
    }

    public static void reload() {
        ShutUpGrassConfig config = ShutUpGrassConfig.load();
        DropRules.reload(config);
        LOGGER.info("Shut Up, Grass ready for Minecraft {} with {} rules", MINECRAFT, config.rules.size());
    }
}
