package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.render;

import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IRenderedTankUpgrade;
import net.p3pp3rf1y.sophisticatedcore.util.RegistryHelper;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Optional;

//to be used in net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackDynamicModel.BackpackBakedModel.getQuads
public class AlchemistCauldronRenderInfo extends IRenderedTankUpgrade.TankRenderInfo {
    public static final String ALCHEMIST_CAULDRON = "alchemistCauldron";


    public record FluidStackInfo(FluidStack fluidStack, float ratio){}
    public final FluidStackInfo[] fluidInfos;
    public AlchemistCauldronRenderInfo(FluidStackInfo[] fluidInfos){
        super();
        this.fluidInfos = fluidInfos;
    }

    public AlchemistCauldronRenderInfo(FluidStack[] fluidContents, int capacity) {
        super();
        fluidInfos = new FluidStackInfo[4];
        for (int i = 0; i < fluidContents.length; i++) {
            fluidInfos[i] = new FluidStackInfo(fluidContents[i].copy(), fluidContents[i].getAmount() / (float)capacity);
        }
    }

    //mixin to RenderInfo#isDifferent...
    public boolean isDifferentRenderInfo(IRenderedTankUpgrade.TankRenderInfo another){
        //todo:
        return true;
    }


    @Override
    public @NotNull CompoundTag serialize() {
        CompoundTag ret = new CompoundTag();
        ListTag list = new ListTag();
        Optional<RegistryAccess> registryAccessOptional = RegistryHelper.getRegistryAccess();
        for (FluidStackInfo fluidInfo : fluidInfos) {
            FluidStack stack = fluidInfo.fluidStack;
            float ratio = fluidInfo.ratio;
            CompoundTag fluidInfoTag = new CompoundTag();
            fluidInfoTag.put("fluid", registryAccessOptional.map(stack::saveOptional).orElse(new CompoundTag()));
            fluidInfoTag.putFloat("fillRatio", ratio);
            list.add(fluidInfoTag);
        }
        ret.put(ALCHEMIST_CAULDRON, list);
        return ret;
    }

    //mixin to net.p3pp3rf1y.sophisticatedcore.upgrades.IRenderedTankUpgrade.TankRenderInfo.deserialize
    public static AlchemistCauldronRenderInfo deserialize(CompoundTag tag){
        Optional<RegistryAccess> registryAccessOptional = RegistryHelper.getRegistryAccess();
        if (tag.contains(ALCHEMIST_CAULDRON)){
            var list = tag.getList(ALCHEMIST_CAULDRON, Tag.TAG_COMPOUND);
            FluidStackInfo[] fluidStackInfos = new FluidStackInfo[4];
            Arrays.fill(fluidStackInfos, new FluidStackInfo(FluidStack.EMPTY, 0));
            for (int i = 0; i < list.size(); i++) {
                int finalI = i;
                FluidStack fluidStack = RegistryHelper.getRegistryAccess().map((registryAccess) -> FluidStack.parseOptional(registryAccess, list.getCompound(finalI).getCompound("fluid"))).orElse(FluidStack.EMPTY);
                float ratio = list.getCompound(i).getFloat("fillRatio");
                fluidStackInfos[i] = new FluidStackInfo(fluidStack, ratio);
            }
            return new AlchemistCauldronRenderInfo(fluidStackInfos);
        }
        return null;
    }
}
