package com.vomiter.iss_soph_bp.upgrade.arcane_anvil;

import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ArcaneAnvilItem extends UpgradeItemBase<ArcaneAnvilWrapper> {
    public static final UpgradeType<ArcaneAnvilWrapper> TYPE =
            new UpgradeType<>(ArcaneAnvilWrapper::new);

    public ArcaneAnvilItem(IUpgradeCountLimitConfig upgradeTypeLimitConfig) {
        super(upgradeTypeLimitConfig);
    }

    @Override
    public @NotNull UpgradeType<ArcaneAnvilWrapper> getType() {
        return TYPE;
    }

    @Override
    public @NotNull List<UpgradeConflictDefinition> getUpgradeConflicts() {
        return List.of();
    }
}
