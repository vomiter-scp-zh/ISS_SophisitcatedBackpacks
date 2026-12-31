package com.vomiter.iss_soph_bp.upgrade.scroll_forge;

import com.vomiter.iss_soph_bp.ISSHelper;
import com.vomiter.iss_soph_bp.registry.ISSBPDataComponents;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SlotSuppliedHandler;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ScrollForgeContainer extends UpgradeContainerBase<ScrollForgeWrapper, ScrollForgeContainer> {
    private final ResultContainer resultInventory = new ResultContainer();

    public ScrollForgeContainer(Player player, int upgradeContainerId, ScrollForgeWrapper upgradeWrapper, UpgradeContainerType<ScrollForgeWrapper, ScrollForgeContainer> type) {
        super(player, upgradeContainerId, upgradeWrapper, type);
        for (int i = 0; i < upgradeWrapper.getIngredientInventory().getSlots(); i++) {
            slots.add(new SlotSuppliedHandler(
                    supplyFromWrapper(ScrollForgeWrapper::getIngredientInventory),
                    i,
                    -100, -100
            ){
                @Override
                public void setChanged() {
                    super.setChanged();
                    refreshResult(player);
                }
            });
        }
        slots.add(new Slot(resultInventory, 0, -100, -100){

            @Override
            public boolean mayPickup(@NotNull Player player) {
                if (getItem().is(Items.BARRIER)) return false;
                if (getItem().has(ISSBPDataComponents.SCROLL_FORGE_ERROR)){
                    return false;
                }
                var spellData = ISSHelper.getScrollSpell(getItem());
                if (spellData == null || !(spellData.getSkill() instanceof AbstractSpell spell)
                        || !ISSHelper.isCraftableSpellForServer(spell) || !spell.canBeCraftedBy(player)){
                    set(ItemStack.EMPTY);
                    return false;
                }
                if (!getUpgradeWrapper().canMakeScrollWithIngredients(spellData)) return false;
                return super.mayPickup(player);
            }

            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(@NotNull Player player, @NotNull ItemStack stack) {
                super.onTake(player, stack);
                for (int i = 0; i < getUpgradeWrapper().getIngredientInventory().getSlots(); i++) {
                    getUpgradeWrapper().getIngredientInventory()
                            .extractItem(i, 1, false);
                }
                refreshResult(player);
            }
        });

        refreshResult(player);
    }

    public void selectSpell(@Nullable AbstractSpell spell) {
        upgradeWrapper.setSelected(spell);
        refreshResult(player);
        sendDataToServer(() -> {
            CompoundTag tag = new CompoundTag();
            tag.putString("selectedSpell", spell == null ? "" : spell.getSkillId().toString());
            return tag;
        });
    }

    @Override
    public void handlePacket(CompoundTag tag) {
        if (tag.contains("selectedSpell")) {
            var id = ResourceLocation.tryParse(tag.getString("selectedSpell"));
            var spell = id == null ? null : SpellRegistry.getSpell(id);
            if (!ISSHelper.isCraftableSpellForServer(spell) || !spell.canBeCraftedBy(player)){
                selectSpell(null);
                return;
            }
            selectSpell(spell);
        }
    }

    @Override
    public void refreshRecipeResult() {
        super.refreshRecipeResult();
        refreshResult(player);
    }

    public void refreshResult(Player player){
        var spell = upgradeWrapper.getSelected();
        if (!ISSHelper.isCraftableSpellForServer(spell) || !spell.canBeCraftedBy(player))
            resultInventory.setItem(0, ItemStack.EMPTY);
        else if (getUpgradeWrapper().canMakeScrollWithIngredients(player)) resultInventory.setItem(0, upgradeWrapper.createScroll(spell, player));
        else{
            var forbidden = Items.BARRIER.getDefaultInstance();
            forbidden.set(DataComponents.CUSTOM_NAME, Component.translatableWithFallback(
                   "tooltip.iss_soph_bp.scroll_forge.uncraftable",
                   "Ingredients provided does not match minimal requirement for this spell."
            ));
            resultInventory.setItem(0, forbidden);
        }
    }


    public enum ErrorState {
        DISABLED,
        INK_ERROR,
        UNLEARNED_ERROR;
    }


}
