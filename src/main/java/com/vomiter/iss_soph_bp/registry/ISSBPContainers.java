package com.vomiter.iss_soph_bp.registry;

import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronContainer;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;

public final class ISSBPContainers {
    public static final UpgradeContainerType<AlchemistCauldronWrapper, AlchemistCauldronContainer> ALCHEMIST_CAULDRON =
            new UpgradeContainerType<>(AlchemistCauldronContainer::new);

    public static void registerContainer() {
        UpgradeContainerRegistry.register(ISSBPItems.ALCHEMIST_CAULDRON_UPGRADE.getId(), ALCHEMIST_CAULDRON);
        UpgradeContainerRegistry.register(ISSBPItems.ALCHEMIST_PUMP_UPGRADE.getId(), ModItems.ADVANCED_PUMP_TYPE);
    }
}
