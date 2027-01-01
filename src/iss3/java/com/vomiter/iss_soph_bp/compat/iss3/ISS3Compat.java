package com.vomiter.iss_soph_bp.compat.iss3;

import com.vomiter.iss_soph_bp.compat.ISSCommonCompat;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.spells.NoneSpell;
import io.redspace.ironsspellbooks.item.InkItem;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class ISS3Compat implements ISSCommonCompat {
    private static @Nullable AbstractSpell findSpell(@Nullable ResourceLocation id) {
        if (id == null) return null;
        var spell = SpellRegistry.getSpell(id);
        return spell == null || spell instanceof NoneSpell ? null : spell;
    }

    private static AbstractSpell requireSpell(ResourceLocation id) {
        var spell = findSpell(id);
        if (spell == null) {
            throw new IllegalArgumentException("Spell with id [" + id + "] does not exist");
        }
        return spell;
    }

    @Override
    public boolean hasSpell(@Nullable ResourceLocation id) {
        return findSpell(id) != null;
    }

    @Override
    public List<ResourceLocation> spellsForFocus(ItemStack focus) {
        if (!isFocus(focus)) return List.of();
        return SchoolRegistry.getSchoolsFromFocus(focus).stream()
                .flatMap(school -> SpellRegistry.getSpellsForSchool(school).stream())
                .filter(AbstractSpell::allowCrafting)
                .filter(AbstractSpell::isEnabled)
                .map(AbstractSpell::getSpellResource)
                .toList();
    }

    @Override
    public int minLevel(ResourceLocation id) {
        return requireSpell(id).getMinLevel();
    }

    @Override
    public int minLevelForInk(ResourceLocation id, ItemStack ink) {
        var spell = requireSpell(id);
        return ink.getItem() instanceof InkItem item ? spell.getMinLevelForRarity(item.getRarity()) : 0;
    }

    @Override
    public boolean matchesFocus(ResourceLocation id, ItemStack focus) {
        return requireSpell(id).getSchoolType().isFocus(focus);
    }

    @Override
    public boolean enabled(@Nullable ResourceLocation id) {
        var spell = findSpell(id);
        return spell != null && spell.isEnabled();
    }

    @Override
    public boolean allowsCrafting(@Nullable ResourceLocation id) {
        var spell = findSpell(id);
        return spell != null && spell.allowCrafting();
    }

    @Override
    public boolean canCraft(ResourceLocation id, Player player) {
        return requireSpell(id).canBeCraftedBy(player);
    }

    @Override
    public ItemStack createScroll(ResourceLocation id, int level) {
        return toScroll(new SpellData(SpellRegistry.getSpell(id), level));
    }

    public static SpellData scrollData(ItemStack stack) {
        if (!stack.is(ItemRegistry.SCROLL.get())) return SpellData.EMPTY;
        var container = ISpellContainer.get(stack);
        return container == null ? SpellData.EMPTY : container.getSpellAtIndex(0);
    }

    private static ItemStack toScroll(SpellData data) {
        if (data == SpellData.EMPTY) return ItemStack.EMPTY;
        ItemStack scroll = new ItemStack(ItemRegistry.SCROLL.get());
        ISpellContainer.createScrollContainer(data.getSpell(), data.getLevel(), scroll);
        return scroll;
    }

    @Override
    public boolean hasScrollData(ItemStack stack) {
        return scrollData(stack) != SpellData.EMPTY;
    }

    @Nullable
    private static SpellEntry toEntry(SpellData data) {
        return data == null
                || data == SpellData.EMPTY
                || data.getSpell() == null
                || data.getSpell() instanceof NoneSpell
                ? null
                : new SpellEntry(data.getSpell().getSpellResource(), data.getLevel(), data.isLocked());
    }

    @Override
    public SpellEntry readScroll(ItemStack stack, boolean spellOnly) {
        return toEntry(scrollData(stack));
    }

    @Override
    public BookEditor editBook(ItemStack book) {
        var container = ISpellContainer.get(book);
        if (container == null) return null;
        var mutable = container.mutableCopy();
        return new BookEditor() {
            public int slots() { return container.getMaxSpellCount(); }
            public SpellEntry getSpell(int slot) { return toEntry(container.getSpellAtIndex(slot)); }
            public boolean remove(int slot) { return mutable.removeSpellAtIndex(slot); }
            public boolean add(int slot, SpellEntry spell) {
                var existing = mutable.getSpellAtIndex(slot);

                //If this spell data is not valid, then it can be replaced.
                if (existing != SpellData.EMPTY && existing.getSpell() instanceof NoneSpell) {
                    mutable.removeSpellAtIndex(slot);
                }

                return mutable.addSpellAtIndex(SpellRegistry.getSpell(spell.id()), spell.level(), slot, false);
            }
            public void save() { ISpellContainer.set(book, mutable.toImmutable()); }
        };
    }
}
