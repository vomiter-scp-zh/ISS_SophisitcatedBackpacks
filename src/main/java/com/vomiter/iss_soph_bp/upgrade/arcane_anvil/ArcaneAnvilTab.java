package com.vomiter.iss_soph_bp.upgrade.arcane_anvil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.anvil.AnvilUpgradeTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Dimension;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiHelper;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;
import org.jetbrains.annotations.NotNull;

public class ArcaneAnvilTab extends UpgradeSettingsTab<ArcaneAnvilContainer> {
    private static final int[][] SLOT_POSITIONS = {{5, 30}, {43, 30}, {83, 30}};

    public ArcaneAnvilTab(ArcaneAnvilContainer upgradeContainer, Position position, StorageScreenBase<?> screen,
                         Component tabLabel, Component closedTooltip) {
        super(upgradeContainer, position, screen, tabLabel, closedTooltip);
        openTabDimension = new Dimension(105, 56);
    }

    @Override
    protected void moveSlotsToTab() {
        for (int i = 0; i < SLOT_POSITIONS.length; i++) {
            var slot = getContainer().getSlots().get(i);
            slot.x = x - screen.getGuiLeft() + SLOT_POSITIONS[i][0];
            slot.y = y - screen.getGuiTop() + SLOT_POSITIONS[i][1];
        }
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics guiGraphics, @NotNull Minecraft minecraft, int mouseX, int mouseY) {
        super.renderBg(guiGraphics, minecraft, mouseX, mouseY);
        if (!getContainer().isOpen()) return;

        for (var slot : SLOT_POSITIONS) {
            GuiHelper.renderSlotsBackground(guiGraphics, x + slot[0] - 1, y + slot[1] - 1, 1, 1);
        }
        GuiHelper.blit(guiGraphics, x + 26, y + 32, AnvilUpgradeTab.PLUS_SIGN);
        GuiHelper.blit(guiGraphics, x + 63, y + 31, AnvilUpgradeTab.ARROW);

        var slots = getContainer().getSlots();
        if (slots.get(0).hasItem() && slots.get(1).hasItem() && !slots.get(2).hasItem()) {
            GuiHelper.blit(guiGraphics, x + 63, y + 31, AnvilUpgradeTab.RED_CROSS);
        }
    }
}
