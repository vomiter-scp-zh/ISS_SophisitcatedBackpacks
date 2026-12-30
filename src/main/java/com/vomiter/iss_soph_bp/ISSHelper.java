package com.vomiter.iss_soph_bp;

import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.spells.NoneSpell;
import net.minecraft.world.item.ItemStack;

public class ISSHelper {

    public static boolean isAvailableSpellForServer(AbstractSpell spell){
        return !(spell instanceof NoneSpell) && spell.isEnabled();
    }

    public static boolean isCraftableSpellForServer(AbstractSpell spell){
        return isAvailableSpellForServer(spell) && spell.allowCrafting();
    }

    public static ItemStack createScroll(SpellData spellData) {
        if (spellData == SpellData.EMPTY) {
            return ItemStack.EMPTY;
        }

        ItemStack scroll = new ItemStack(ItemRegistry.SCROLL.get());
        ISpellContainer.createScrollContainer(
                spellData.getSpell(), spellData.getLevel(), scroll
        );
        return scroll;
    }

    public static SpellData getScrollSpell(ItemStack stack) {
        if (!stack.is(ItemRegistry.SCROLL.get())) {
            return SpellData.EMPTY;
        }

        var container = ISpellContainer.get(stack);
        return container == null
                ? SpellData.EMPTY
                : container.getSpellAtIndex(0);
    }
}
