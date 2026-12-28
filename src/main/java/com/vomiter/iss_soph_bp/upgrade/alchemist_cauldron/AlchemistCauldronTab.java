package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import net.minecraft.network.chat.Component;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;

public class AlchemistCauldronTab extends UpgradeSettingsTab<AlchemistCauldronContainer> {
    protected AlchemistCauldronTab(AlchemistCauldronContainer upgradeContainer, Position position, StorageScreenBase<?> screen, Component tabLabel, Component closedTooltip) {
        super(upgradeContainer, position, screen, tabLabel, closedTooltip);
    }

    @Override
    protected void moveSlotsToTab() {

    }
}
