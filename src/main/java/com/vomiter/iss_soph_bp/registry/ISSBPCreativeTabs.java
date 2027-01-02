package com.vomiter.iss_soph_bp.registry;

import com.vomiter.iss_soph_bp.ISSBackpacks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ISSBPCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ISSBackpacks.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> UPGRADES =
            TABS.register("upgrades", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.iss_soph_bp.upgrades"))
                    .icon(() -> new ItemStack(ISSBPItems.ALCHEMIST_CAULDRON_UPGRADE.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ISSBPItems.ALCHEMIST_CAULDRON_UPGRADE.get());
                        output.accept(ISSBPItems.ALCHEMIST_PUMP_UPGRADE.get());
                        output.accept(ISSBPItems.ALCHEMIST_LOGISTIC_UPGRADE.get());
                        output.accept(ISSBPItems.INSCRIPTION_TABLE_UPGRADE.get());
                        output.accept(ISSBPItems.ARCANE_ANVIL_UPGRADE.get());
                        output.accept(ISSBPItems.SCROLL_FORGE_UPGRADE.get());
                    })
                    .build());
}
