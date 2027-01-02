package com.vomiter.iss_soph_bp.mixin.client;

import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.render.AlchemistCauldronParticleHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlock;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackpackBlock.class)
public abstract class BackpackBlockMixin {
    @Inject(method = "getTicker", at = @At("RETURN"), cancellable = true)
    private <T extends BlockEntity> void issbp$clientTicker(Level level, BlockState state, BlockEntityType<T> type,
                                                           CallbackInfoReturnable<BlockEntityTicker<T>> cir) {
        if (!level.isClientSide || type != ModBlocks.BACKPACK_TILE_TYPE.get()) return;

        BlockEntityTicker<T> original = cir.getReturnValue();
        cir.setReturnValue((tickLevel, pos, tickState, tile) -> {
            if (original != null) original.tick(tickLevel, pos, tickState, tile);
            if (tile instanceof BackpackBlockEntity backpack) {
                var wrapper = backpack.getBackpackWrapper();
                if (BackpackItem.shouldRenderUpgradeActivity(wrapper.getBackpack())) {
                    AlchemistCauldronParticleHelper.spawnBlockParticles(
                            tickLevel, pos, tickState.getValue(BackpackBlock.FACING), wrapper.getRenderInfo());
                }
            }
        });
    }
}
