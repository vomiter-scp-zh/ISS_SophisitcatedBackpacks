package com.vomiter.iss_soph_bp.upgrade.scroll_forge;

import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ScrollForgeItem extends UpgradeItemBase<ScrollForgeWrapper> {

    public final UpgradeType<ScrollForgeWrapper> TYPE = new UpgradeType<>(ScrollForgeWrapper::new);

    public ScrollForgeItem(IUpgradeCountLimitConfig upgradeTypeLimitConfig) {
        super(upgradeTypeLimitConfig);
    }

    @Override
    public @NotNull UpgradeType<ScrollForgeWrapper> getType() {
        return TYPE;
    }

    @Override
    public @NotNull List<UpgradeConflictDefinition> getUpgradeConflicts() {
        return List.of();
    }
}
