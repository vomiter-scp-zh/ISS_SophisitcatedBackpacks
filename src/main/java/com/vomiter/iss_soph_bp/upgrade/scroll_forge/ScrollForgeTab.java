package com.vomiter.iss_soph_bp.upgrade.scroll_forge;

import com.vomiter.iss_soph_bp.compat.ISSCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.Button;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ButtonDefinition;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.LargeResultSelector;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.*;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

public class ScrollForgeTab extends UpgradeSettingsTab<ScrollForgeContainer> {

    private static final TextureBlitData BROWSE_BUTTON_FOREGROUND = new TextureBlitData(GuiHelper.ICONS, new Position(2, 2), Dimension.SQUARE_256, new UV(49, 157), Dimension.SQUARE_12);;
    private static final ButtonDefinition BROWSE_RESULTS = new ButtonDefinition(new Dimension(14, 14), GuiHelper.DEFAULT_BUTTON_BACKGROUND, GuiHelper.DEFAULT_BUTTON_HOVERED_BACKGROUND, BROWSE_BUTTON_FOREGROUND, Component.translatable(TranslationHelper.INSTANCE.translButton("browse_results")));
    private final Button browseButton;
    static int[][] SLOT_POSITIONS = new int[4][2];
    static {
        for (int i = 0; i < 3; i++) {
            SLOT_POSITIONS[i] = new int[]{8 + i *18, 28};
        }
        SLOT_POSITIONS[3] = new int[] {26, 64};
    }

    public ScrollForgeTab(ScrollForgeContainer upgradeContainer, Position position, StorageScreenBase<?> screen, Component tabLabel, Component closedTooltip) {
        super(upgradeContainer, position, screen, tabLabel, closedTooltip);
        this.browseButton = new Button(this.getBrowseButtonPosition(), BROWSE_RESULTS, (button) -> {
            if (button == 0) {
                this.openLargeResultSelector();
            }

        }) {
            protected void renderHoveredBackground(GuiGraphics guiGraphics) {
                GuiHelper.blit(guiGraphics, this.x, this.y, GuiHelper.DEFAULT_BUTTON_HOVERED_BACKGROUND, this.getWidth(), this.getHeight());
            }

            protected void renderBg(@NotNull GuiGraphics guiGraphics, @NotNull Minecraft minecraft, int mouseX, int mouseY) {
                if (this.isMouseOver(mouseX, mouseY)) {
                    this.renderHoveredBackground(guiGraphics);
                } else {
                    GuiHelper.blit(guiGraphics, this.x, this.y, GuiHelper.DEFAULT_BUTTON_BACKGROUND, this.getWidth(), this.getHeight());
                }

            }
        };
        addHideableChild(this.browseButton);
        openTabDimension = new Dimension(84, 125);
    }

    private Position getBrowseButtonPosition() {
        return new Position(this.getBrowseButtonX(), this.getBrowseButtonY());
    }

    private int getBrowseButtonX() {
        return this.x + 67;
    }

    private int getBrowseButtonY() {
        return this.y + 22;
    }

    private void openLargeResultSelector() {
        List<LargeResultSelector.ResultEntry> results = new ArrayList();
        var spells = getContainer().getUpgradeWrapper().generateSpellList();
        int selected = -1;
        for (int i = 0; i < spells.size(); i++) {
            var spell = spells.get(i);
            if (spell.equals(getContainer().getUpgradeWrapper().getSelected())){
                selected = i;
            }
            results.add(new LargeResultSelector.ResultEntry(i, getContainer().getUpgradeWrapper().createScroll(spell, minecraft.player), false));
        }
        this.screen.setModalOverlay(
                new ScrollSelector(
                        this.screen,
                        results,
                        selected,
                        i -> {
                            var spell = spells.get(i);
                            var spellData = ISSCompat.get().readScroll(getContainer().getUpgradeWrapper().createScroll(spell, minecraft.player));
                            boolean canMake = getContainer().getUpgradeWrapper().canMakeScrollWithIngredients(spellData);
                            if (canMake) getContainer().selectSpell(spells.get(i));
                        },
                        SoundEvents.UI_STONECUTTER_SELECT_RECIPE
                )
        );
    }


    @Override
    protected void moveSlotsToTab() {
        for (int i = 0; i < SLOT_POSITIONS.length; i++) {
            var slot = getContainer().getSlots().get(i);
            var origin = new int[]{x - screen.getGuiLeft(), y - screen.getGuiTop()};
            slot.x = origin[0] + SLOT_POSITIONS[i][0];
            slot.y = origin[1] + SLOT_POSITIONS[i][1];
        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, Minecraft minecraft, int mouseX, int mouseY) {
        super.renderBg(guiGraphics, minecraft, mouseX, mouseY);
        if (!getContainer().isOpen()) return;
        for (var slot : SLOT_POSITIONS) {
            GuiHelper.renderSlotsBackground(guiGraphics, x + slot[0] - 1, y + slot[1] - 1, 1, 1);
        }
        this.browseButton.render(guiGraphics, mouseX, mouseY, 0.0F);
    }

    public class ScrollSelector extends LargeResultSelector {
        public ScrollSelector(StorageScreenBase<?> screen, List<ResultEntry> results, int selectedResultIndex, IntConsumer onSelect, SoundEvent selectSound) {
            super(screen, results, selectedResultIndex, onSelect, selectSound);
        }
    }
}
