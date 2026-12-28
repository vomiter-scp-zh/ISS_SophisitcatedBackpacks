package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Dimension;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiHelper;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;
import net.p3pp3rf1y.sophisticatedcore.upgrades.tank.TankInventoryControl;

import java.util.ArrayList;
import java.util.Optional;

public class AlchemistCauldronTab extends UpgradeSettingsTab<AlchemistCauldronContainer> {
    private static final int[][] SLOT_POSITIONS = {
            {8, 38}, {26, 38}, {8, 56}, {26, 56}, {4, 90}, {30, 90}
    };

    public AlchemistCauldronTab(AlchemistCauldronContainer upgradeContainer, Position position, StorageScreenBase<?> screen) {
        this(upgradeContainer, position, screen,
                Component.translatableWithFallback("gui.iss_soph_bp.alchemist_cauldron", "Alchemist Cauldron"),
                Component.translatableWithFallback("gui.iss_soph_bp.alchemist_cauldron.tooltip", "Alchemist Cauldron"));
    }

    public AlchemistCauldronTab(AlchemistCauldronContainer upgradeContainer, Position position, StorageScreenBase<?> screen, Component tabLabel, Component closedTooltip) {
        super(upgradeContainer, position, screen, tabLabel, closedTooltip);
        openTabDimension = new Dimension(84, 125);
    }

    @Override
    protected void moveSlotsToTab() {
        var slots = getContainer().getSlots();
        for (int i = 0; i < SLOT_POSITIONS.length; i++) {
            slots.get(i).x = x - screen.getGuiLeft() + SLOT_POSITIONS[i][0];
            slots.get(i).y = y - screen.getGuiTop() + SLOT_POSITIONS[i][1];
        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, Minecraft minecraft, int mouseX, int mouseY) {
        super.renderBg(guiGraphics, minecraft, mouseX, mouseY);
        if (!getContainer().isOpen()) return;

        for (var slot : SLOT_POSITIONS) {
            GuiHelper.renderSlotsBackground(guiGraphics, x + slot[0] - 1, y + slot[1] - 1, 1, 1);
        }
        drawLabel(guiGraphics, minecraft, "reagents", "Reagents", 4, 26);
        drawLabel(guiGraphics, minecraft, "fill", "Fill", 4, 76);
        drawLabel(guiGraphics, minecraft, "drain", "Drain", 30, 76);

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(x + 4, y + 142, 0);
        guiGraphics.pose().popPose();
    }

    private void drawLabel(GuiGraphics graphics, Minecraft minecraft, String key, String fallback, int offsetX, int offsetY) {
        graphics.drawString(minecraft.font, Component.translatableWithFallback(
                "gui.iss_soph_bp.alchemist_cauldron." + key, fallback),
                x + offsetX, y + offsetY, 0x404040, false);
    }

    @Override
    public void renderTooltip(Screen screen, GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderTooltip(screen, guiGraphics, mouseX, mouseY);
        if (!getContainer().isOpen()) return;
    }
}
