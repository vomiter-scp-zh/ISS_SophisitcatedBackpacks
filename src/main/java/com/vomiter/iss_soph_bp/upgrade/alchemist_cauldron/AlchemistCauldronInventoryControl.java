package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeInventoryControlBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiHelper;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;
import net.p3pp3rf1y.sophisticatedcore.upgrades.tank.TankInventoryControl;

public class AlchemistCauldronInventoryControl extends UpgradeInventoryControlBase {

    private final AlchemistCauldronContainer container;
    private final Position pos;
    private final int height;
    private final StorageScreenBase<?> screen;

    public AlchemistCauldronInventoryControl(
            int upgradeSlot,
            AlchemistCauldronContainer container,
            Position pos,
            int height,
            StorageScreenBase<?> screen) {
        this.container = container;
        this.pos = pos;
        this.height = Math.max(0, height);
        this.screen = screen;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        //draw empty
        TankInventoryControl.renderTank(guiGraphics, pos.x(), pos.y(), height, FluidStack.EMPTY, container.getTankCapacity());
        renderFluid(guiGraphics);
    }

    private void renderFluid(GuiGraphics guiGraphics) {
        int capacity = container.getTankCapacity();
        int interiorHeight = height - 2;
        if (capacity <= 0 || interiorHeight <= 0) return;

        long accumulatedAmount = 0;
        int usedHeight = 0;

        guiGraphics.pose().pushPose();
        try {
            guiGraphics.pose().translate(0, 0, 101);

            for (FluidStack fluid : container.getFluidContents()) {
                if (fluid.isEmpty()) continue;

                accumulatedAmount = Math.min(
                        (long) capacity,
                        accumulatedAmount + fluid.getAmount()
                );

                int nextHeight = (int) (
                        accumulatedAmount * interiorHeight / capacity
                );
                int segmentHeight = nextHeight - usedHeight;

                if (segmentHeight > 0) {
                    renderFluid(
                            guiGraphics,
                            pos.x() + 1,
                            pos.y() + height - 1 - nextHeight,
                            segmentHeight,
                            fluid
                    );
                }

                usedHeight = nextHeight;
                if (usedHeight >= interiorHeight) break;
            }
        } finally {
            guiGraphics.pose().popPose();
        }
    }

    private static void renderFluid(GuiGraphics guiGraphics, int x, int y, int height, FluidStack contents) {

        IClientFluidTypeExtensions renderProperties = IClientFluidTypeExtensions.of(contents.getFluid());
        ResourceLocation texture = renderProperties.getStillTexture(contents);
        TextureAtlasSprite still = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
        GuiHelper.renderTiledFluidTextureAtlas(guiGraphics, still, renderProperties.getTintColor(contents), x, y, height);
    }

}
