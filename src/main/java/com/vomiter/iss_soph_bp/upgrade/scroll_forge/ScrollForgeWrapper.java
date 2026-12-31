package com.vomiter.iss_soph_bp.upgrade.scroll_forge;

import com.vomiter.iss_soph_bp.ISSHelper;
import com.vomiter.iss_soph_bp.registry.ISSBPDataComponents;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.skillcasting.skill.SkillData;
import io.redspace.ironsspellbooks.spells.SpellRarity;
import io.redspace.ironsspellbooks.item.InkItem;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import net.p3pp3rf1y.sophisticatedcore.inventory.StatefulComponentItemHandler;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ScrollForgeWrapper extends UpgradeWrapperBase<ScrollForgeWrapper, ScrollForgeItem> {

    private AbstractSpell selected;
    private final ScrollForgeInventory ingredientInventory;

    public ScrollForgeWrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
        super(storageWrapper, upgrade, upgradeSaveHandler);
        if (upgrade.has(ISSBPDataComponents.SCROLL_FORGE_SELECT)){
            selected = SpellRegistry.getSpell(upgrade.get(ISSBPDataComponents.SCROLL_FORGE_SELECT));
        }
        ingredientInventory = new ScrollForgeInventory();
    }

    @Nullable
    public AbstractSpell getSelected() {
        return selected;
    }

    public boolean canMakeScrollWithIngredients(Player player) {
        return canMakeScrollWithIngredients(ISSHelper.getScrollSpell(createScroll(getSelected(), player)));
    }

    public boolean canMakeScrollWithIngredients(@Nullable SkillData data){
        if (data == null || !(data.getSkill() instanceof AbstractSpell spell)) return false;
        var spellLevel = data.getLevel();
        if (getInkRarity() == null
                || spellLevel <= 0
                || spell.getMinLevelForRarity(getInkRarity()) != spellLevel)
            return false;
        if (!spell.getSchoolType().isFocus(getIngredientInventory().getStackInSlot(ScrollForgeInventory.FOCUS_SLOT))) return false;
        if (getIngredientInventory().getStackInSlot(ScrollForgeInventory.PAPER_SLOT).isEmpty()) return false;
        return true;
    }

    public ItemStack createScroll(@Nullable AbstractSpell spell, Player player){
        var scroll = createScroll(spell);
        if (!scroll.isEmpty() && !spell.canBeCraftedBy(player) && spell.isEnabled()){
            scroll.set(ISSBPDataComponents.SCROLL_FORGE_ERROR, ScrollForgeContainer.ErrorState.UNLEARNED_ERROR.name());
        }
        return scroll;
    }

    public ItemStack createScroll(@Nullable AbstractSpell spell){
        if (spell == null || !spell.allowCrafting()){
            return ItemStack.EMPTY;
        }
        if (!spell.isEnabled()){
            var erroredScroll = ISSHelper.createScroll(new SkillData(spell, spell.getMinLevel()));
            erroredScroll.set(ISSBPDataComponents.SCROLL_FORGE_ERROR, ScrollForgeContainer.ErrorState.DISABLED.name());
            return erroredScroll;
        }
        if (getInkRarity() == null || spell.getMinLevelForRarity(getInkRarity()) <= 0){
            var erroredScroll = ISSHelper.createScroll(new SkillData(spell, spell.getMinLevel()));
            erroredScroll.set(ISSBPDataComponents.SCROLL_FORGE_ERROR, ScrollForgeContainer.ErrorState.INK_ERROR.name());
            return erroredScroll;
        }
        return ISSHelper.createScroll(new SkillData(spell, spell.getMinLevelForRarity(getInkRarity())));
    }

    public void setSelected(@Nullable AbstractSpell selected) {
        this.selected = selected;
        if (selected == null) {
            upgrade.remove(ISSBPDataComponents.SCROLL_FORGE_SELECT);
        } else {
            upgrade.set(ISSBPDataComponents.SCROLL_FORGE_SELECT, selected.getSkillId());
        }
        save();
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
        }
    }

}
