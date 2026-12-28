package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;
import org.jetbrains.annotations.NotNull;

public class AlchemistCauldronContainer extends UpgradeContainerBase<AlchemistCauldronWrapper, AlchemistCauldronContainer> {
    protected AlchemistCauldronContainer(Player player, int upgradeContainerId, AlchemistCauldronWrapper upgradeWrapper, UpgradeContainerType<AlchemistCauldronWrapper, AlchemistCauldronContainer> type) {
        super(player, upgradeContainerId, upgradeWrapper, type);
    }

    @Override
    public void handlePacket(@NotNull CompoundTag compoundTag) {

    }
}
