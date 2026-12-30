package com.vomiter.iss_soph_bp.upgrade.inscription_table;

import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronWrapper;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;

import java.util.List;

public class InscriptionTableItem extends UpgradeItemBase<InscriptionTableWrapper> {
    public static final UpgradeType<InscriptionTableWrapper> TYPE =
            new UpgradeType<>(InscriptionTableWrapper::new);

    public InscriptionTableItem(IUpgradeCountLimitConfig upgradeTypeLimitConfig) {
        super(upgradeTypeLimitConfig);
    }

    @Override
    public UpgradeType<InscriptionTableWrapper> getType() {
        return TYPE;
    }

    @Override
    public List<UpgradeConflictDefinition> getUpgradeConflicts() {
        return List.of();
    }
}
