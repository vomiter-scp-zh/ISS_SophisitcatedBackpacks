package com.vomiter.iss_soph_bp.registry;

import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronContainer;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronWrapper;
import com.vomiter.iss_soph_bp.upgrade.inscription_table.InscriptionTableContainer;
import com.vomiter.iss_soph_bp.upgrade.inscription_table.InscriptionTableWrapper;
import com.vomiter.iss_soph_bp.upgrade.arcane_anvil.ArcaneAnvilContainer;
import com.vomiter.iss_soph_bp.upgrade.arcane_anvil.ArcaneAnvilWrapper;
import com.vomiter.iss_soph_bp.upgrade.scroll_forge.ScrollForgeContainer;
import com.vomiter.iss_soph_bp.upgrade.scroll_forge.ScrollForgeWrapper;
import com.vomiter.iss_soph_bp.upgrade.alchemist_logistic.AlchemistLogisticContainer;
import com.vomiter.iss_soph_bp.upgrade.alchemist_logistic.AlchemistLogisticWrapper;
import com.vomiter.iss_soph_bp.upgrade.alchemist_pump.AlchemistPumpContainer;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeContainer;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;

public final class ISSBPContainers {
    public static final UpgradeContainerType<AlchemistCauldronWrapper, AlchemistCauldronContainer> ALCHEMIST_CAULDRON =
            new UpgradeContainerType<>(AlchemistCauldronContainer::new);
    public static final UpgradeContainerType<InscriptionTableWrapper, InscriptionTableContainer> INSCRIPTION_TABLE =
            new UpgradeContainerType<>(InscriptionTableContainer::new);
    public static final UpgradeContainerType<ScrollForgeWrapper, ScrollForgeContainer> SCROLL_FORGE = new UpgradeContainerType<>(ScrollForgeContainer::new);

    public static final UpgradeContainerType<ArcaneAnvilWrapper, ArcaneAnvilContainer> ARCANE_ANVIL =
            new UpgradeContainerType<>(ArcaneAnvilContainer::new);

    public static final UpgradeContainerType<AlchemistLogisticWrapper, AlchemistLogisticContainer> ALCHEMIST_LOGISTIC =
            new UpgradeContainerType<>(AlchemistLogisticContainer::new);

    public static final UpgradeContainerType<PumpUpgradeWrapper, PumpUpgradeContainer> ALCHEMIST_PUMP =
            new UpgradeContainerType<>(AlchemistPumpContainer::new);

    public static void registerContainer() {
        UpgradeContainerRegistry.register(ISSBPItems.ALCHEMIST_CAULDRON_UPGRADE.getId(), ALCHEMIST_CAULDRON);
        UpgradeContainerRegistry.register(ISSBPItems.ALCHEMIST_PUMP_UPGRADE.getId(), ALCHEMIST_PUMP);
        UpgradeContainerRegistry.register(ISSBPItems.ALCHEMIST_LOGISTIC_UPGRADE.getId(), ALCHEMIST_LOGISTIC);
        UpgradeContainerRegistry.register(ISSBPItems.INSCRIPTION_TABLE_UPGRADE.getId(), INSCRIPTION_TABLE);
        UpgradeContainerRegistry.register(ISSBPItems.ARCANE_ANVIL_UPGRADE.getId(), ARCANE_ANVIL);
        UpgradeContainerRegistry.register(ISSBPItems.SCROLL_FORGE_UPGRADE.getId(), SCROLL_FORGE);
    }
}
