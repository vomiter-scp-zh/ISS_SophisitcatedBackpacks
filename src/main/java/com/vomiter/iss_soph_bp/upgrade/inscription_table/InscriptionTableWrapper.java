package com.vomiter.iss_soph_bp.upgrade.inscription_table;

import com.vomiter.iss_soph_bp.compat.ISSCompat;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ComponentItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class InscriptionTableWrapper extends UpgradeWrapperBase<InscriptionTableWrapper, InscriptionTableItem> {

    private final InscriptionTableBookInventory bookInventory;
    private final ScrollInventory scrollInventory;

    protected InscriptionTableWrapper(
            IStorageWrapper storageWrapper,
            ItemStack upgrade,
            Consumer<ItemStack> upgradeSaveHandler
    ) {
        super(storageWrapper, upgrade, upgradeSaveHandler);
        bookInventory = new InscriptionTableBookInventory();
        scrollInventory = new ScrollInventory();
    }

    public InscriptionTableBookInventory getBookInventory() {
        return bookInventory;
    }

    public ScrollInventory getScrollInventory() {
        return scrollInventory;
    }

    public class InscriptionTableBookInventory extends ComponentItemHandler {

        public InscriptionTableBookInventory() {
            super(upgrade, ModCoreDataComponents.LENIENT_CONTAINER.get(), 1);
        }

        @Override
        protected void onContentsChanged(int slot, ItemStack oldStack, ItemStack newStack) {
            super.onContentsChanged(slot, oldStack, newStack);
            InscriptionTableWrapper.this.save();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.isEmpty() || ISSCompat.get().isBook(stack);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }
    }

    public class ScrollInventory implements IItemHandlerModifiable {

        @Override
        public int getSlots() {
            return 12;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        private boolean hasSpellSlot(ISSCompat.BookEditor editor, int slot) {
            return editor != null && slot >= 0 && slot < getSlots() && slot < editor.slots();
        }

        private void saveBook(ItemStack book, ISSCompat.BookEditor editor) {
            editor.save();
            bookInventory.setStackInSlot(0, book);
        }

        @Override
        public @NotNull ItemStack getStackInSlot(int slot) {
            var editor = ISSCompat.get().editBook(bookInventory.getStackInSlot(0));
            if (!hasSpellSlot(editor, slot)) return ItemStack.EMPTY;
            var spell = editor.getSpell(slot);
            return spell == null ? ItemStack.EMPTY : ISSCompat.get().createScroll(spell.id(), spell.level());
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return ISSCompat.get().hasScrollData(stack);
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount <= 0) return ItemStack.EMPTY;
            ItemStack book = bookInventory.getStackInSlot(0).copy();
            var editor = ISSCompat.get().editBook(book);
            if (!hasSpellSlot(editor, slot)) return ItemStack.EMPTY;
            var spell = editor.getSpell(slot);
            if (spell == null || spell.locked() || !editor.remove(slot)) return ItemStack.EMPTY;
            var scroll = ISSCompat.get().createScroll(spell.id(), spell.level());
            if (!simulate) saveBook(book, editor);
            return scroll;
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            ItemStack book = bookInventory.getStackInSlot(0).copy();
            var editor = ISSCompat.get().editBook(book);
            if (!hasSpellSlot(editor, slot) || editor.getSpell(slot) != null) return stack;
            var spell = ISSCompat.get().readScrollForBook(stack);
            if (spell == null || !editor.add(slot, spell)) {
                return stack;
            }
            if (!simulate) saveBook(book, editor);
            return stack.copyWithCount(stack.getCount() - 1);
        }

        @Override
        public void setStackInSlot(int slot, ItemStack stack) {
            ItemStack book = bookInventory.getStackInSlot(0).copy();
            var editor = ISSCompat.get().editBook(book);
            if (!hasSpellSlot(editor, slot)) {
                if (stack.isEmpty()) return;
                throw new IllegalArgumentException("Unavailable spell slot");
            }
            var incoming = ISSCompat.get().readScrollForBook(stack);
            if (!stack.isEmpty() && (stack.getCount() != 1 || incoming == null)) {
                throw new IllegalArgumentException("Invalid Item Or Empty Spell");
            }
            var current = editor.getSpell(slot);
            // The displayed scroll does not carry the spellbook's lock state.
            if (current == null ? incoming == null : current.sameSpell(incoming)) return;
            if (current != null && (current.locked() || !editor.remove(slot))) {
                throw new IllegalStateException("Cannot remove spell");
            }
            if (incoming != null && !editor.add(slot, incoming)) {
                throw new IllegalStateException("Cannot insert spell");
            }
            saveBook(book, editor);
        }
    }
}
