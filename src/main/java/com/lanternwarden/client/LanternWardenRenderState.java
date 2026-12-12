package com.lanternwarden.client;

import net.minecraft.client.render.entity.state.LivingEntityRenderState;

public class LanternWardenRenderState extends LivingEntityRenderState {
    /** Progress of the current arm swing, 0 to 1. */
    public float swing;
    /** True while the warden is hunting a target. */
    public boolean aggressive;
}
