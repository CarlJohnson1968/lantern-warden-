package com.lanternwarden.client;

import com.lanternwarden.LanternWardenMod;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.util.Identifier;

/** Draws the lantern glass at full brightness, even in total darkness. */
public class LanternGlowFeature extends EyesFeatureRenderer<LanternWardenRenderState, LanternWardenModel> {
    private static final RenderLayer GLOW = RenderLayers.eyes(
            Identifier.of(LanternWardenMod.MOD_ID, "textures/entity/lantern_warden_glow.png"));

    public LanternGlowFeature(FeatureRendererContext<LanternWardenRenderState, LanternWardenModel> context) {
        super(context);
    }

    @Override
    public RenderLayer getEyesTexture() {
        return GLOW;
    }
}
