package com.vomiter.iss_soph_bp.upgrade.alchemist_pump;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ButtonDefinition;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ToggleButton;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeContainer;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeTab;

import static net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ButtonDefinitions.createToggleButtonDefinition;
import static net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ButtonDefinitions.getBooleanStateData;

public class AlchemistPumpTab extends PumpUpgradeTab.Advanced {
    private static final ButtonDefinition.Toggle<Boolean> INTERACT_WITH_BACKPACK = createToggleButtonDefinition(getBooleanStateData(
            new ToggleButton.StateData(null, Component.translatable("gui.iss_soph_bp.alchemist_pump.interact_with_backpack_item_inventory")),
            new ToggleButton.StateData(null, Component.translatable("gui.iss_soph_bp.alchemist_pump.do_not_interact_with_backpack_item_inventory"))));

    private final ItemStack waterBottle = new ItemStack(Items.POTION);
    private final ItemStack barrier = new ItemStack(Items.BARRIER);

    public AlchemistPumpTab(PumpUpgradeContainer container, Position position, StorageScreenBase<?> screen) {
        super(container, position, screen);
        waterBottle.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.WATER));
        var alchemistContainer = (AlchemistPumpContainer) container;
        addHideableChild(new ToggleButton<>(new Position(x + 75, y + 24), INTERACT_WITH_BACKPACK,
                button -> alchemistContainer.setInteractWithBackpackItemInventory(!alchemistContainer.shouldInteractWithBackpackItemInventory()),
                alchemistContainer::shouldInteractWithBackpackItemInventory) {
            @Override
            protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
                guiGraphics.renderFakeItem(waterBottle, x + 1, y + 1);
                if (!getState.get()) {
                    guiGraphics.pose().pushPose();
                    guiGraphics.pose().translate(0, 0, 50);
                    guiGraphics.renderFakeItem(barrier, x + 1, y + 1);
                    guiGraphics.pose().popPose();
                }
            }
        });
    }
}
