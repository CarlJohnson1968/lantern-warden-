package com.lanternwarden.entity.ai;

import com.lanternwarden.entity.LanternWardenEntity;
import net.minecraft.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * While a player stares at the warden from far away it stands perfectly still.
 * The moment they look away, it moves again.
 */
public class FreezeWhenWatchedGoal extends Goal {
    private final LanternWardenEntity mob;

    public FreezeWhenWatchedGoal(LanternWardenEntity mob) {
        this.mob = mob;
        this.setControls(EnumSet.of(Control.MOVE));
    }

    @Override
    public boolean canStart() {
        return this.mob.isWatched();
    }

    @Override
    public boolean shouldContinue() {
        return this.mob.isWatched();
    }

    @Override
    public boolean shouldRunEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.mob.getNavigation().stop();
    }
}
