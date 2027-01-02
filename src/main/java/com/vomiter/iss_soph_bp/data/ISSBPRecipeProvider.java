package com.vomiter.iss_soph_bp.data;

import com.vomiter.iss_soph_bp.registry.ISSBPItems;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ISSBPRecipeProvider extends RecipeProvider {
    public ISSBPRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    protected void buildRecipes(@NotNull RecipeOutput output) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ISSBPItems.ALCHEMIST_CAULDRON_UPGRADE.get())
                .requires(ModItems.TANK_UPGRADE.get())
                .requires(ItemRegistry.ALCHEMIST_CAULDRON_BLOCK_ITEM.get())
                .unlockedBy("has_tank_upgrade", has(ModItems.TANK_UPGRADE.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ISSBPItems.ALCHEMIST_PUMP_UPGRADE.get())
                .requires(ModItems.ADVANCED_PUMP_UPGRADE.get())
                .requires(ItemRegistry.ARCANE_ESSENCE.get(), 8)
                .unlockedBy("has_advanced_pump_upgrade", has(ModItems.ADVANCED_PUMP_UPGRADE.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ISSBPItems.ALCHEMIST_LOGISTIC_UPGRADE.get())
                .requires(ModItems.ADVANCED_REFILL_UPGRADE.get())
                .requires(ItemRegistry.ARCANE_ESSENCE.get(), 8)
                .unlockedBy("has_advanced_refill_upgrade", has(ModItems.ADVANCED_REFILL_UPGRADE.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ISSBPItems.INSCRIPTION_TABLE_UPGRADE.get())
                .requires(ModItems.CRAFTING_UPGRADE.get())
                .requires(ItemRegistry.INSCRIPTION_TABLE_BLOCK_ITEM.get())
                .unlockedBy("has_advanced_inscription_table", has(ItemRegistry.INSCRIPTION_TABLE_BLOCK_ITEM.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ISSBPItems.ARCANE_ANVIL_UPGRADE.get())
                .requires(ModItems.UPGRADE_BASE.get())
                .requires(ItemRegistry.ACANE_ANVIL_BLOCK_ITEM.get())
                .unlockedBy("has_arcane_anvil", has(ItemRegistry.ACANE_ANVIL_BLOCK_ITEM.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ISSBPItems.SCROLL_FORGE_UPGRADE.get())
                .requires(ModItems.UPGRADE_BASE.get())
                .requires(ItemRegistry.SCROLL_FORGE_BLOCK.get())
                .unlockedBy("has_scroll_forge", has(ItemRegistry.SCROLL_FORGE_BLOCK.get()))
                .save(output);

    }
}
