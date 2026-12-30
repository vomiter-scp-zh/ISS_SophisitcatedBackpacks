package com.vomiter.iss_soph_bp.upgrade.inscription_table;

import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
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
            return stack.isEmpty() || stack.getItem() instanceof SpellBook;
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

        private boolean hasSpellSlot(ISpellContainer container, int slot) {
            return container != null
                    && slot >= 0
                    && slot < getSlots()
                    && slot < container.getMaxSpellCount();
        }

        private SpellData getScrollSpell(ItemStack stack) {
            if (!stack.is(ItemRegistry.SCROLL.get())) {
                return SpellData.EMPTY;
            }

            var container = ISpellContainer.get(stack);
            return container == null
                    ? SpellData.EMPTY
                    : container.getSpellAtIndex(0);
        }

        private ItemStack createScroll(SpellData spellData) {
            if (spellData == SpellData.EMPTY) {
                return ItemStack.EMPTY;
            }

            ItemStack scroll = new ItemStack(ItemRegistry.SCROLL.get());
            ISpellContainer.createScrollContainer(
                    spellData.getSpell(), spellData.getLevel(), scroll
            );
            return scroll;
        }

        private void saveBook(ItemStack spellBook, ISpellContainer container) {
            ISpellContainer.set(spellBook, container);
            bookInventory.setStackInSlot(0, spellBook);
        }

        @Override
        public @NotNull ItemStack getStackInSlot(int slot) {
            ItemStack spellBook = bookInventory.getStackInSlot(0);
            var container = ISpellContainer.get(spellBook);

            if (!hasSpellSlot(container, slot)) {
                return ItemStack.EMPTY;
            }

            return createScroll(container.getSpellAtIndex(slot));
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return getScrollSpell(stack) != SpellData.EMPTY;
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount <= 0) {
                return ItemStack.EMPTY;
            }

            ItemStack spellBook = bookInventory.getStackInSlot(0);
            var container = ISpellContainer.get(spellBook);

            if (!hasSpellSlot(container, slot)) {
                return ItemStack.EMPTY;
            }

            SpellData spellData = container.getSpellAtIndex(slot);
            if (spellData == SpellData.EMPTY || !spellData.canRemove()) {
                return ItemStack.EMPTY;
            }

            var mutable = container.mutableCopy();
            if (!mutable.removeSpellAtIndex(slot)) {
                return ItemStack.EMPTY;
            }

            if (!simulate) {
                saveBook(spellBook, mutable.toImmutable());
            }

            return createScroll(spellData);
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            ItemStack spellBook = bookInventory.getStackInSlot(0);
            var container = ISpellContainer.get(spellBook);
            SpellData spellData = getScrollSpell(stack);

            if (!hasSpellSlot(container, slot)
                    || spellData == SpellData.EMPTY
                    || container.getSpellAtIndex(slot) != SpellData.EMPTY) {
                return stack;
            }

            var mutable = container.mutableCopy();
            if (!mutable.addSpellAtIndex(
                    spellData.getSpell(), spellData.getLevel(), slot, false
            )) {
                return stack;
            }

            if (!simulate) {
                saveBook(spellBook, mutable.toImmutable());
            }

            return stack.copyWithCount(stack.getCount() - 1);
        }

        @Override
        public void setStackInSlot(int slot, ItemStack stack) {
            ItemStack spellBook = bookInventory.getStackInSlot(0);
            var container = ISpellContainer.get(spellBook);

            if (!hasSpellSlot(container, slot)) {
                if (stack.isEmpty()) {
                    return;
                }
                throw new IllegalArgumentException("Unavailable spell slot");
            }

            SpellData current = container.getSpellAtIndex(slot);
            SpellData incoming = getScrollSpell(stack);

            if (!stack.isEmpty() && (stack.getCount() != 1 || incoming == SpellData.EMPTY)) {
                throw new IllegalArgumentException("Invalid Item Or Empty Spell");
            }

            if (current == incoming
                    || (current != SpellData.EMPTY
                    && incoming != SpellData.EMPTY
                    && current.getSpell() == incoming.getSpell()
                    && current.getLevel() == incoming.getLevel())) {
                return;
            }

            var mutable = container.mutableCopy();

            if (current != SpellData.EMPTY
                    && (!current.canRemove() || !mutable.removeSpellAtIndex(slot))) {
                throw new IllegalStateException("Cannot remove spell");
            }

            if (incoming != SpellData.EMPTY
                    && !mutable.addSpellAtIndex(
                    incoming.getSpell(), incoming.getLevel(), slot, false
            )) {
                throw new IllegalStateException("Cannot insert spell");
            }

            saveBook(spellBook, mutable.toImmutable());
        }
    }
}