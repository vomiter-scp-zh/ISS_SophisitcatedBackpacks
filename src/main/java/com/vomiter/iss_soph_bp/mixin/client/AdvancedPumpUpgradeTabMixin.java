package com.vomiter.iss_soph_bp.mixin.client;

import com.vomiter.iss_soph_bp.upgrade.alchemist_pump.AlchemistPumpWrapper;
import net.minecraft.network.chat.Component;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeContainer;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value = PumpUpgradeTab.Advanced.class, remap = false)
public class AdvancedPumpUpgradeTabMixin {
    @ModifyArgs(
        method = "<init>",
        at = @At(value = "INVOKE", target =
            "Lnet/p3pp3rf1y/sophisticatedcore/upgrades/pump/PumpUpgradeTab;<init>(Lnet/p3pp3rf1y/sophisticatedcore/upgrades/pump/PumpUpgradeContainer;Lnet/p3pp3rf1y/sophisticatedcore/client/gui/utils/Position;Lnet/p3pp3rf1y/sophisticatedcore/client/gui/StorageScreenBase;Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/Component;)V")
    )
    private static void issbp$renameTab(Args args) {
        PumpUpgradeContainer container = args.get(0);
        if (container.getUpgradeWrapper() instanceof AlchemistPumpWrapper) {
            args.set(3, Component.translatable("gui.iss_soph_bp.alchemist_pump"));
            args.set(4, Component.translatable("gui.iss_soph_bp.alchemist_pump.tooltip"));
        }
    }
}