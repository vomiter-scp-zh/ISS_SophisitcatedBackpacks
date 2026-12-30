package com.vomiter.iss_soph_bp.upgrade.scroll_forge;

import com.vomiter.iss_soph_bp.ISSHelper;
import com.vomiter.iss_soph_bp.registry.ISSBPDataComponents;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.item.InkItem;
import io.redspace.ironsspellbooks.spells.NoneSpell;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import net.p3pp3rf1y.sophisticatedcore.inventory.StatefulComponentItemHandler;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ScrollForgeWrapper extends UpgradeWrapperBase<ScrollForgeWrapper, ScrollForgeItem> {

    private AbstractSpell selected = SpellRegistry.none();
    private final ScrollForgeInventory ingredientInventory;
    private final ResultContainer resultInventory = new ResultContainer();

    public ScrollForgeWrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
        super(storageWrapper, upgrade, upgradeSaveHandler);
        if (upgrade.has(ISSBPDataComponents.SCROLL_FORGE_SELECT)){
            selected = SpellRegistry.getSpell(upgrade.get(ISSBPDataComponents.SCROLL_FORGE_SELECT));
        }
        ingredientInventory = new ScrollForgeInventory();
    }

    public AbstractSpell getSelected() {
        return selected;
    }

    public boolean canMakeScrollWithIngredients(SpellData data){
        var spell = data.getSpell();
        var spellLevel = data.getLevel();
        if (spell.getRarity(spellLevel) != getInkRarity()) return false;
        if (!spell.getSchoolType().isFocus(getIngredientInventory().getStackInSlot(ScrollForgeInventory.FOCUS_SLOT))) return false;
        if (getIngredientInventory().getStackInSlot(ScrollForgeInventory.PAPER_SLOT).isEmpty()) return false;
        return true;
    }

    public ItemStack createScroll(AbstractSpell spell, Player player){
        var scroll = createScroll(spell);
        if (!spell.canBeCraftedBy(player) && spell.isEnabled()){
            scroll.set(ISSBPDataComponents.SCROLL_FORGE_ERROR, ScrollForgeContainer.ActivityState.UNLEARNED_ERROR.name());
        }
        return scroll;
    }

    public ItemStack createScroll(AbstractSpell spell){
        if (!spell.isEnabled()){
            var erroredScroll = ISSHelper.createScroll(new SpellData(spell, spell.getMinLevel()));
            erroredScroll.set(ISSBPDataComponents.SCROLL_FORGE_ERROR, ScrollForgeContainer.ActivityState.DISABLED.name());
            return erroredScroll;
        }
        if (getInkRarity() == null || spell.getMinLevelForRarity(getInkRarity()) <= 0){
            var erroredScroll = ISSHelper.createScroll(new SpellData(spell, spell.getMinLevel()));
            erroredScroll.set(ISSBPDataComponents.SCROLL_FORGE_ERROR, ScrollForgeContainer.ActivityState.INK_ERROR.name());
            return erroredScroll;
        }
        return ISSHelper.createScroll(new SpellData(spell, spell.getMinLevelForRarity(getInkRarity())));
    }

    public void setSelected(AbstractSpell selected) {
        this.selected = selected;
        upgrade.set(ISSBPDataComponents.SCROLL_FORGE_SELECT, selected.getSpellResource());
    }

    public ScrollForgeInventory getIngredientInventory() {
        return ingredientInventory;
    }

    public SpellRarity getInkRarity(){
        if (ingredientInventory.getStackInSlot(ScrollForgeInventory.INK_SLOT).getItem() instanceof InkItem ink){
            return ink.getRarity();
        }
        return null;
    }

    public ArrayList<AbstractSpell> generateSpellList(){
        return generateSpellList(ingredientInventory.getStackInSlot(ScrollForgeInventory.FOCUS_SLOT));
    }

    public static ArrayList<AbstractSpell> generateSpellList(ItemStack focusStack) {
        ArrayList<AbstractSpell> availableSpells = new ArrayList<>();
        if (!focusStack.isEmpty() && focusStack.is(ModTags.SCHOOL_FOCUS)) {
            List<AbstractSpell> spells = SchoolRegistry.getSchoolsFromFocus(focusStack)
                    .stream().flatMap((school) -> SpellRegistry.getSpellsForSchool(school).stream())
                    .filter(AbstractSpell::allowCrafting)
                    .filter(AbstractSpell::isEnabled)
                    .toList();
            availableSpells.addAll(spells);
        }
        return availableSpells;
    }

    public ResultContainer getResultInventory() {
        return resultInventory;
    }

    public void refreshResult(Player player){
        var spell = getSelected();
        if (spell instanceof NoneSpell || !spell.canBeCraftedBy(player) || !spell.isEnabled())
            resultInventory.setItem(0, ItemStack.EMPTY);
        else resultInventory.setItem(0, createScroll(spell));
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
            if (slot == INK_SLOT) return stack.getItem() instanceof InkItem;
            if (slot == PAPER_SLOT) return stack.is(Items.PAPER);
            if (slot == FOCUS_SLOT) return stack.is(ModTags.SCHOOL_FOCUS);
            return false;
        }

        @Override
        protected void onContentsChanged(int slot, ItemStack oldStack, ItemStack newStack) {
            super.onContentsChanged(slot, oldStack, newStack);
            ScrollForgeWrapper.this.save();
            if (!canMakeScrollWithIngredients(ISSHelper.getScrollSpell(resultInventory.getItem(0)))){
                resultInventory.setItem(0, ItemStack.EMPTY);
            }
        }
    }

}
