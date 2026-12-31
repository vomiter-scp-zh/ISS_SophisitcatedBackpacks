package com.vomiter.iss_soph_bp;

import io.redspace.ironsspellbooks.item.spell_containers.ScrollContainer;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.skillcasting.skill.SkillData;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class ISSHelper {

    public static boolean isAvailableSpellForServer(@Nullable AbstractSpell spell){
        return spell != null && spell.isEnabled();
    }

    public static boolean isCraftableSpellForServer(@Nullable AbstractSpell spell){
        return isAvailableSpellForServer(spell) && spell.allowCrafting();
    }

    public static ItemStack createScroll(@Nullable SkillData skillData) {
        if (skillData == null) {
            return ItemStack.EMPTY;
        }

        ItemStack scroll = new ItemStack(ItemRegistry.SCROLL.get());
        ScrollContainer.set(scroll, ScrollContainer.create(
                new SkillData(skillData.getHolder(), skillData.getLevel(), false)
        ));
        return scroll;
    }

    @Nullable
    public static SkillData getScrollSpell(ItemStack stack) {
        return stack.is(ItemRegistry.SCROLL.get()) ? ScrollContainer.getScrollData(stack) : null;
    }
}
