package com.vomiter.iss_soph_bp.upgrade.alchemist_logistic;

import net.minecraft.network.chat.Component;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ButtonDefinition;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ToggleButton;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Dimension;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiHelper;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.UV;
import net.p3pp3rf1y.sophisticatedcore.upgrades.FilterLogicControl;

import static net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ButtonDefinitions.createToggleButtonDefinition;
import static net.p3pp3rf1y.sophisticatedcore.client.gui.controls.ButtonDefinitions.getBooleanStateData;

public class AlchemistLogisticTab extends UpgradeSettingsTab<AlchemistLogisticContainer> {
    private static final ButtonDefinition.Toggle<Boolean> IS_INPUT = createToggleButtonDefinition(getBooleanStateData(
            GuiHelper.getButtonStateData(new UV(144, 0), "gui.iss_soph_bp.alchemist_logistic.input", Dimension.SQUARE_16, new Position(1, 1)),
            GuiHelper.getButtonStateData(new UV(160, 0), "gui.iss_soph_bp.alchemist_logistic.output", Dimension.SQUARE_16, new Position(1, 1))));
    private final FilterLogicControl.Advanced filterLogicControl;

    public AlchemistLogisticTab(AlchemistLogisticContainer container, Position position, StorageScreenBase<?> screen) {
        super(container, position, screen, Component.translatable("gui.iss_soph_bp.alchemist_logistic"),
                Component.translatable("gui.iss_soph_bp.alchemist_logistic.tooltip"));
        addHideableChild(new ToggleButton<>(new Position(x + 3, y + 24), IS_INPUT,
                button -> container.setIsInput(!container.isInput()), container::isInput));
        filterLogicControl = addHideableChild(new FilterLogicControl.Advanced(
                screen, new Position(x + 3, y + 44), container.getFilterLogicContainer(), 3));
        filterLogicControl.setDimensionsChangedHandler(this::refreshOpenTabDimension);
    }

    @Override
    protected void moveSlotsToTab() {
        filterLogicControl.moveSlotsToView();
    }
}
