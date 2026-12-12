package com.lanternwarden.client;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.math.MathHelper;

/**
 * Model layout (pixels, feet at y = 24, up is negative):
 * a ragged cloak, narrow shoulders, a thin neck, an iron lantern head,
 * two long arms and a hooked pole held in the left hand.
 */
public class LanternWardenModel extends EntityModel<LivingEntityRenderState> {
    private static final float RAD = 0.017453292F;

    private final ModelPart cloak;
    private final ModelPart shoulders;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart pole;

    public LanternWardenModel(ModelPart root) {
        super(root);
        this.cloak = root.getChild("cloak");
        this.shoulders = root.getChild("shoulders");
        this.neck = root.getChild("neck");
        this.head = root.getChild("head");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.pole = root.getChild("pole");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        root.addChild("cloak",
                ModelPartBuilder.create().uv(0, 0).cuboid(-6.0F, 0.0F, -3.5F, 12.0F, 26.0F, 7.0F),
                ModelTransform.origin(0.0F, -2.0F, 0.0F));

        root.addChild("shoulders",
                ModelPartBuilder.create().uv(0, 33).cuboid(-8.0F, 0.0F, -3.0F, 16.0F, 8.0F, 6.0F),
                ModelTransform.origin(0.0F, -10.0F, 0.0F));

        root.addChild("neck",
                ModelPartBuilder.create().uv(0, 47).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                ModelTransform.origin(0.0F, -18.0F, 0.0F));

        root.addChild("head",
                ModelPartBuilder.create()
                        .uv(64, 17).cuboid(-4.5F, -3.0F, -4.5F, 9.0F, 3.0F, 9.0F)
                        .uv(64, 0).cuboid(-3.5F, -13.0F, -3.5F, 7.0F, 10.0F, 7.0F)
                        .uv(64, 29).cuboid(-4.5F, -16.0F, -4.5F, 9.0F, 3.0F, 9.0F)
                        .uv(100, 17).cuboid(-1.0F, -19.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                ModelTransform.origin(0.0F, -18.0F, 0.0F));

        root.addChild("left_arm",
                ModelPartBuilder.create().uv(96, 40).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 22.0F, 2.0F),
                ModelTransform.origin(-9.0F, -9.0F, 0.0F));

        root.addChild("right_arm",
                ModelPartBuilder.create().uv(104, 40).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 22.0F, 2.0F),
                ModelTransform.origin(9.0F, -9.0F, 0.0F));

        ModelPartData pole = root.addChild("pole",
                ModelPartBuilder.create().uv(112, 0).cuboid(-1.0F, -36.0F, -1.0F, 2.0F, 60.0F, 2.0F),
                ModelTransform.origin(-10.0F, 0.0F, -12.0F));

        pole.addChild("hook",
                ModelPartBuilder.create().uv(64, 41).cuboid(-1.0F, -38.0F, -1.0F, 2.0F, 2.0F, 6.0F),
                ModelTransform.NONE);

        pole.addChild("hook_tip",
                ModelPartBuilder.create().uv(80, 41).cuboid(-1.0F, -38.0F, 3.0F, 2.0F, 6.0F, 2.0F),
                ModelTransform.NONE);

        return TexturedModelData.of(data, 128, 64);
    }

    @Override
    public void setAngles(LivingEntityRenderState state) {
        super.setAngles(state);

        float t = state.age * 0.06F;
        float walk = state.limbSwingAnimationProgress * 0.5F;
        float amp = Math.min(1.0F, state.limbSwingAmplitude * 2.0F);

        this.head.yaw = state.relativeHeadYaw * RAD * 0.6F;
        this.head.pitch = state.pitch * RAD * 0.5F;
        this.head.roll = MathHelper.sin(t * 0.9F) * 0.03F;

        this.neck.yaw = this.head.yaw * 0.5F;

        this.cloak.pitch = MathHelper.sin(walk) * 0.06F * amp + MathHelper.sin(t) * 0.01F;
        this.cloak.roll = MathHelper.sin(t * 0.7F) * 0.02F;
        this.shoulders.roll = MathHelper.sin(t * 0.7F) * 0.015F;

        this.leftArm.pitch = -0.6F + MathHelper.sin(t * 1.1F) * 0.02F;
        this.leftArm.roll = 0.05F;

        this.rightArm.pitch = MathHelper.sin(walk + 3.1416F) * 0.25F * amp + MathHelper.sin(t * 1.3F) * 0.04F;
        this.rightArm.roll = -0.08F;

        this.pole.pitch = MathHelper.sin(walk) * 0.04F * amp;
        this.pole.roll = MathHelper.sin(t * 0.7F) * 0.01F;
    }
}
