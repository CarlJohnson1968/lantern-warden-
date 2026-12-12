package com.lanternwarden.client;

import com.lanternwarden.LanternWardenMod;
import com.lanternwarden.entity.LanternWardenEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class LanternWardenRenderer
        extends MobEntityRenderer<LanternWardenEntity, LanternWardenRenderState, LanternWardenModel> {
    private static final Identifier TEXTURE =
            Identifier.of(LanternWardenMod.MOD_ID, "textures/entity/lantern_warden.png");

    public LanternWardenRenderer(EntityRendererFactory.Context context) {
        super(context, new LanternWardenModel(context.getPart(ModModelLayers.LANTERN_WARDEN)), 0.6F);
        this.addFeature(new LanternGlowFeature(this));
    }

    @Override
    public Identifier getTexture(LanternWardenRenderState state) {
        return TEXTURE;
    }

    @Override
    public LanternWardenRenderState createRenderState() {
        return new LanternWardenRenderState();
    }

    @Override
    public void updateRenderState(LanternWardenEntity entity, LanternWardenRenderState state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
        state.swing = entity.getHandSwingProgress(tickDelta);
        state.aggressive = entity.isAttacking();
    }
}
