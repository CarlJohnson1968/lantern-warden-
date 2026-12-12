package com.lanternwarden;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LanternWardenMod implements ModInitializer {
    public static final String MOD_ID = "lanternwarden";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModEntities.register();
        ModItems.register();
        ModCommands.register();
        CloakEffects.register();
        LOGGER.info("The Lantern Warden walks the fog.");
    }
}
