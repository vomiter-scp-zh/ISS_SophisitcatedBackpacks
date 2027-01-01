package com.vomiter.iss_soph_bp.upgrade.scroll_forge;

import com.vomiter.iss_soph_bp.compat.ISSCompat;
import com.vomiter.iss_soph_bp.compat.ISSCompat.SpellEntry;
import com.vomiter.iss_soph_bp.registry.ISSBPDataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import net.p3pp3rf1y.sophisticatedcore.inventory.StatefulComponentItemHandler;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class ScrollForgeWrapper extends UpgradeWrapperBase<ScrollForgeWrapper, ScrollForgeItem> {

    private ResourceLocation selected;
    private final ScrollForgeInventory ingredientInventory;

    public ScrollForgeWrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
        super(storageWrapper, upgrade, upgradeSaveHandler);
        if (upgrade.has(ISSBPDataComponents.SCROLL_FORGE_SELECT)){
            var id = upgrade.get(ISSBPDataComponents.SCROLL_FORGE_SELECT);
            selected = ISSCompat.get().hasSpell(id) ? id : null;
        }
        ingredientInventory = new ScrollForgeInventory();
    }

    @Nullable
    public ResourceLocation getSelected() {
        return selected;
    }

    public boolean canMakeScrollWithIngredients(Player player) {
        return canMakeScrollWithIngredients(ISSCompat.get().readScroll(createScroll(getSelected(), player)));
    }

    public boolean canMakeScrollWithIngredients(@Nullable SpellEntry data) {
        if (data == null) return false;
        var compat = ISSCompat.get();
        var spell = data.id();
        return data.level() > 0
                && compat.minLevelForInk(spell, ingredientInventory.getStackInSlot(ScrollForgeInventory.INK_SLOT)) == data.level()
                && compat.matchesFocus(spell, ingredientInventory.getStackInSlot(ScrollForgeInventory.FOCUS_SLOT))
                && !ingredientInventory.getStackInSlot(ScrollForgeInventory.PAPER_SLOT).isEmpty();
    }

    public ItemStack createScroll(@Nullable ResourceLocation spell, Player player) {
        var compat = ISSCompat.get();
        var scroll = createScroll(spell);
        if (!scroll.isEmpty() && !compat.canCraft(spell, player) && compat.enabled(spell)) {
            scroll.set(ISSBPDataComponents.SCROLL_FORGE_ERROR, ScrollForgeContainer.ErrorState.UNLEARNED_ERROR.name());
        }
        return scroll;
    }

    public ItemStack createScroll(@Nullable ResourceLocation spell) {
        var compat = ISSCompat.get();
        if (!compat.allowsCrafting(spell)) return ItemStack.EMPTY;
        if (!compat.enabled(spell)) {
            var erroredScroll = compat.createScroll(spell, compat.minLevel(spell));
            erroredScroll.set(ISSBPDataComponents.SCROLL_FORGE_ERROR, ScrollForgeContainer.ErrorState.DISABLED.name());
            return erroredScroll;
        }
        int level = compat.minLevelForInk(spell, ingredientInventory.getStackInSlot(ScrollForgeInventory.INK_SLOT));
        if (level <= 0) {
            var erroredScroll = compat.createScroll(spell, compat.minLevel(spell));
            erroredScroll.set(ISSBPDataComponents.SCROLL_FORGE_ERROR, ScrollForgeContainer.ErrorState.INK_ERROR.name());
            return erroredScroll;
        }
        return compat.createScroll(spell, level);
    }

    public void setSelected(@Nullable ResourceLocation selected) {
        this.selected = selected;
        if (selected == null) {
            upgrade.remove(ISSBPDataComponents.SCROLL_FORGE_SELECT);
        } else {
            upgrade.set(ISSBPDataComponents.SCROLL_FORGE_SELECT, selected);
        }
        save();
    }

    public ScrollForgeInventory getIngredientInventory() {
        return ingredientInventory;
    }

    public List<ResourceLocation> generateSpellList() {
        return generateSpellList(ingredientInventory.getStackInSlot(ScrollForgeInventory.FOCUS_SLOT));
    }

    public static List<ResourceLocation> generateSpellList(ItemStack focusStack) {
        return ISSCompat.get().spellsForFocus(focusStack);
    }

    public class ScrollForgeInventory extends StatefulComponentItemHandler {
        static int INK_SLOT = 0;
        static int PAPER_SLOT = 1;
        static int FOCUS_SLOT = 2;

        public ScrollForgeInventory() {
            super(upgrade, ModCoreDataComponents.LENIENT_CONTAINER.get(), 3);
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            if (stack.isEmpty()) return true;
            if (slot == INK_SLOT) return ISSCompat.get().isInk(stack);
            if (slot == PAPER_SLOT) return stack.is(Items.PAPER);
            if (slot == FOCUS_SLOT) return ISSCompat.get().isFocus(stack);
            return false;
        }

        @Override
        protected void onContentsChanged(int slot, ItemStack oldStack, ItemStack newStack) {
            super.onContentsChanged(slot, oldStack, newStack);
            ScrollForgeWrapper.this.save();
        }
    }

}
