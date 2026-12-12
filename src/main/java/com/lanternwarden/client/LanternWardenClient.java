package com.lanternwarden.client;

import com.lanternwarden.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class LanternWardenClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(ModModelLayers.LANTERN_WARDEN, LanternWardenModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.LANTERN_WARDEN, LanternWardenRenderer::new);
    }
}
