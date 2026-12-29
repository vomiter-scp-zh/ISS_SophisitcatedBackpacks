package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import com.vomiter.iss_soph_bp.registry.ISSBPDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.TranslationHelper;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeSlotChangeResult;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeItem;
import net.p3pp3rf1y.sophisticatedcore.upgrades.stack.StackUpgradeItem;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedcore.upgrades.tank.TankUpgradeConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.tank.TankUpgradeItem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class AlchemistCauldronItem extends UpgradeItemBase<AlchemistCauldronWrapper> {
    public static final UpgradeType<AlchemistCauldronWrapper> TYPE =
            new UpgradeType<>(AlchemistCauldronWrapper::new);
    private final TankUpgradeConfig tankUpgradeConfig;

    public AlchemistCauldronItem(IUpgradeCountLimitConfig upgradeTypeLimitConfig, TankUpgradeConfig tankUpgradeConfig) {
        super(upgradeTypeLimitConfig);
        this.tankUpgradeConfig = tankUpgradeConfig;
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

    int getMinimumMultiplierRequired(IStorageWrapper storageWrapper, long fluidAmount) {
        double ratio = tankUpgradeConfig.stackMultiplierRatio.get();
        if (fluidAmount == 0 || ratio == 0) return 0;
        int baseCapacity = ModItems.TANK_UPGRADE.get().getBaseCapacity(storageWrapper);
        double requiredMultiplier = 1 + (fluidAmount / (double) baseCapacity - 1) / ratio;
        return (int) Math.max(0, Math.ceil(requiredMultiplier));
    }

    @Override
    public UpgradeSlotChangeResult checkExtraInsertConditions(ItemStack upgradeStack, IStorageWrapper storageWrapper,
                                                            boolean isClientSide, @Nullable IUpgradeItem<?> upgradeInSlot) {
        List<SimpleFluidContent> contents = upgradeStack.getOrDefault(ISSBPDataComponents.ALCHEMIST_TANKS.get(), List.of());
        long fluidAmount = contents.stream().mapToLong(SimpleFluidContent::getAmount).sum();
        TankUpgradeItem tank = ModItems.TANK_UPGRADE.get();
        int capacityAfter = tank.getTankCapacity(storageWrapper);
        if (upgradeInSlot instanceof StackUpgradeItem stackUpgrade) {
            double multiplierAfter = storageWrapper.getInventoryHandler().getStackSizeMultiplier()
                    / stackUpgrade.getStackSizeMultiplier();
            double adjustedMultiplier = 1 + tankUpgradeConfig.stackMultiplierRatio.get() * (multiplierAfter - 1);
            capacityAfter = (int) (tank.getBaseCapacity(storageWrapper) * adjustedMultiplier);
        }
        if (fluidAmount > Math.max(0, capacityAfter)) {
            String multiplierRequired = new DecimalFormat("0.#")
                    .format(Math.ceil(10 * fluidAmount / (double) Math.max(1, capacityAfter)) / 10);
            return UpgradeSlotChangeResult.fail(
                    TranslationHelper.INSTANCE.translError("add.tank_capacity_high", multiplierRequired),
                    Set.of(), Set.of(), Set.of());
        }
        return UpgradeSlotChangeResult.success();
    }

    @Override
    public UpgradeSlotChangeResult canSwapUpgradeFor(ItemStack upgradeStackToPut, int upgradeSlot,
                                                   IStorageWrapper storageWrapper, boolean isClientSide) {
        if (upgradeStackToPut.getItem() == this) {
            return checkExtraInsertConditions(upgradeStackToPut, storageWrapper, isClientSide, upgradeSlot, this);
        }
        return super.canSwapUpgradeFor(upgradeStackToPut, upgradeSlot, storageWrapper, isClientSide);
    }

    @Override
    public int getInventoryColumnsTaken() {
        return 2;
    }

}


