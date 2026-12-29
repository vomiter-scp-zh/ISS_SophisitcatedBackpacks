package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import net.minecraft.network.chat.Component;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedcore.upgrades.tank.TankUpgradeConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.tank.TankUpgradeItem;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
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
        var conflicts = new ArrayList<>(TankUpgradeItem.UPGRADE_CONFLICT_DEFINITIONS);
        conflicts.add(new UpgradeConflictDefinition(
                item -> item instanceof AlchemistCauldronItem,
                0,
                Component.translatableWithFallback("gui.iss_soph_bp.alchemist_cauldron.conflict", "Only one Alchemist Cauldron can be installed.")
        ));
        return conflicts;
    }

    @Override
    public int getInventoryColumnsTaken() {
        return 2;
    }

}


