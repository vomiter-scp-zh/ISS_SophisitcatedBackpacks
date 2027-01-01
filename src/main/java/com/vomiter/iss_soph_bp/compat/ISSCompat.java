package com.vomiter.iss_soph_bp.compat;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface ISSCompat {
    static ISSCompat get() {
        return Holder.INSTANCE;
    }

    final class Holder {//Initialization-on-demand holder idiom
        private static final ISSCompat INSTANCE = load();

        private static ISSCompat load() {
            String implementation = "com.vomiter.iss_soph_bp.compat."
                    + (ISSVersion.isISS4() ? "iss4.ISS4Compat" : "iss3.ISS3Compat");
            try {
                return (ISSCompat) Class.forName(implementation).getConstructor().newInstance();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Unable to initialize " + implementation, e);
            }
        }
    }

    default void validate(ResourceLocation spellId){
        var hasSpell = hasSpell(spellId);
        if (!hasSpell) throw new IllegalArgumentException("Spell with id [" + spellId + "] does not exist");
    }

    int minLevel(ResourceLocation id);
    int minLevelForInk(ResourceLocation id, ItemStack ink);
    boolean matchesFocus(ResourceLocation id, ItemStack focus);
    boolean canCraft(ResourceLocation id, Player player);

    boolean hasSpell(@Nullable ResourceLocation id);
    List<ResourceLocation> spellsForFocus(ItemStack focus);
    boolean enabled(@Nullable ResourceLocation id);
    boolean allowsCrafting(@Nullable ResourceLocation id);
    ItemStack createScroll(ResourceLocation id, int level);

    default boolean craftable(@Nullable ResourceLocation id) {
        return enabled(id) && allowsCrafting(id);
    }


    /**
     * Reads the skill data stored in a scroll.
     *
     * @param spellOnly whether to accept only spells.
     *                  Ignored in ISS3, where all skills are spells.
     * @return the entry, or null if no matching skill is present.
     */
    @Nullable SpellEntry readScroll(ItemStack stack, boolean spellOnly);

    /**
     * Reads only spells from a scroll.
     */
    default @Nullable SpellEntry readScroll(ItemStack stack) {
        return readScroll(stack, true);
    }

    /**
     * Reads any skill that can be stored in a spellbook,
     * including non-spell skills in ISS4.
     */
    default @Nullable SpellEntry readScrollForBook(ItemStack stack) {
        return readScroll(stack, false);
    }

    boolean isInk(ItemStack stack);
    boolean isFocus(ItemStack stack);
    boolean isBook(ItemStack stack);
    boolean hasScrollData(ItemStack stack);
    @Nullable BookEditor editBook(ItemStack book);

    record SpellEntry(ResourceLocation id, int level, boolean locked) {
        public boolean sameSpell(@Nullable SpellEntry other) {
            return other != null && id.equals(other.id) && level == other.level;
        }
    }

    /** A detached mutable copy of the native spellbook container, committed only after success. */
    interface BookEditor {
        int slots();
        @Nullable SpellEntry getSpell(int slot);
        boolean remove(int slot);
        boolean add(int slot, SpellEntry spell);
        void save();
    }
}
