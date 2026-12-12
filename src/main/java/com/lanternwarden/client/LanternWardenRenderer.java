package com.lanternwarden.client;

import com.lanternwarden.LanternWardenMod;
import com.lanternwarden.entity.LanternWardenEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.Identifier;

public class LanternWardenRenderer
        extends MobEntityRenderer<LanternWardenEntity, LivingEntityRenderState, LanternWardenModel> {
    private static final Identifier TEXTURE =
            Identifier.of(LanternWardenMod.MOD_ID, "textures/entity/lantern_warden.png");

    public LanternWardenRenderer(EntityRendererFactory.Context context) {
        super(context, new LanternWardenModel(context.getPart(ModModelLayers.LANTERN_WARDEN)), 0.6F);
    }

    @Override
    public Identifier getTexture(LivingEntityRenderState state) {
        return TEXTURE;
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }
}
