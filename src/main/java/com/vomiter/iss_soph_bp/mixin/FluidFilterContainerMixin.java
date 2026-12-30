package com.vomiter.iss_soph_bp.mixin;

import io.redspace.ironsspellbooks.fluids.PotionFluid;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.FillAlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.registries.RecipeRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.FluidFilterContainer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;
import java.util.Optional;

@Mixin(FluidFilterContainer.class)
public abstract class FluidFilterContainerMixin {
    @Shadow
    @Final
    private Player player;

    @Shadow
    public abstract void setFluid(int index, FluidStack fluid);

    @Inject(method = "slotClick", remap = false, at = @At("RETURN"), cancellable = true)
    private void issbp$slotClick(int index, CallbackInfoReturnable<Boolean> cir){
        if (!cir.getReturnValue()){
            ItemStack carried = this.player.containerMenu.getCarried();
            if (carried.isEmpty()) return;
            RecipeManager recipeManager = player.level().getRecipeManager();
            SingleRecipeInput fillRecipeInput = new SingleRecipeInput(carried.copyWithCount(1));
            Optional<FillAlchemistCauldronRecipe> fillRecipe = recipeManager.getRecipeFor(RecipeRegistry.ALCHEMIST_CAULDRON_FILL_TYPE.get(), fillRecipeInput, player.level()).map(RecipeHolder::value);
            if (fillRecipe.isEmpty() && carried.has(DataComponents.POTION_CONTENTS)){
                FluidStack fluid;
                if (Objects.requireNonNull(carried.get(DataComponents.POTION_CONTENTS)).is(Potions.WATER)) {
                    fluid = new FluidStack(Fluids.WATER, 250);
                } else {
                    fluid = PotionFluid.from(carried);
                }
                if (!fluid.isEmpty()){
                    setFluid(index, fluid);
                    cir.setReturnValue(true);
                }
            }

            if (fillRecipe.isPresent()){
                setFluid(index, fillRecipe.get().result());
                cir.setReturnValue(true);
            }
        }
    }
}
