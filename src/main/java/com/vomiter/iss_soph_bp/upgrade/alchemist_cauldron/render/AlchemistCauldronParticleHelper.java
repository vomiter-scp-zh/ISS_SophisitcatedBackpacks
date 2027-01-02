package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.render;

import io.redspace.ironsspellbooks.particle.CauldronParticleOptions;
import io.redspace.ironsspellbooks.registries.ParticleRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedcore.renderdata.RenderInfo;
import net.p3pp3rf1y.sophisticatedcore.renderdata.TankPosition;
import org.joml.Vector3f;

import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.function.Function;

public class AlchemistCauldronParticleHelper {
    // Bounds of backpack_left/right_tank_fluid.json, in block units.
    private static final double TANK_OFFSET = 6.4 / 16;
    private static final double TANK_BOTTOM = 1.5 / 16;
    private static final double TANK_HEIGHT = 6.0 / 16;
    private static final Map<LivingEntity, Long> LAST_WORN_TICK = new WeakHashMap<>();
    private static final Map<TextureAtlasSprite, Integer> SPRITE_AVERAGE_COLORS = new WeakHashMap<>();

    public static void spawnBlockParticles(Level level, BlockPos pos, Direction facing, RenderInfo renderInfo) {
        for (var entry : renderInfo.getTankRenderInfos().entrySet()) {
            if (!(entry.getValue() instanceof AlchemistCauldronRenderInfo cauldron)) continue;
            float fillRatio = getFillRatio(cauldron);
            if (fillRatio <= 0) continue;

            Direction tankDirection = entry.getKey() == TankPosition.LEFT
                    ? facing.getClockWise() : facing.getCounterClockWise();
            double sideOffset = TANK_OFFSET + Mth.randomBetween(level.random, -0.035f, 0.035f);
            double depthOffset = Mth.randomBetween(level.random, -0.05f, 0.05f);
            Vec3 center = new Vec3(
                    pos.getX() + 0.5 + tankDirection.getStepX() * sideOffset + facing.getStepX() * depthOffset,
                    pos.getY() + getSurfaceHeight(fillRatio),
                    pos.getZ() + 0.5 + tankDirection.getStepZ() * sideOffset + facing.getStepZ() * depthOffset);
            spawnBubble(level, pos, center, cauldron);
        }
    }

    public static void spawnWornParticles(LivingEntity entity, RenderInfo renderInfo,
                                          Function<Vector3f, Vector3f> toWorldPosition) {
        Level level = entity.level();
        long gameTime = level.getGameTime();
        // The layer may render several times in one client tick
        if (Objects.equals(LAST_WORN_TICK.put(entity, gameTime), gameTime)) return;

        for (var entry : renderInfo.getTankRenderInfos().entrySet()) {
            if (!(entry.getValue() instanceof AlchemistCauldronRenderInfo cauldron)) continue;
            float fillRatio = getFillRatio(cauldron);
            if (fillRatio <= 0) continue;

            float sideOffset = (float) (entry.getKey() == TankPosition.LEFT ? -TANK_OFFSET : TANK_OFFSET);
            Vector3f local = new Vector3f(
                    sideOffset + Mth.randomBetween(level.random, -0.035f, 0.035f),
                    (float) getSurfaceHeight(fillRatio) - 0.05f,
                    -0.4f + Mth.randomBetween(level.random, -0.05f, 0.05f));
            Vector3f center = toWorldPosition.apply(local);
            spawnBubble(level, entity.blockPosition(), new Vec3(center.x(), center.y(), center.z()), cauldron);
        }
    }

    private static float getFillRatio(AlchemistCauldronRenderInfo cauldron) {
        float fillRatio = 0;
        for (var fluid : cauldron.fluidInfos) {
            if (!fluid.fluidStack().isEmpty()) fillRatio += fluid.ratio();
        }
        return fillRatio;
    }

    private static double getSurfaceHeight(float fillRatio) {
        return TANK_BOTTOM + TANK_HEIGHT * fillRatio + 0.01;
    }

    private static void spawnBubble(Level level, BlockPos pos, Vec3 center, AlchemistCauldronRenderInfo cauldron) {
        int color = getAverageWaterColor(level, pos, cauldron);
        Vector3f tint = new Vector3f(
                brighten(color >> 16 & 0xFF),
                brighten(color >> 8 & 0xFF),
                brighten(color & 0xFF));
        CauldronParticleOptions options = new CauldronParticleOptions(ParticleRegistry.TINTED_BUBBLE_POP_PARTICLE.get(), pos);
        ((ITintedBackpackParticle) options).issbp$setTint(tint);
        level.addParticle(options, false, center.x, center.y, center.z, 0, 0, 0);
    }

    public static int getAverageWaterColor(Level level, BlockPos pos, AlchemistCauldronRenderInfo cauldron) {
        long red = 0;
        long green = 0;
        long blue = 0;
        int totalAmount = 0;
        for (var fluidInfo : cauldron.fluidInfos) {
            FluidStack fluid = fluidInfo.fluidStack();
            if (fluid.isEmpty()) continue;
            int color = getFluidTintColor(level, pos, fluid);
            int amount = fluid.getAmount();
            red += (long) (color >> 16 & 0xFF) * amount;
            green += (long) (color >> 8 & 0xFF) * amount;
            blue += (long) (color & 0xFF) * amount;
            totalAmount += amount;
        }
        if (totalAmount == 0) return 0xFFFFFFFF;
        return 0xFF000000 | (int) (red / totalAmount) << 16
                | (int) (green / totalAmount) << 8 | (int) (blue / totalAmount);
    }

    private static int getFluidTintColor(Level level, BlockPos pos, FluidStack fluid) {
        IClientFluidTypeExtensions clientFluid = IClientFluidTypeExtensions.of(fluid.getFluid());
        var state = fluid.getFluid().defaultFluidState();
        int tint = fluid.isComponentsPatchEmpty()
                ? clientFluid.getTintColor(state, level, pos)
                : clientFluid.getTintColor(fluid);
        var texture = clientFluid.getStillTexture(state, level, pos);
        var sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
        int spriteColor = SPRITE_AVERAGE_COLORS.computeIfAbsent(sprite, AlchemistCauldronParticleHelper::getAverageSpriteColor);
        return FastColor.ARGB32.multiply(spriteColor, tint);
    }

    private static int getAverageSpriteColor(TextureAtlasSprite sprite) {
        var contents = sprite.contents();
        var image = contents.getOriginalImage();
        long red = 0;
        long green = 0;
        long blue = 0;
        long totalAlpha = 0;
        for (int x = 0; x < contents.width(); x++) {
            for (int y = 0; y < contents.height(); y++) {
                int pixel = image.getPixelRGBA(x, y);
                int alpha = FastColor.ABGR32.alpha(pixel);
                red += (long) FastColor.ABGR32.red(pixel) * alpha;
                green += (long) FastColor.ABGR32.green(pixel) * alpha;
                blue += (long) FastColor.ABGR32.blue(pixel) * alpha;
                totalAlpha += alpha;
            }
        }
        return totalAlpha == 0 ? 0xFFFFFFFF : FastColor.ARGB32.color(
                (int) (red / totalAlpha), (int) (green / totalAlpha), (int) (blue / totalAlpha));
    }

    private static float brighten(int channel) {
        return Mth.clamp(channel * 2.5f, 0, 255) / 255f;
    }

    public interface ITintedBackpackParticle {
        Vector3f issbp$getTint();
        void issbp$setTint(Vector3f tint);
    }
}
