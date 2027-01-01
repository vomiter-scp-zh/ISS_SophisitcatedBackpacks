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

    boolean hasSpell(@Nullable ResourceLocation id);
    List<ResourceLocation> spellsForFocus(ItemStack focus);
    int minLevel(ResourceLocation id);
    int minLevelForInk(ResourceLocation id, ItemStack ink);
    boolean matchesFocus(ResourceLocation id, ItemStack focus);
    boolean enabled(@Nullable ResourceLocation id);
    boolean allowsCrafting(@Nullable ResourceLocation id);
    boolean canCraft(ResourceLocation id, Player player);
    ItemStack createScroll(ResourceLocation id, int level);

    default boolean craftable(@Nullable ResourceLocation id) {
        return enabled(id) && allowsCrafting(id);
    }
    @Nullable SpellEntry readScroll(ItemStack stack);

    default @Nullable SpellEntry readBookScroll(ItemStack stack) {
        return readScroll(stack);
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
