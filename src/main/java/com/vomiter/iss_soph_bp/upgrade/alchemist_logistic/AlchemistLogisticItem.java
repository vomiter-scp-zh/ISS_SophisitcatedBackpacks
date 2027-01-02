package com.vomiter.iss_soph_bp.upgrade.alchemist_logistic;

import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;

import java.util.List;

public class AlchemistLogisticItem extends UpgradeItemBase<AlchemistLogisticWrapper> {
    public static final UpgradeType<AlchemistLogisticWrapper> TYPE = new UpgradeType<>(AlchemistLogisticWrapper::new);

    public AlchemistLogisticItem(IUpgradeCountLimitConfig upgradeTypeLimitConfig) {
        super(upgradeTypeLimitConfig);
    }

    @Override
    public UpgradeType<AlchemistLogisticWrapper> getType() {
        return TYPE;
    }

    @Override
    public List<UpgradeConflictDefinition> getUpgradeConflicts() {
        return List.of();
    }
}
