package com.vomiter.iss_soph_bp.upgrade.inscription_table;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Dimension;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiHelper;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;

public class InscriptionTableTab extends UpgradeSettingsTab<InscriptionTableContainer> {
    static int[][] SLOT_POSITIONS = new int[13][2];

    static {
        SLOT_POSITIONS[0] = new int[]{33, 28};
        for (int i = 0; i < 12; i++) {
            SLOT_POSITIONS[i + 1] = new int[]{6 + 18 * (i % 4), 50 + 18 * (i /4)};
        }
    }

    public InscriptionTableTab(InscriptionTableContainer upgradeContainer, Position position, StorageScreenBase<?> screen, Component tabLabel, Component closedTooltip) {
        super(upgradeContainer, position, screen, tabLabel, closedTooltip);
        openTabDimension = new Dimension(84, 125);
    }

    private void applySlotPositions(){
        for (int i = 0; i < SLOT_POSITIONS.length; i++) {
            var slot = getContainer().getSlots().get(i);
            var origin = new int[]{x - screen.getGuiLeft(), y - screen.getGuiTop()};
            slot.x = origin[0] + SLOT_POSITIONS[i][0];
            slot.y = origin[1] + SLOT_POSITIONS[i][1];
        }
    }

    @Override
    protected void moveSlotsToTab() {
        applySlotPositions();
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, Minecraft minecraft, int mouseX, int mouseY) {
        super.renderBg(guiGraphics, minecraft, mouseX, mouseY);
        if (!getContainer().isOpen()) return;
        for (var slot : SLOT_POSITIONS) {
            GuiHelper.renderSlotsBackground(guiGraphics, x + slot[0] - 1, y + slot[1] - 1, 1, 1);
        }
    }
}
