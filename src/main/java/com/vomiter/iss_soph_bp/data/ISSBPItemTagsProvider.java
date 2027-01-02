package com.vomiter.iss_soph_bp.data;

import com.vomiter.iss_soph_bp.ISSBackpacks;
import com.vomiter.iss_soph_bp.registry.ISSBPItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class ISSBPItemTagsProvider extends IntrinsicHolderTagsProvider<Item> {
    private static final TagKey<Item> BACKPACK_UPGRADES =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("sophisticatedbackpacks", "upgrade"));

    public ISSBPItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper existingFiles) {
        super(output, Registries.ITEM, lookup, item -> item.builtInRegistryHolder().key(),
                ISSBackpacks.MODID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        tag(BACKPACK_UPGRADES)
                .add(ISSBPItems.ALCHEMIST_CAULDRON_UPGRADE.get())
                .add(ISSBPItems.ALCHEMIST_PUMP_UPGRADE.get())
                .add(ISSBPItems.ALCHEMIST_LOGISTIC_UPGRADE.get())
                .add(ISSBPItems.INSCRIPTION_TABLE_UPGRADE.get())
                .add(ISSBPItems.ARCANE_ANVIL_UPGRADE.get())
                .add(ISSBPItems.SCROLL_FORGE_UPGRADE.get());
    }
}
