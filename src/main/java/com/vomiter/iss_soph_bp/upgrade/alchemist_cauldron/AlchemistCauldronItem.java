package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedcore.upgrades.tank.TankUpgradeConfig;

import java.util.List;

public class AlchemistCauldronItem extends UpgradeItemBase<AlchemistCauldronWrapper> {
    public static final UpgradeType<AlchemistCauldronWrapper> TYPE =
            new UpgradeType<>(AlchemistCauldronWrapper::new);

    public AlchemistCauldronItem(IUpgradeCountLimitConfig upgradeTypeLimitConfig, TankUpgradeConfig tankUpgradeConfig) {
        super(upgradeTypeLimitConfig);
    }

    @Override
    public UpgradeType<AlchemistCauldronWrapper> getType() {
        return TYPE;
    }

    @Override
    public List<UpgradeConflictDefinition> getUpgradeConflicts() {
        return List.of();
    }

    public int getTankCapacity(IStorageWrapper storageWrapper) {
        return ModItems.TANK_UPGRADE.get().getTankCapacity(storageWrapper);
    }

    @Override
    public int getInventoryColumnsTaken() {
        return 2;
    }

}


