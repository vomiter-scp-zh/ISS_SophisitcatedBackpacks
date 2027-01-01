package com.vomiter.iss_soph_bp.compat;

import io.redspace.ironsspellbooks.item.InkItem;
import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** ISS APIs whose binary signatures are shared by both supported versions. */
public interface ISSCommonCompat extends ISSCompat {

    @Override
    default boolean isInk(ItemStack stack) {
        return stack.getItem() instanceof InkItem;
    }

    @Override
    default boolean isFocus(ItemStack stack) {
        return stack.is(ModTags.SCHOOL_FOCUS);
    }

    @Override
    default boolean isBook(ItemStack stack) {
        return stack.getItem() instanceof SpellBook;
    }
}
