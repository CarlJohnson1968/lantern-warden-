package com.lanternwarden;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public final class ModItems {
    private static final RegistryKey<Item> SPAWN_EGG_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(LanternWardenMod.MOD_ID, "lantern_warden_spawn_egg"));

    public static final Item LANTERN_WARDEN_SPAWN_EGG = Registry.register(
            Registries.ITEM,
            SPAWN_EGG_KEY,
            new SpawnEggItem(new Item.Settings()
                    .spawnEgg(ModEntities.LANTERN_WARDEN)
                    .registryKey(SPAWN_EGG_KEY))
    );

    private ModItems() {
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS)
                .register(entries -> entries.add(LANTERN_WARDEN_SPAWN_EGG));
    }
}
