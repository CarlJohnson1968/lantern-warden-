package com.lanternwarden;

import com.lanternwarden.entity.LanternWardenEntity;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.BiomeKeys;

public final class ModEntities {
    public static final RegistryKey<EntityType<?>> LANTERN_WARDEN_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(LanternWardenMod.MOD_ID, "lantern_warden"));

    public static final EntityType<LanternWardenEntity> LANTERN_WARDEN = Registry.register(
            Registries.ENTITY_TYPE,
            LANTERN_WARDEN_KEY,
            EntityType.Builder.create(LanternWardenEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.9F, 3.8F)
                    .eyeHeight(3.4F)
                    .maxTrackingRange(10)
                    .build(LANTERN_WARDEN_KEY)
    );

    private ModEntities() {
    }

    public static void register() {
        FabricDefaultAttributeRegistry.register(LANTERN_WARDEN, LanternWardenEntity.createAttributes());

        SpawnRestriction.register(
                LANTERN_WARDEN,
                SpawnLocationTypes.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                LanternWardenEntity::canSpawn
        );

        BiomeModifications.addSpawn(
                BiomeSelectors.includeByKey(
                        BiomeKeys.DARK_FOREST,
                        BiomeKeys.FOREST,
                        BiomeKeys.TAIGA,
                        BiomeKeys.OLD_GROWTH_PINE_TAIGA,
                        BiomeKeys.OLD_GROWTH_SPRUCE_TAIGA,
                        BiomeKeys.SWAMP,
                        BiomeKeys.PALE_GARDEN
                ),
                SpawnGroup.MONSTER,
                LANTERN_WARDEN,
                3, 1, 1
        );
    }
}
