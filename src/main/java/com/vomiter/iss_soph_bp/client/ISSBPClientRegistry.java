package com.vomiter.iss_soph_bp.client;

import com.vomiter.iss_soph_bp.ISSBackpacks;
import com.vomiter.iss_soph_bp.registry.ISSBPContainers;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.*;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.render.AlchemistCauldronRenderHelper;
import com.vomiter.iss_soph_bp.upgrade.alchemist_logistic.AlchemistLogisticContainer;
import com.vomiter.iss_soph_bp.upgrade.alchemist_logistic.AlchemistLogisticTab;
import com.vomiter.iss_soph_bp.upgrade.alchemist_logistic.AlchemistLogisticWrapper;
import com.vomiter.iss_soph_bp.upgrade.alchemist_pump.AlchemistPumpTab;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeContainer;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeWrapper;
import com.vomiter.iss_soph_bp.upgrade.inscription_table.InscriptionTableContainer;
import com.vomiter.iss_soph_bp.upgrade.inscription_table.InscriptionTableTab;
import com.vomiter.iss_soph_bp.upgrade.inscription_table.InscriptionTableWrapper;
import com.vomiter.iss_soph_bp.upgrade.arcane_anvil.ArcaneAnvilContainer;
import com.vomiter.iss_soph_bp.upgrade.arcane_anvil.ArcaneAnvilTab;
import com.vomiter.iss_soph_bp.upgrade.arcane_anvil.ArcaneAnvilWrapper;
import com.vomiter.iss_soph_bp.upgrade.scroll_forge.ScrollForgeContainer;
import com.vomiter.iss_soph_bp.upgrade.scroll_forge.ScrollForgeTab;
import com.vomiter.iss_soph_bp.upgrade.scroll_forge.ScrollForgeWrapper;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeGuiManager;

@EventBusSubscriber(modid = ISSBackpacks.MODID, value = Dist.CLIENT)
public final class ISSBPClientRegistry {
    private ISSBPClientRegistry() {
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(AlchemistCauldronRenderHelper::initiate);
        event.enqueueWork(() ->
        {
            UpgradeGuiManager.<AlchemistCauldronWrapper, AlchemistCauldronContainer, AlchemistCauldronTab>registerTab(
                    ISSBPContainers.ALCHEMIST_CAULDRON,
                    (container, position, screen) -> new AlchemistCauldronTab(
                            container, position, screen,
                            Component.translatableWithFallback(
                                    "gui.iss_soph_bp.alchemist_cauldron", "Alchemist Cauldron"),
                            Component.translatableWithFallback(
                                    "gui.iss_soph_bp.alchemist_cauldron.tooltip", "Alchemist Cauldron")));

            UpgradeGuiManager.registerInventoryControl(
                    ISSBPContainers.ALCHEMIST_CAULDRON,
                    AlchemistCauldronInventoryControl::new
            );

            UpgradeGuiManager.<PumpUpgradeWrapper, PumpUpgradeContainer, AlchemistPumpTab>registerTab(
                    ISSBPContainers.ALCHEMIST_PUMP, AlchemistPumpTab::new);

            UpgradeGuiManager.<AlchemistLogisticWrapper, AlchemistLogisticContainer, AlchemistLogisticTab>registerTab(
                    ISSBPContainers.ALCHEMIST_LOGISTIC, AlchemistLogisticTab::new);

            UpgradeGuiManager.<InscriptionTableWrapper, InscriptionTableContainer, InscriptionTableTab>registerTab(
                    ISSBPContainers.INSCRIPTION_TABLE,
                    (container, position, screen) -> new InscriptionTableTab(
                            container, position, screen,
                            Component.translatableWithFallback(
                                    "gui.iss_soph_bp.inscription_table", "Inscription Table"),
                            Component.translatableWithFallback(
                                    "gui.iss_soph_bp.inscription_table.tooltip", "Inscription Table")));

            UpgradeGuiManager.<ArcaneAnvilWrapper, ArcaneAnvilContainer, ArcaneAnvilTab>registerTab(
                    ISSBPContainers.ARCANE_ANVIL,
                    (container, position, screen) -> new ArcaneAnvilTab(
                            container, position, screen,
                            Component.translatableWithFallback(
                                    "gui.iss_soph_bp.arcane_anvil", "Arcane Anvil"),
                            Component.translatableWithFallback(
                                    "gui.iss_soph_bp.arcane_anvil.tooltip", "Arcane Anvil")));

            UpgradeGuiManager.<ScrollForgeWrapper, ScrollForgeContainer, ScrollForgeTab>registerTab(
                    ISSBPContainers.SCROLL_FORGE,
                    (container, position, screen) -> new ScrollForgeTab(
                            container, position, screen,
                            Component.translatableWithFallback(
                                    "gui.iss_soph_bp.scroll_forge", "Scroll Forge"),
                            Component.translatableWithFallback(
                                    "gui.iss_soph_bp.scroll_forge.tooltip", "Scroll Forge")));

        });
    }
}
