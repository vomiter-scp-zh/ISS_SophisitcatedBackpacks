package com.vomiter.iss_soph_bp.upgrade.alchemist_logistic;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;
import net.p3pp3rf1y.sophisticatedcore.upgrades.FilterLogic;
import net.p3pp3rf1y.sophisticatedcore.upgrades.FilterLogicContainer;

public class AlchemistLogisticContainer extends UpgradeContainerBase<AlchemistLogisticWrapper, AlchemistLogisticContainer> {
    private static final String DATA_IS_INPUT = "isInput";
    private final FilterLogicContainer<FilterLogic> filterLogicContainer;

    public AlchemistLogisticContainer(Player player, int containerId, AlchemistLogisticWrapper wrapper,
                                     UpgradeContainerType<AlchemistLogisticWrapper, AlchemistLogisticContainer> type) {
        super(player, containerId, wrapper, type);
        filterLogicContainer = new FilterLogicContainer<>(supplyFromWrapper(AlchemistLogisticWrapper::getFilterLogic), this, slots::add);
    }

    public FilterLogicContainer<FilterLogic> getFilterLogicContainer() {
        return filterLogicContainer;
    }

    public boolean isInput() {
        return upgradeWrapper.isInput();
    }

    public void setIsInput(boolean input) {
        upgradeWrapper.setIsInput(input);
        sendBooleanToServer(DATA_IS_INPUT, input);
    }

    @Override
    public void handlePacket(CompoundTag data) {
        if (data.contains(DATA_IS_INPUT)) {
            setIsInput(data.getBoolean(DATA_IS_INPUT));
        }
        filterLogicContainer.handlePacket(data);
    }
}
