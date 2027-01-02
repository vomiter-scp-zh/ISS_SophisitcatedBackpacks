package com.vomiter.iss_soph_bp.upgrade.alchemist_logistic;

import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronProcessor;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronWrapper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import net.p3pp3rf1y.sophisticatedcore.upgrades.FilterLogic;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IFilteredUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class AlchemistLogisticWrapper extends UpgradeWrapperBase<AlchemistLogisticWrapper, AlchemistLogisticItem>
        implements ITickableUpgrade, IFilteredUpgrade {
    private static final int TRANSFER_INTERVAL = 3;
    private final FilterLogic filterLogic;

    public AlchemistLogisticWrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
        super(storageWrapper, upgrade, upgradeSaveHandler);
        filterLogic = new FilterLogic(upgrade, upgradeSaveHandler, 9, ModCoreDataComponents.FILTER_ATTRIBUTES);
        filterLogic.setAllowByDefault(true);
    }

    @Override
    public FilterLogic getFilterLogic() {
        return filterLogic;
    }

    public boolean isInput() {
        return upgrade.getOrDefault(ModCoreDataComponents.IS_INPUT, true);
    }

    public void setIsInput(boolean input) {
        upgrade.set(ModCoreDataComponents.IS_INPUT, input);
        save();
    }

    @Override
    public void tick(@Nullable Entity entity, Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel server) || !isEnabled() || isInCooldown(level)) return;
        AlchemistCauldronProcessor.getAlchemistCauldron(storageWrapper)
                .filter(AlchemistCauldronWrapper::isEnabled)
                .ifPresent(cauldron -> {
                    var backpack = storageWrapper.getInventoryHandler();
                    boolean transferred;
                    if (isInput()) {
                        transferred = AlchemistLogisticHandler.putItemInCauldron(cauldron, backpack, server, filterLogic::matchesFilter);
                    } else {
                        transferred = AlchemistLogisticHandler.takeItemFromCauldron(cauldron, backpack, filterLogic::matchesFilter);
                    }
                    if (transferred) setCooldown(level, TRANSFER_INTERVAL);
                    else setCooldown(level, 40);
                });
    }
}
