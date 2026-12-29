package com.vomiter.iss_soph_bp.mixin;

import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronItem;
import net.minecraft.network.chat.Component;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeItem;
import net.p3pp3rf1y.sophisticatedcore.upgrades.tank.TankUpgradeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = TankUpgradeItem.class, remap = false)
public class TankUpgradeItemMixin {
    @Inject(method = "getUpgradeConflicts", at = @At("RETURN"), cancellable = true)
    private void issbp$addCauldronConflict(
            CallbackInfoReturnable<List<IUpgradeItem.UpgradeConflictDefinition>> cir) {
        var conflicts = new ArrayList<>(cir.getReturnValue());
        conflicts.add(new IUpgradeItem.UpgradeConflictDefinition(
                item -> item instanceof TankUpgradeItem
                     || item instanceof AlchemistCauldronItem,
                1,
                Component.translatableWithFallback(
                        "gui.iss_soph_bp.cauldron_tank.conflict",
                        "An Alchemist Cauldron Upgrade can only be installed alongside a Tank Upgrade.")
        ));
        cir.setReturnValue(conflicts);
    }
}