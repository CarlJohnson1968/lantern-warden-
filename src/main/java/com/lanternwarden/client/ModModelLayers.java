package com.lanternwarden.client;

import com.lanternwarden.LanternWardenMod;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public final class ModModelLayers {
    public static final EntityModelLayer LANTERN_WARDEN =
            new EntityModelLayer(Identifier.of(LanternWardenMod.MOD_ID, "lantern_warden"), "main");

    private ModModelLayers() {
    }
}
