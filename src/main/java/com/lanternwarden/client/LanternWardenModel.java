package com.lanternwarden.client;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.util.math.MathHelper;

/**
 * Model layout (pixels, feet at y = 24, up is negative):
 * a ragged cloak with swaying hem strips, narrow shoulders with hanging chains,
 * a thin neck, an iron lantern head, two long arms with hands, and a hooked pole
 * with a small lantern swinging from its tip.
 */
public class LanternWardenModel extends EntityModel<LanternWardenRenderState> {
    private static final float RAD = 0.017453292F;
    private static final float PI = 3.1415927F;

    private final ModelPart cloak;
    private final ModelPart stripFrontLeft;
    private final ModelPart stripFrontRight;
    private final ModelPart stripBackLeft;
    private final ModelPart stripBackRight;
    private final ModelPart shoulders;
    private final ModelPart chainLeft;
    private final ModelPart chainRight;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftHand;
    private final ModelPart rightHand;
    private final ModelPart pole;
    private final ModelPart pendant;

    public LanternWardenModel(ModelPart root) {
        super(root);
        this.cloak = root.getChild("cloak");
        this.stripFrontLeft = this.cloak.getChild("strip_fl");
        this.stripFrontRight = this.cloak.getChild("strip_fr");
        this.stripBackLeft = this.cloak.getChild("strip_bl");
        this.stripBackRight = this.cloak.getChild("strip_br");
        this.shoulders = root.getChild("shoulders");
        this.chainLeft = this.shoulders.getChild("chain_l");
        this.chainRight = this.shoulders.getChild("chain_r");
        this.neck = root.getChild("neck");
        this.head = root.getChild("head");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftHand = this.leftArm.getChild("hand");
        this.rightHand = this.rightArm.getChild("hand");
        this.pole = root.getChild("pole");
        this.pendant = this.pole.getChild("pendant");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        ModelPartData cloak = root.addChild("cloak",
                ModelPartBuilder.create().uv(0, 0).cuboid(-6.0F, 0.0F, -3.5F, 12.0F, 26.0F, 7.0F),
                ModelTransform.origin(0.0F, -2.0F, 0.0F));
        cloak.addChild("strip_fl",
                ModelPartBuilder.create().uv(44, 0).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 8.0F, 1.0F),
                ModelTransform.origin(-3.5F, 18.0F, -4.0F));
        cloak.addChild("strip_fr",
                ModelPartBuilder.create().uv(52, 0).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 8.0F, 1.0F),
                ModelTransform.origin(3.5F, 18.0F, -4.0F));
        cloak.addChild("strip_bl",
                ModelPartBuilder.create().uv(44, 9).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 8.0F, 1.0F),
                ModelTransform.origin(-3.5F, 18.0F, 4.0F));
        cloak.addChild("strip_br",
                ModelPartBuilder.create().uv(52, 9).cuboid(-1.5F, 0.0F, -0.5F, 3.0F, 8.0F, 1.0F),
                ModelTransform.origin(3.5F, 18.0F, 4.0F));

        ModelPartData shoulders = root.addChild("shoulders",
                ModelPartBuilder.create().uv(0, 33).cuboid(-8.0F, 0.0F, -3.0F, 16.0F, 8.0F, 6.0F),
                ModelTransform.origin(0.0F, -10.0F, 0.0F));
        shoulders.addChild("chain_l",
                ModelPartBuilder.create().uv(60, 0).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 10.0F, 1.0F),
                ModelTransform.origin(-5.0F, 2.0F, -4.5F));
        shoulders.addChild("chain_r",
                ModelPartBuilder.create().uv(60, 12).cuboid(-0.5F, 0.0F, -0.5F, 1.0F, 10.0F, 1.0F),
                ModelTransform.origin(5.0F, 2.0F, -4.5F));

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

        ModelPartData leftArm = root.addChild("left_arm",
                ModelPartBuilder.create().uv(96, 40).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 22.0F, 2.0F),
                ModelTransform.origin(-9.0F, -9.0F, 0.0F));
        leftArm.addChild("hand",
                ModelPartBuilder.create().uv(120, 40).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                ModelTransform.origin(0.0F, 22.0F, 0.0F));

        ModelPartData rightArm = root.addChild("right_arm",
                ModelPartBuilder.create().uv(104, 40).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 22.0F, 2.0F),
                ModelTransform.origin(9.0F, -9.0F, 0.0F));
        rightArm.addChild("hand",
                ModelPartBuilder.create().uv(120, 40).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                ModelTransform.origin(0.0F, 22.0F, 0.0F));

        ModelPartData pole = root.addChild("pole",
                ModelPartBuilder.create().uv(112, 0).cuboid(-1.0F, -36.0F, -1.0F, 2.0F, 60.0F, 2.0F),
                ModelTransform.origin(-10.0F, 0.0F, -12.0F));
        pole.addChild("hook",
                ModelPartBuilder.create().uv(64, 41).cuboid(-1.0F, -38.0F, -1.0F, 2.0F, 2.0F, 6.0F),
                ModelTransform.NONE);
        pole.addChild("hook_tip",
                ModelPartBuilder.create().uv(80, 41).cuboid(-1.0F, -38.0F, 3.0F, 2.0F, 6.0F, 2.0F),
                ModelTransform.NONE);
        pole.addChild("pendant",
                ModelPartBuilder.create().uv(44, 18).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F),
                ModelTransform.origin(0.0F, -31.0F, 4.0F));

        return TexturedModelData.of(data, 128, 64);
    }

    @Override
    public void setAngles(LanternWardenRenderState state) {
        super.setAngles(state);

        float age = state.age;
        float t = age * 0.05F;
        float walk = state.limbSwingAnimationProgress * 0.5F;
        float amp = Math.min(1.0F, state.limbSwingAmplitude * 2.0F);
        float idle = 1.0F - amp;
        float hunting = state.aggressive ? 1.0F : 0.0F;
        float atk = MathHelper.sin(state.swing * PI);

        // Slow breathing.
        float breath = MathHelper.sin(t * 1.4F);
        this.shoulders.yScale = 1.0F + breath * 0.012F;
        this.cloak.xScale = 1.0F + breath * 0.008F;
        this.cloak.zScale = 1.0F + breath * 0.008F;

        // The lantern swings like it hangs on a chain, and the flame flickers.
        float scan = MathHelper.sin(t * 0.35F) * 0.45F * idle * (1.0F - hunting);
        this.head.yaw = state.relativeHeadYaw * RAD * 0.6F + scan;
        this.head.pitch = state.pitch * RAD * 0.5F + MathHelper.sin(t * 0.8F) * 0.04F + atk * 0.4F;
        this.head.roll = MathHelper.sin(t * 1.9F) * 0.07F + MathHelper.sin(t * 0.73F) * 0.05F;
        float flicker = 1.0F + MathHelper.sin(age * 0.9F) * 0.012F + MathHelper.sin(age * 2.3F) * 0.01F;
        this.head.xScale = flicker;
        this.head.zScale = flicker;
        this.neck.yaw = this.head.yaw * 0.5F;
        this.neck.pitch = MathHelper.sin(t * 0.8F) * 0.03F;

        // Cloak and tattered hem.
        this.cloak.pitch = MathHelper.sin(walk) * 0.06F * amp + MathHelper.sin(t) * 0.015F;
        this.cloak.roll = MathHelper.sin(t * 0.7F) * 0.025F;
        this.shoulders.roll = MathHelper.sin(t * 0.7F) * 0.015F + MathHelper.sin(walk) * 0.03F * amp;

        this.stripFrontLeft.pitch = MathHelper.sin(t * 2.2F) * 0.14F + MathHelper.sin(walk) * 0.1F * amp;
        this.stripFrontRight.pitch = MathHelper.sin(t * 2.2F + 1.3F) * 0.14F + MathHelper.sin(walk + 1.0F) * 0.1F * amp;
        this.stripBackLeft.pitch = -MathHelper.sin(t * 2.2F + 2.1F) * 0.14F - MathHelper.sin(walk) * 0.1F * amp;
        this.stripBackRight.pitch = -MathHelper.sin(t * 2.2F + 3.4F) * 0.14F - MathHelper.sin(walk + 1.0F) * 0.1F * amp;
        this.stripFrontLeft.roll = MathHelper.sin(t * 1.6F) * 0.08F;
        this.stripFrontRight.roll = MathHelper.sin(t * 1.6F + 1.9F) * 0.08F;
        this.stripBackLeft.roll = MathHelper.sin(t * 1.6F + 3.0F) * 0.08F;
        this.stripBackRight.roll = MathHelper.sin(t * 1.6F + 4.4F) * 0.08F;

        // Chains rattle against the chest.
        this.chainLeft.pitch = MathHelper.sin(t * 1.9F) * 0.18F + MathHelper.sin(walk) * 0.2F * amp;
        this.chainRight.pitch = MathHelper.sin(t * 1.9F + 2.0F) * 0.18F - MathHelper.sin(walk) * 0.2F * amp;
        this.chainLeft.roll = MathHelper.sin(t * 1.3F) * 0.1F;
        this.chainRight.roll = MathHelper.sin(t * 1.3F + 1.5F) * 0.1F;

        // Arms: the pole arm lifts and strikes, the other drifts and twitches.
        this.leftArm.pitch = -0.6F + MathHelper.sin(t * 1.1F) * 0.025F - atk * 1.1F;
        this.leftArm.roll = 0.05F + MathHelper.sin(t * 0.6F) * 0.02F;
        this.rightArm.pitch = MathHelper.sin(walk + PI) * 0.25F * amp + MathHelper.sin(t * 1.3F) * 0.05F - atk * 0.9F;
        this.rightArm.roll = -0.08F + MathHelper.sin(t * 0.8F) * 0.03F;
        this.leftHand.pitch = MathHelper.sin(t * 2.0F) * 0.1F;
        this.rightHand.pitch = MathHelper.sin(t * 2.0F + 1.7F) * 0.18F - atk * 0.4F;

        // The pole and the little lantern hanging from its hook.
        this.pole.pitch = MathHelper.sin(walk) * 0.04F * amp + MathHelper.sin(t * 0.9F) * 0.015F - atk * 1.1F;
        this.pole.roll = MathHelper.sin(t * 0.7F) * 0.01F;
        this.pendant.pitch = MathHelper.sin(t * 2.3F) * 0.35F + MathHelper.sin(walk * 1.5F) * 0.3F * amp;
        this.pendant.roll = MathHelper.sin(t * 1.7F) * 0.3F;
    }
}
