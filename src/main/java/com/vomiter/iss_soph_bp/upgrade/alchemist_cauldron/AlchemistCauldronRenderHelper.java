package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.fluids.FluidStack;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

public class AlchemistCauldronRenderHelper {
    public static Map<String, Object> modelParts = new HashMap<>();
    public static Method getTankFluidFromModelMethod;

    @SuppressWarnings("unchecked")
    public static List<BakedQuad> getTankFluidFromModel(
             String fluidKey,
             FluidStack fluidStack,
             float ratio)
            throws InvocationTargetException, IllegalAccessException {

        initiate();
        Object fluidPart = modelParts.get(fluidKey);
        boolean isLeft = Objects.equals(fluidKey, "LEFT_TANK_FLUID");
        boolean isRight= Objects.equals(fluidKey, "RIGHT_TANK_FLUID");
        if (!isRight && !isLeft) return List.of();

        return (List<BakedQuad>) getTankFluidFromModelMethod.invoke(
                null,
                Minecraft.getInstance().level.random,
                ModelData.EMPTY,
                RenderType.TRANSLUCENT,
                fluidPart,
                fluidStack,
                ratio,
                isLeft
        );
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
    }
}
