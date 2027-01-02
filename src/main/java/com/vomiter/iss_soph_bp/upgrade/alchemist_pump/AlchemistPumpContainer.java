package com.vomiter.iss_soph_bp.upgrade.alchemist_pump;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeContainer;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeWrapper;

public class AlchemistPumpContainer extends PumpUpgradeContainer {
    private static final String DATA_INTERACT_WITH_BACKPACK_ITEM_INVENTORY = "interactWithBackpackItemInventory";

    public AlchemistPumpContainer(Player player, int containerId, PumpUpgradeWrapper wrapper,
                                  UpgradeContainerType<PumpUpgradeWrapper, PumpUpgradeContainer> type) {
        super(player, containerId, wrapper, type);
    }

    public boolean shouldInteractWithBackpackItemInventory() {
        return ((AlchemistPumpWrapper) getUpgradeWrapper()).shouldInteractWithBackpackItemInventory();
    }

    public void setInteractWithBackpackItemInventory(boolean interact) {
        ((AlchemistPumpWrapper) getUpgradeWrapper()).setInteractWithBackpackItemInventory(interact);
        sendBooleanToServer(DATA_INTERACT_WITH_BACKPACK_ITEM_INVENTORY, interact);
    }

    @Override
    public void handlePacket(CompoundTag data) {
        if (data.contains(DATA_INTERACT_WITH_BACKPACK_ITEM_INVENTORY)) {
            setInteractWithBackpackItemInventory(data.getBoolean(DATA_INTERACT_WITH_BACKPACK_ITEM_INVENTORY));
        }
        super.handlePacket(data);
    }
}
