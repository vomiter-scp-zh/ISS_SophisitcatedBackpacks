package com.vomiter.iss_soph_bp.registry;

import com.mojang.serialization.Codec;
import com.vomiter.iss_soph_bp.ISSBackpacks;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class ISSBPDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ISSBackpacks.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<SimpleFluidContent>>> ALCHEMIST_TANKS =
            COMPONENTS.registerComponentType("alchemist_cauldron_fluids", builder -> builder
                    .persistent(SimpleFluidContent.CODEC.listOf())
                    .networkSynchronized(SimpleFluidContent.STREAM_CODEC.apply(ByteBufCodecs.list(4))));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ALCHEMIST_COOK_TIME =
            COMPONENTS.registerComponentType("alchemist_cauldron_cook_time", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> INTERACT_WITH_BACKPACK_ITEM_INVENTORY =
            COMPONENTS.registerComponentType("interact_with_backpack_item_inventory", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> SCROLL_FORGE_SELECT =
            COMPONENTS.registerComponentType("scroll_forge_select", builder -> builder
                    .persistent(ResourceLocation.CODEC)
                    .networkSynchronized(ResourceLocation.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> SCROLL_FORGE_ERROR =
            COMPONENTS.registerComponentType("scroll_forge_error", builder -> builder
                    .persistent(Codec.STRING)
                    .networkSynchronized(ByteBufCodecs.stringUtf8(64)));

}
