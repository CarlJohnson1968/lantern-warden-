package com.lanternwarden;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

/** Embers and ash drift off the Lantern Warden's Cloak while it is worn. */
public final class CloakEffects {
    private CloakEffects() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 5 != 0) {
                return;
            }
            for (ServerWorld world : server.getWorlds()) {
                for (ServerPlayerEntity player : world.getPlayers()) {
                    spawnTrail(world, player);
                }
            }
        });
    }

    private static void spawnTrail(ServerWorld world, ServerPlayerEntity player) {
        if (player.isSpectator() || player.isSneaking()
                || !player.getEquippedStack(EquipmentSlot.CHEST).isOf(ModItems.WARDEN_CLOAK)) {
            return;
        }
        double yaw = Math.toRadians(player.getYaw());
        double backX = Math.sin(yaw) * 0.4D;
        double backZ = -Math.cos(yaw) * 0.4D;
        double x = player.getX() + backX;
        double y = player.getY() + 0.9D;
        double z = player.getZ() + backZ;

        world.spawnParticles(ParticleTypes.WHITE_ASH, x, y, z, 2, 0.25D, 0.45D, 0.25D, 0.0D);
        if (player.getRandom().nextInt(3) == 0) {
            world.spawnParticles(ParticleTypes.SMALL_FLAME, x, y - 0.2D, z, 1, 0.15D, 0.3D, 0.15D, 0.004D);
        }
    }
}
