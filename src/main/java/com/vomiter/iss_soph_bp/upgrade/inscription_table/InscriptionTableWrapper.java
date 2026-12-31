package com.vomiter.iss_soph_bp.upgrade.inscription_table;

import com.vomiter.iss_soph_bp.ISSHelper;
import io.redspace.ironsspellbooks.item.spell_containers.SpellbookContainer;
import io.redspace.ironsspellbooks.item.spell_containers.SpellbookSkillContainer;
import io.redspace.skillcasting.skill.SkillData;
import io.redspace.ironsspellbooks.item.SpellBook;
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

        private boolean hasSpellSlot(SpellbookSkillContainer container, int slot) {
            return container != null
                    && slot >= 0
                    && slot < getSlots()
                    && slot < container.getMaxSkillCount();
        }

        private void saveBook(ItemStack spellBook, SpellbookSkillContainer container) {
            SpellbookContainer.set(spellBook, container);
            bookInventory.setStackInSlot(0, spellBook);
        }

        @Override
        public @NotNull ItemStack getStackInSlot(int slot) {
            ItemStack spellBook = bookInventory.getStackInSlot(0);
            var container = SpellbookContainer.get(spellBook);

            if (!hasSpellSlot(container, slot)) {
                return ItemStack.EMPTY;
            }

            return ISSHelper.createScroll(container.getSkillAtIndex(slot));
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return ISSHelper.getScrollSpell(stack) != null;
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount <= 0) {
                return ItemStack.EMPTY;
            }

            ItemStack spellBook = bookInventory.getStackInSlot(0);
            var container = SpellbookContainer.get(spellBook);

            if (!hasSpellSlot(container, slot)) {
                return ItemStack.EMPTY;
            }

            SkillData spellData = container.getSkillAtIndex(slot);
            if (spellData == null || !spellData.canRemove()) {
                return ItemStack.EMPTY;
            }

            var mutable = container.mutableCopy();
            if (!mutable.removeSkillAtIndex(slot)) {
                return ItemStack.EMPTY;
            }

            if (!simulate) {
                saveBook(spellBook, mutable.toImmutable());
            }

            return ISSHelper.createScroll(spellData);
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            ItemStack spellBook = bookInventory.getStackInSlot(0);
            var container = SpellbookContainer.get(spellBook);
            SkillData spellData = ISSHelper.getScrollSpell(stack);

            if (!hasSpellSlot(container, slot)
                    || spellData == null
                    || container.getSkillAtIndex(slot) != null) {
                return stack;
            }

            var mutable = container.mutableCopy();
            if (!mutable.setSkillAtIndex(
                    new SkillData(spellData.getHolder(), spellData.getLevel(), false), slot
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
            var container = SpellbookContainer.get(spellBook);

            if (!hasSpellSlot(container, slot)) {
                if (stack.isEmpty()) {
                    return;
                }
                throw new IllegalArgumentException("Unavailable spell slot");
            }

            SkillData current = container.getSkillAtIndex(slot);
            SkillData incoming = ISSHelper.getScrollSpell(stack);

            if (!stack.isEmpty() && (stack.getCount() != 1 || incoming == null)) {
                throw new IllegalArgumentException("Invalid Item Or Empty Spell");
            }

            if (current == incoming
                    || (current != null
                    && incoming != null
                    && current.getHolder().equals(incoming.getHolder())
                    && current.getLevel() == incoming.getLevel())) {
                return;
            }

            var mutable = container.mutableCopy();

            if (current != null
                    && (!current.canRemove() || !mutable.removeSkillAtIndex(slot))) {
                throw new IllegalStateException("Cannot remove spell");
            }

            if (incoming != null
                    && !mutable.setSkillAtIndex(
                    new SkillData(incoming.getHolder(), incoming.getLevel(), false), slot
            )) {
                throw new IllegalStateException("Cannot insert spell");
            }

            saveBook(spellBook, mutable.toImmutable());
        }
    }
}