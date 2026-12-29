package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedcore.upgrades.tank.TankUpgradeConfig;
import org.jetbrains.annotations.NotNull;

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
    public @NotNull List<UpgradeConflictDefinition> getUpgradeConflicts() {
        return List.of();
    }

    @Override
    public int getInventoryColumnsTaken() {
        return 2;
    }

}


