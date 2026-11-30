package net.lapointep.paulsmod.item;

import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

public class ModArmorMaterials {
    public static final int BASE_DURABILITY = 37;

    public static final ResourceKey<EquipmentAsset> S_ARMOR_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath("paulsmod", "s_armor"));
    public static final TagKey<Item> REPAIRS_S_ARMOR = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("paulsmod", "repairs_s_armor"));
    public static final ArmorMaterial S_ARMOR = new ArmorMaterial(
            BASE_DURABILITY,
            Map.of(
                    ArmorType.HELMET, 10,
                    ArmorType.CHESTPLATE, 16,
                    ArmorType.LEGGINGS, 12,
                    ArmorType.BOOTS, 8
            ),
            15, // Enchantability
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            5.0F, // Toughness
            0.3F, // Knockback resistance
            REPAIRS_S_ARMOR,
            S_ARMOR_ASSET
    );

    public static final ResourceKey<EquipmentAsset> G_ARMOR_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath("paulsmod", "g_armor"));
    public static final TagKey<Item> REPAIRS_G_ARMOR = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("paulsmod", "repairs_g_armor"));
    public static final ArmorMaterial G_ARMOR = new ArmorMaterial(
            BASE_DURABILITY,
            Map.of(
                    ArmorType.HELMET, 8,
                    ArmorType.CHESTPLATE, 4,
                    ArmorType.LEGGINGS, 10,
                    ArmorType.BOOTS, 6
            ),
            15, // Enchantability
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            4.0F, // Toughness
            0.2F, // Knockback resistance
            REPAIRS_G_ARMOR,
            G_ARMOR_ASSET
    );

    public static final ResourceKey<EquipmentAsset> C_ARMOR_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath("paulsmod", "c_armor"));
    public static final TagKey<Item> REPAIRS_C_ARMOR = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("paulsmod", "repairs_c_armor"));
    public static final ArmorMaterial C_ARMOR = new ArmorMaterial(
            BASE_DURABILITY,
            Map.of(
                    ArmorType.HELMET, 8,
                    ArmorType.CHESTPLATE, 4,
                    ArmorType.LEGGINGS, 10,
                    ArmorType.BOOTS, 6
            ),
            15, // Enchantability
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            4.0F, // Toughness
            0.2F, // Knockback resistance
            REPAIRS_C_ARMOR,
            C_ARMOR_ASSET
    );


}