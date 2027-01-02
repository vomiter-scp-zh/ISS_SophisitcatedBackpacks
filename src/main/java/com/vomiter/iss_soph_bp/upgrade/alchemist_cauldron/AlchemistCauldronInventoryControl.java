package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import com.vomiter.iss_soph_bp.ISSBackpacks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeInventoryControlBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.*;
import net.p3pp3rf1y.sophisticatedcore.util.FluidTooltipHelper;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AlchemistCauldronInventoryControl extends UpgradeInventoryControlBase {

    private final AlchemistCauldronContainer container;
    private final Position pos;
    private final int height;
    private final StorageScreenBase<?> screen;
    private static final int TANK_WIDTH = 18;
    private static final int INNER_WIDTH = 16;
    private static final int SEGMENT_HEIGHT = 18;
    private static final ResourceLocation CAULDRON_BACKGROUND =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/cauldron_inner.png");
    private static final ResourceLocation WHITE_SCALE =
            ResourceLocation.fromNamespaceAndPath(ISSBackpacks.MODID, "textures/gui/cauldron_scale.png");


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
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        //draw empty
        renderBackground(guiGraphics);
        renderFluid(guiGraphics);
        renderGlassOverlay(guiGraphics);
    }

    public void renderTooltip(StorageScreenBase<?> screen, @NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {

        int screenX = screen.getGuiLeft() + this.pos.x() + 10;
        int screenY = screen.getGuiTop() + this.pos.y() + 1;
        if (mouseX >= screenX && mouseX < screenX + 16 && mouseY >= screenY && mouseY < screenY + this.height - 2) {
            List<Component> tooltip = new ArrayList<>();
            boolean allEmpty = true;
            int total = 0;
            for (FluidStack fluidContent : container.getFluidContents()) {
                if (!fluidContent.isEmpty()) {
                    tooltip.addFirst(MutableComponent.create(fluidContent.getHoverName().getContents())
                            .append(" ")
                            .append(fluidContent.getAmount() + "mB")
                    );
                    allEmpty = false;
                    total += fluidContent.getAmount();
                }
            }
            tooltip.add(
                    MutableComponent.create(Component.literal("Total: ").getContents())
                            .append(FluidTooltipHelper.getContentsTooltip(new FluidStack(Fluids.WATER, total), container.getTankCapacity()))
            );
            guiGraphics.renderTooltip(screen.getMinecraft().font, tooltip, Optional.empty(), mouseX, mouseY);
        }

    }


    private void renderFluid(GuiGraphics guiGraphics) {
        int capacity = container.getTankCapacity();
        int interiorHeight = height - 2;
        if (capacity <= 0 || interiorHeight <= 0) return;

        long accumulatedAmount = 0;
        int usedHeight = 0;

        guiGraphics.pose().pushPose();
        try {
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
                            pos.x() + 1 + 9,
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

    private void renderGlassOverlay(GuiGraphics graphics) {
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 100.0F);

        for (int offset = 0; offset < height; offset += SEGMENT_HEIGHT) {
            int segmentHeight = Math.min(
                    SEGMENT_HEIGHT,
                    height - offset
            );

            graphics.blit(
                    WHITE_SCALE,
                    pos.x() + 9 + 1,
                    pos.y() + offset,
                    0, 0,
                    INNER_WIDTH, segmentHeight,
                    INNER_WIDTH, SEGMENT_HEIGHT
            );
        }

        graphics.pose().popPose();
    }


    private void renderBackground(GuiGraphics graphics) {
        int left = pos.x() + 9;
        int top = pos.y();
        int endHeight = Math.min(SEGMENT_HEIGHT, height / 2);

        GuiHelper.blit(
                graphics,
                left,
                top,
                GuiHelper.BAR_BACKGROUND_TOP,
                TANK_WIDTH,
                endHeight
        );

        int middleEnd = height - endHeight;

        for (int offset = endHeight;
             offset < middleEnd;
             offset += SEGMENT_HEIGHT) {

            int segmentHeight = Math.min(
                    SEGMENT_HEIGHT,
                    middleEnd - offset
            );

            GuiHelper.blit(
                    graphics,
                    left,
                    top + offset,
                    GuiHelper.BAR_BACKGROUND_MIDDLE,
                    TANK_WIDTH,
                    segmentHeight
            );
        }

        GuiHelper.blit(
                graphics,
                left,
                top + height - endHeight,
                GuiHelper.BAR_BACKGROUND_BOTTOM,
                TANK_WIDTH,
                endHeight
        );

        int interiorHeight = height - 2;
        for (int offset = 0; offset < interiorHeight; offset += INNER_WIDTH) {
            int tileHeight = Math.min(INNER_WIDTH, interiorHeight - offset);
            graphics.blit(CAULDRON_BACKGROUND, left + 1, top + 1 + offset,
                    0, 0, INNER_WIDTH, tileHeight, INNER_WIDTH, INNER_WIDTH);
        }
    }

}
