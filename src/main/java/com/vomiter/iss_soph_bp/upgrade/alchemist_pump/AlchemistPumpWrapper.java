package com.vomiter.iss_soph_bp.upgrade.alchemist_pump;

import com.vomiter.iss_soph_bp.mixin.PumpUpgradeWrapperAccessor;
import com.vomiter.iss_soph_bp.registry.ISSBPDataComponents;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronWrapper;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronHandler;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronProcessor;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeWrapper;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class AlchemistPumpWrapper extends PumpUpgradeWrapper {
    protected AlchemistPumpWrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
        super(storageWrapper, upgrade, upgradeSaveHandler);
    }

    @Override
    public void tick(@Nullable Entity entity, Level level, BlockPos pos) {
        if (!this.isInCooldown(level)) {
            this.setCooldown(
                    level,
                    AlchemistCauldronProcessor.getAlchemistCauldron(storageWrapper)
                            .map((alchemistCauldronWrapper) -> ((PumpUpgradeWrapperAccessor)this).issbp$tick(alchemistCauldronWrapper.getFluidHandler(), entity, level, pos))
                            .orElse(40)
            );
        }
    }

    public boolean shouldInteractWithBackpackItemInventory() {
        return upgrade.getOrDefault(ISSBPDataComponents.INTERACT_WITH_BACKPACK_ITEM_INVENTORY.get(), false);
    }

    public void setInteractWithBackpackItemInventory(boolean interact) {
        upgrade.set(ISSBPDataComponents.INTERACT_WITH_BACKPACK_ITEM_INVENTORY.get(), interact);
        save();
    }

    public boolean tryProcessBackpackItemInventory(Level level, int maxTransfer) {
        if (!(level instanceof ServerLevel server)) return false;
        return AlchemistCauldronProcessor.getAlchemistCauldron(storageWrapper)
                .filter(AlchemistCauldronWrapper::isEnabled)
                .map(cauldron -> AlchemistPumpHandler.interactWithItemInventory(cauldron, storageWrapper.getInventoryHandler(),
                        server, isInput(), maxTransfer, getFluidFilterLogic()::fluidMatches))
                .orElse(false);
    }

    public boolean tryProcessRecipeContainerInHand(Player player, InteractionHand hand) {
        return AlchemistCauldronProcessor.getAlchemistCauldron(storageWrapper).map(cauldron -> {
            ItemStack stack = player.getItemInHand(hand);
            // Keep the native Pump's single-container hand interaction contract.
            if (stack.getCount() != 1) return false;
            ItemStack result;
            if (isInput()) {
                Level level = player.level();
                result = AlchemistCauldronHandler.drainItemWithCauldronRecipe(cauldron, stack, level, getFluidFilterLogic()::fluidMatches, false);
            } else {
                Level level = player.level();
                result = AlchemistCauldronHandler.drainWrapperToFillItem(cauldron, stack, level, getFluidFilterLogic()::fluidMatches, false, item -> true, false);
            }
            if (result == stack) return false;
            player.setItemInHand(hand, result);
            return true;
        }).orElse(false);
    }
}
