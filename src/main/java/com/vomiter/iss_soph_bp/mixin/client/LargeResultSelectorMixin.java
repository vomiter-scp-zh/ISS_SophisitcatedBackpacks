package com.vomiter.iss_soph_bp.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.vomiter.iss_soph_bp.ISSHelper;
import com.vomiter.iss_soph_bp.registry.ISSBPDataComponents;
import com.vomiter.iss_soph_bp.upgrade.scroll_forge.ScrollForgeContainer;
import com.vomiter.iss_soph_bp.upgrade.scroll_forge.ScrollForgeTab;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.ironsspellbooks.gui.scroll_forge.ScrollForgeScreen;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.util.TooltipsUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.LargeResultSelector;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = LargeResultSelector.class, remap = false)
public abstract class LargeResultSelectorMixin {

    @Shadow
    @Final
    private StorageScreenBase<?> screen;

    @WrapMethod(method = "renderTooltip(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/item/ItemStack;II)V")
    private void iss$renderSpellTooltips(GuiGraphics guiGraphics, ItemStack itemStack, int mouseX, int mouseY, Operation<Void> original){
        if (itemStack.is(ItemRegistry.SCROLL.get()) && ((Object)this instanceof ScrollForgeTab.ScrollSelector)){
            var spellData = ISSHelper.getScrollSpell(itemStack);
            if (spellData == null || !(spellData.getSkill() instanceof AbstractSpell spell)) {
                original.call(guiGraphics, itemStack, mouseX, mouseY);
                return;
            }
            var name = spell.getDisplayName(Minecraft.getInstance().player);
            ArrayList<FormattedCharSequence> tooltip = new ArrayList<>();
            if (itemStack.has(ISSBPDataComponents.SCROLL_FORGE_ERROR)){
                var error = itemStack.get(ISSBPDataComponents.SCROLL_FORGE_ERROR);
                if (ScrollForgeContainer.ErrorState.INK_ERROR.name().equals(error)){
                    tooltip.add(name.withStyle(Style.EMPTY.withFont(ScrollForgeScreen.RUNIC_FONT)).getVisualOrderText());
                    tooltip.add(FormattedCharSequence.forward(Component.translatable("ui.irons_spellbooks.ink_rarity_error").getString(), Style.EMPTY));
                } else if (ScrollForgeContainer.ErrorState.UNLEARNED_ERROR.name().equals(error)) {
                    tooltip.add(name.getVisualOrderText());
                    tooltip.add(FormattedCharSequence.forward(spell.getLockedMessage().getString(), spell.getLockedMessage().getStyle()));
                } else {
                }
            } else {
                tooltip.addAll(TooltipsUtils.createSpellDescriptionTooltip(spell, screen.getMinecraft().font));
            }
            guiGraphics.renderTooltip(screen.getMinecraft().font, tooltip, mouseX, mouseY);
            return;
        }

        original.call(guiGraphics, itemStack, mouseX, mouseY);
    }

    @WrapOperation(method = "renderResultItems", at = @At(value = "INVOKE", target = "Lnet/p3pp3rf1y/sophisticatedcore/client/gui/utils/GuiHelper;renderItemInGUI(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/Minecraft;Lnet/minecraft/world/item/ItemStack;IIZLjava/lang/String;)V"))
    private void issbp$renderSpellIcon(
            GuiGraphics guiGraphics, Minecraft minecraft, ItemStack stack, int xPosition, int yPosition, boolean renderOverlay, String countText, Operation<Void> original
    ) {
        if (stack.is(ItemRegistry.SCROLL.get())&& ((Object)this instanceof ScrollForgeTab.ScrollSelector)) {
            if (stack.has(ISSBPDataComponents.SCROLL_FORGE_ERROR)){
                guiGraphics.blit(
                        ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "textures/gui/spell_icons/none.png"),
                        xPosition, yPosition, 0, 0, 16, 16, 16, 16
                );
                return;
            }

            var spellData = ISSHelper.getScrollSpell(stack);
            if (spellData != null) {
                guiGraphics.blit(
                        spellData.getSkill().getIconLocation(),
                        xPosition, yPosition, 0, 0, 16, 16, 16, 16
                );
                return;
            }
        }
        original.call(guiGraphics, minecraft, stack, xPosition, yPosition,
                renderOverlay, countText);
    }

    @Shadow @Final
    private List<LargeResultSelector.ResultEntry> filteredResults;

    @Shadow
    @Final
    private int selectedResultIndex;

    @Inject(method = "mouseClicked", at = @At(value = "INVOKE", target = "Ljava/util/function/IntConsumer;accept(I)V"), cancellable = true)
    private void issbp$preventInvalidSelection(
            double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir, @Local(name = "resultIndex") int resultIndex) {
        if (!((Object)this instanceof ScrollForgeTab.ScrollSelector)) return;

        ItemStack stack = filteredResults.get(resultIndex).stack();
        if (stack.has(ISSBPDataComponents.SCROLL_FORGE_ERROR)) {
            cir.setReturnValue(true);
        }
    }
}