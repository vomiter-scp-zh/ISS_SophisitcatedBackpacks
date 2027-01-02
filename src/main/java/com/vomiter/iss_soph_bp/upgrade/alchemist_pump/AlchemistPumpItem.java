package com.vomiter.iss_soph_bp.upgrade.alchemist_pump;

import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeItem;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeWrapper;
import org.jetbrains.annotations.NotNull;

public class AlchemistPumpItem extends PumpUpgradeItem {
    public static final UpgradeType<PumpUpgradeWrapper> TYPE = new UpgradeType<>(AlchemistPumpWrapper::new);

    public AlchemistPumpItem(PumpUpgradeConfig pumpUpgradeConfig, IUpgradeCountLimitConfig upgradeTypeLimitConfig) {
        super(true, false, true, pumpUpgradeConfig, upgradeTypeLimitConfig);
    }

    @Override
    public @NotNull UpgradeType<PumpUpgradeWrapper> getType() {
        return TYPE;
    }
}
