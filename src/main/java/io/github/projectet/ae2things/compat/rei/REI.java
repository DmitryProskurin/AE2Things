package io.github.projectet.ae2things.compat.rei;

import appeng.core.AppEng;
import io.github.projectet.ae2things.AE2Things;
import io.github.projectet.ae2things.definitions.AE2TBlocks;
import io.github.projectet.ae2things.definitions.AE2TRecipeTypes;
import io.github.projectet.ae2things.gui.advancedInscriber.AdvancedInscriberRootPanel;
import io.github.projectet.ae2things.recipe.CrystalGrowthRecipe;

import io.github.projectet.ae2things.recipe.CrystalGrowthRecipeStatic;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.ButtonArea;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.screen.ScreenRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.forge.REIPluginClient;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

@REIPluginClient
public class REI implements REIClientPlugin {

    CategoryIdentifier<?> ID = CategoryIdentifier.of(AppEng.makeId("ae2.inscriber"));
    public static final CategoryIdentifier<CrystalGrowthRecipeDisplay> CRYSTAL_GROWTH = CategoryIdentifier.of(AE2Things.id(AE2TRecipeTypes.CRYSTAL_GROWTH_RECIPE_ID));

    @Override
    public void registerScreens(ScreenRegistry registry) {
        registry.registerContainerClickArea(
                new Rectangle(82, 39, 26, 16),
                AdvancedInscriberRootPanel.class,
                ID);
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        for (RecipeHolder<CrystalGrowthRecipe> holder : CrystalGrowthRecipeStatic.getCrystalGrowthRecipes()) {
            registry.add(new CrystalGrowthRecipeDisplay(holder));
        }
    }

    @Override
    public void registerCategories(CategoryRegistry registry) {
        ItemStack inscriber = new ItemStack(AE2TBlocks.ADVANCED_INSCRIBER);
        registry.addWorkstations(ID, EntryStacks.of(inscriber));
        registry.setPlusButtonArea(ID, ButtonArea.defaultArea());

        registry.add(new CrystalGrowthRecipeCategory());
        registry.addWorkstations(CRYSTAL_GROWTH, EntryStacks.of(AE2TBlocks.CRYSTAL_GROWTH));
    }
}
