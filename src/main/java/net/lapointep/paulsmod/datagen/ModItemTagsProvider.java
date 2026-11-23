package net.lapointep.paulsmod.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.lapointep.paulsmod.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.concurrent.CompletableFuture;

public class ModItemTagsProvider extends FabricTagsProvider.ItemTagsProvider {
    public ModItemTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(ItemTags.ARROWS).add(ModItems.TELEPORTER_ARROW.builtInRegistryHolder().key());

        tag(TagKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath("paulsmod", "staff")))
                .add(ModItems.STAFF.builtInRegistryHolder().key());

        tag(TagKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath("paulsmod", "am_staff")))
                .add(ModItems.AM_STAFF.builtInRegistryHolder().key());

        tag(TagKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath("paulsmod", "di_staff")))
                .add(ModItems.DI_STAFF.builtInRegistryHolder().key());

        tag(TagKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath("paulsmod", "em_staff")))
                .add(ModItems.EM_STAFF.builtInRegistryHolder().key());

        tag(TagKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath("paulsmod", "end_staff")))
                .add(ModItems.ECHO_STAFF.builtInRegistryHolder().key());

        tag(TagKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath("paulsmod", "end_staff")))
                .add(ModItems.END_STAFF.builtInRegistryHolder().key());

        tag(ItemTags.SWORDS).add(ModItems.getRK(ModItems.FHAMMER));
        tag(ItemTags.PICKAXES).add(ModItems.getRK(ModItems.FHAMMER));
        tag(ItemTags.SHOVELS).add(ModItems.getRK(ModItems.FHAMMER));
        tag(ItemTags.AXES).add(ModItems.getRK(ModItems.FHAMMER));
        tag(ItemTags.HOES).add(ModItems.getRK(ModItems.FHAMMER));

        // Armor
        tag(ItemTags.HEAD_ARMOR).add(ModItems.getRK(ModItems.S_HELMET));
        tag(ItemTags.HEAD_ARMOR).add(ModItems.getRK(ModItems.G_HELMET));
        tag(ItemTags.HEAD_ARMOR).add(ModItems.getRK(ModItems.C_HELMET));

        tag(ItemTags.CHEST_ARMOR).add(ModItems.getRK(ModItems.S_CHESTPLATE));
        tag(ItemTags.CHEST_ARMOR).add(ModItems.getRK(ModItems.G_CHESTPLATE));
        tag(ItemTags.CHEST_ARMOR).add(ModItems.getRK(ModItems.C_CHESTPLATE));

        tag(ItemTags.LEG_ARMOR).add(ModItems.getRK(ModItems.S_LEGGINGS));
        tag(ItemTags.LEG_ARMOR).add(ModItems.getRK(ModItems.G_LEGGINGS));
        tag(ItemTags.LEG_ARMOR).add(ModItems.getRK(ModItems.C_LEGGINGS));

        tag(ItemTags.FOOT_ARMOR).add(ModItems.getRK(ModItems.S_BOOTS));
        tag(ItemTags.FOOT_ARMOR).add(ModItems.getRK(ModItems.G_BOOTS));
        tag(ItemTags.FOOT_ARMOR).add(ModItems.getRK(ModItems.C_BOOTS));
    }
}
