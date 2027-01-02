package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.render;

import com.mojang.math.Transformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.QuadTransformers;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackDynamicModel;
import org.joml.Vector3f;

import java.lang.reflect.Method;
import java.util.*;

public class AlchemistCauldronRenderHelper {
    public static Map<String, Object> modelParts = new HashMap<>();
    public static Method getTankFluidFromModelMethod;

    public static List<BakedQuad> getFluidsFromModel(
            BackpackDynamicModel.BackpackBakedModel model,
            String fluidKey,
            AlchemistCauldronRenderInfo renderInfo
            ){
        MinMaxY previousY = null;
        MinMaxY currentY = null;
        var ret = new ArrayList<BakedQuad>();
        for (AlchemistCauldronRenderInfo.FluidStackInfo fluidInfo : renderInfo.fluidInfos) {
            var current = getSingleFluidFromModel(model, fluidKey, fluidInfo.fluidStack(), fluidInfo.ratio());
            currentY = getMinMaxY(current);
            if (previousY != null){
                float offsetY = previousY.max - currentY.min;
                var transform = new Transformation(
                        new Vector3f(0, offsetY, 0),
                        null, null, null
                );
                current = QuadTransformers.applying(transform)
                        .process(current);
            }
            if (!current.isEmpty()) previousY = getMinMaxY(current);
            ret.addAll(current);
        }
        return ret;
    }

    @SuppressWarnings("unchecked")
    public static List<BakedQuad> getSingleFluidFromModel(
             BackpackDynamicModel.BackpackBakedModel model,
             String fluidKey,
             FluidStack fluidStack,
             float ratio) {

        initiate();
        try{
            Object fluidPart = modelParts.get(fluidKey);
            boolean isLeft = Objects.equals(fluidKey, "LEFT_TANK_FLUID");
            boolean isRight= Objects.equals(fluidKey, "RIGHT_TANK_FLUID");
            if (!isRight && !isLeft) return List.of();

            return (List<BakedQuad>) getTankFluidFromModelMethod.invoke(
                    model,
                    null,
                    Minecraft.getInstance().level.random,
                    ModelData.EMPTY,
                    RenderType.TRANSLUCENT,
                    fluidPart,
                    fluidStack,
                    ratio,
                    isLeft
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void initiate() {
        if (getTankFluidFromModelMethod != null) return;

        Class<?> dynamicBackpackModelClass;
        Class<?> dynamicBackpackModelPart;

        try {
            dynamicBackpackModelClass = Class.forName(
                    "net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackDynamicModel$BackpackBakedModel"
            );
            dynamicBackpackModelPart = Class.forName(
                    "net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackDynamicModel$ModelPart"
            );

        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
        //private List<BakedQuad> getTankFluidFromModel(
        // @Nullable BlockState state,
        // RandomSource rand,
        // ModelData extraData,
        // @Nullable RenderType renderType,
        // ModelPart fluidPart,
        // FluidStack fluidStack,
        // float ratio,
        // boolean isLeft)
        getTankFluidFromModelMethod = Arrays.stream(dynamicBackpackModelClass.getDeclaredMethods()).filter(method -> method.getName().equals("getTankFluidFromModel")).findFirst().get();
        getTankFluidFromModelMethod.setAccessible(true);
    }

    record MinMaxY(float min, float max){}
    static MinMaxY getMinMaxY(List<BakedQuad> quads) {
        float maxY = -Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        for (BakedQuad quad : quads) {
            int[] vertices = quad.getVertices();
            for (int i = 0; i < vertices.length; i += IQuadTransformer.STRIDE) {
                float y = Float.intBitsToFloat(
                        vertices[i + IQuadTransformer.POSITION + 1]
                );
                maxY = Math.max(maxY, y);
                minY = Math.min(minY, y);
            }
        }
        return new MinMaxY(minY, maxY);
    }
}
