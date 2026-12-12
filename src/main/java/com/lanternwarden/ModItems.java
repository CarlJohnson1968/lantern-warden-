package com.lanternwarden;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.equipment.EquipmentAsset;
import net.minecraft.item.equipment.EquipmentAssetKeys;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public final class ModItems {
    private static final RegistryKey<Item> SPAWN_EGG_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(LanternWardenMod.MOD_ID, "lantern_warden_spawn_egg"));
    private static final RegistryKey<Item> CLOAK_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of(LanternWardenMod.MOD_ID, "warden_cloak"));
    private static final RegistryKey<EquipmentAsset> CLOAK_ASSET =
            RegistryKey.of(EquipmentAssetKeys.REGISTRY_KEY, Identifier.of(LanternWardenMod.MOD_ID, "warden_cloak"));

    public static final Item LANTERN_WARDEN_SPAWN_EGG = Registry.register(
            Registries.ITEM,
            SPAWN_EGG_KEY,
            new SpawnEggItem(new Item.Settings()
                    .spawnEgg(ModEntities.LANTERN_WARDEN)
                    .registryKey(SPAWN_EGG_KEY))
    );

    /**
     * A tattered cloak worn in the chestplate slot. Cosmetic only: no armor, no flight.
     * It does not need a paid Minecraft account, it works for every player.
     */
    public static final Item WARDEN_CLOAK = Registry.register(
            Registries.ITEM,
            CLOAK_KEY,
            new Item(new Item.Settings()
                    .registryKey(CLOAK_KEY)
                    .maxCount(1)
                    .component(DataComponentTypes.EQUIPPABLE,
                            EquippableComponent.builder(EquipmentSlot.CHEST)
                                    .model(CLOAK_ASSET)
                                    .equipSound(SoundEvents.ITEM_ARMOR_EQUIP_LEATHER)
                                    .build()))
    );

    private ModItems() {
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS)
                .register(entries -> entries.add(LANTERN_WARDEN_SPAWN_EGG));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
                .register(entries -> entries.add(WARDEN_CLOAK));
    }
}
