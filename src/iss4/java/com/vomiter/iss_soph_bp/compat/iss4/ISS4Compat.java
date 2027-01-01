package com.vomiter.iss_soph_bp.compat.iss4;

import com.vomiter.iss_soph_bp.compat.ISSCommonCompat;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.ironsspellbooks.item.spell_containers.ScrollContainer;
import io.redspace.ironsspellbooks.item.spell_containers.SpellbookContainer;
import io.redspace.skillcasting.skill.SkillData;
import io.redspace.skillcasting.registry.SkillRegistry;
import io.redspace.ironsspellbooks.item.InkItem;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class ISS4Compat implements ISSCommonCompat {
    private static @Nullable AbstractSpell findSpell(@Nullable ResourceLocation id) {
        if (id == null) return null;
        var spell = SpellRegistry.getSpell(id);
        return spell;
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
                .map(AbstractSpell::getSkillId)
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
        return toScroll(new SkillData(SkillRegistry.holder(id), level, false));
    }

    @Nullable
    public static SkillData scrollData(ItemStack stack) {
        return stack.is(ItemRegistry.SCROLL.get()) ? ScrollContainer.getScrollData(stack) : null;
    }

    private static ItemStack toScroll(@Nullable SkillData data) {
        if (data == null) return ItemStack.EMPTY;
        ItemStack scroll = new ItemStack(ItemRegistry.SCROLL.get());
        ScrollContainer.set(scroll, ScrollContainer.create(new SkillData(data.getHolder(), data.getLevel(), false)));
        return scroll;
    }

    @Override
    public boolean hasScrollData(ItemStack stack) {
        return scrollData(stack) != null;
    }

    @Nullable
    private static SpellEntry toEntry(@Nullable SkillData data) {
        return data == null
                ? null
                : new SpellEntry(data.getSkill().getSkillId(), data.getLevel(), data.isLocked());
    }

    @Override
    public SpellEntry readScroll(ItemStack stack, boolean spellOnly) {
        var data = scrollData(stack);
        if (!spellOnly) return toEntry(data);
        return data != null && data.getSkill() instanceof AbstractSpell ? toEntry(data) : null;
    }

    @Override
    public BookEditor editBook(ItemStack book) {
        var container = SpellbookContainer.get(book);
        if (container == null) return null;
        var mutable = container.mutableCopy();
        return new BookEditor() {
            public int slots() { return container.getMaxSkillCount(); }
            public SpellEntry getSpell(int slot) { return toEntry(container.getSkillAtIndex(slot)); }
            public boolean remove(int slot) { return mutable.removeSkillAtIndex(slot); }
            public boolean add(int slot, SpellEntry spell) {
                return mutable.setSkillAtIndex(new SkillData(SkillRegistry.holder(spell.id()), spell.level(), spell.locked()), slot);
            }
            public void save() { SpellbookContainer.set(book, mutable.toImmutable()); }
        };
    }
}
