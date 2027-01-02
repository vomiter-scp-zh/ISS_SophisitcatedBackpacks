package com.vomiter.iss_soph_bp.data;

import com.vomiter.iss_soph_bp.ISSBackpacks;
import com.vomiter.iss_soph_bp.registry.ISSBPItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ISSBPItemModelProvider extends ItemModelProvider {
    public ISSBPItemModelProvider(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, ISSBackpacks.MODID, existingFiles);
    }

    @Override
    protected void registerModels() {
        basicItem(ISSBPItems.ALCHEMIST_CAULDRON_UPGRADE.get());
        basicItem(ISSBPItems.ALCHEMIST_PUMP_UPGRADE.get());
        basicItem(ISSBPItems.ALCHEMIST_LOGISTIC_UPGRADE.get());
        basicItem(ISSBPItems.INSCRIPTION_TABLE_UPGRADE.get());
        basicItem(ISSBPItems.ARCANE_ANVIL_UPGRADE.get());
        basicItem(ISSBPItems.SCROLL_FORGE_UPGRADE.get());
    }
}
