package com.lanternwarden;

import com.lanternwarden.entity.LanternWardenEntity;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public final class ModCommands {
    private ModCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("lanternwarden")
                        .requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
                        .then(CommandManager.literal("height")
                                .then(CommandManager.argument("feet",
                                                DoubleArgumentType.doubleArg(
                                                        LanternWardenEntity.MIN_HEIGHT_FEET,
                                                        LanternWardenEntity.HARD_MAX_HEIGHT_FEET))
                                        .executes(context -> {
                                            double feet = DoubleArgumentType.getDouble(context, "feet");
                                            ServerCommandSource source = context.getSource();
                                            ServerWorld world = source.getWorld();
                                            Vec3d pos = source.getPosition();
                                            Box area = new Box(pos, pos).expand(160.0D);
                                            List<LanternWardenEntity> wardens =
                                                    world.getEntitiesByClass(LanternWardenEntity.class, area, w -> true);
                                            for (LanternWardenEntity warden : wardens) {
                                                warden.setTargetHeightFeet(feet);
                                            }
                                            int count = wardens.size();
                                            source.sendFeedback(() -> Text.literal(
                                                    "Lantern Wardens nearby (" + count + ") are now rising to "
                                                            + (int) feet + " ft."), true);
                                            return count;
                                        })))
                        .then(CommandManager.literal("gamemode")
                                .then(CommandManager.argument("enabled", BoolArgumentType.bool())
                                        .executes(context -> {
                                            boolean enabled = BoolArgumentType.getBool(context, "enabled");
                                            LanternWardenEntity.forceSurvival = enabled;
                                            context.getSource().sendFeedback(() -> Text.literal(
                                                    "Lantern Wardens " + (enabled ? "will" : "will no longer")
                                                            + " force Creative players into Survival or Adventure."), true);
                                            return enabled ? 1 : 0;
                                        })))));
    }
}
