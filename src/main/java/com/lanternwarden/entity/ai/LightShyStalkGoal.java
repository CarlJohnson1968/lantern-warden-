package com.lanternwarden.entity.ai;

import com.lanternwarden.entity.LanternWardenEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;

import java.util.EnumSet;

/**
 * While the target carries a light, the warden keeps its distance and watches.
 * After about seven seconds of hesitation it loses patience, gains speed and
 * ignores the light for a few seconds.
 */
public class LightShyStalkGoal extends Goal {
    private static final int PATIENCE_TICKS = 140;
    private static final int BOLD_TICKS = 100;
    private static final double HOLD_BLOCKS = 7.0D;
    private static final double MIN_BLOCKS = 3.0D;

    private final LanternWardenEntity mob;
    private int repathCooldown;

    public LightShyStalkGoal(LanternWardenEntity mob) {
        this.mob = mob;
        this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
    }

    @Override
    public boolean canStart() {
        LivingEntity target = this.mob.getTarget();
        return target != null
                && target.isAlive()
                && this.mob.boldTicks <= 0
                && holdsLight(target)
                && this.mob.squaredDistanceTo(target) > sq(MIN_BLOCKS * this.mob.getScale());
    }

    @Override
    public boolean shouldContinue() {
        return this.canStart();
    }

    @Override
    public boolean shouldRunEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.repathCooldown = 0;
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }

        this.mob.getLookControl().lookAt(target, 30.0F, 30.0F);

        if (this.mob.squaredDistanceTo(target) > sq(HOLD_BLOCKS * this.mob.getScale())) {
            if (--this.repathCooldown <= 0) {
                this.repathCooldown = 10;
                this.mob.getNavigation().startMovingTo(target, 0.7D);
            }
            return;
        }

        this.mob.getNavigation().stop();
        this.mob.hesitation++;

        if (this.mob.hesitation % 60 == 0) {
            this.mob.playSound(SoundEvents.BLOCK_BELL_RESONATE, 0.9F, 0.55F);
        }

        if (this.mob.hesitation >= PATIENCE_TICKS) {
            this.mob.hesitation = 0;
            this.mob.boldTicks = BOLD_TICKS;
            this.mob.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, BOLD_TICKS, 1));
            this.mob.playSound(SoundEvents.BLOCK_BELL_USE, 1.4F, 0.5F);
        }
    }

    private static double sq(double v) {
        return v * v;
    }

    private static boolean holdsLight(LivingEntity entity) {
        return isLight(entity.getMainHandStack()) || isLight(entity.getOffHandStack());
    }

    private static boolean isLight(ItemStack stack) {
        return stack.isOf(Items.TORCH)
                || stack.isOf(Items.SOUL_TORCH)
                || stack.isOf(Items.LANTERN)
                || stack.isOf(Items.SOUL_LANTERN);
    }
}
