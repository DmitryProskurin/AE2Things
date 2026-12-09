package io.github.projectet.ae2things.recipe;

import appeng.core.definitions.AEBlocks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public class CrystalGrowthRecipeStatic {

    public static Supplier<ItemStack> FLAWLESS_BUDDING_STACK;
    public static Supplier<ItemStack> FLAWED_BUDDING_STACK;
    public static Supplier<ItemStack> CHIPPED_BUDDING_STACK;
    public static Supplier<ItemStack> DAMAGED_BUDDING_STACK;

    public static Supplier<Item> CHIPPED_BUDDING_ITEM;
    public static Supplier<Item> DAMAGED_BUDDING_ITEM;

    private static final List<RecipeHolder<CrystalGrowthRecipe>> CRYSTAL_GROWTH_RECIPES = new ArrayList<>();

    public static List<RecipeHolder<CrystalGrowthRecipe>> getCrystalGrowthRecipes() {
        return Collections.unmodifiableList(CRYSTAL_GROWTH_RECIPES);
    }

    public static void initServerEvents() {
        NeoForge.EVENT_BUS.addListener(CrystalGrowthRecipeStatic::datapackSync);
    }

    public static void initClientEvents() {
        NeoForge.EVENT_BUS.addListener(CrystalGrowthRecipeStatic::recipesReceived);
        NeoForge.EVENT_BUS.addListener(CrystalGrowthRecipeStatic::clientLogOut);
    }

    public static void recipesReceived(RecipesReceivedEvent event) {
        CRYSTAL_GROWTH_RECIPES.clear();
        CRYSTAL_GROWTH_RECIPES.addAll(event.getRecipeMap().byType(CrystalGrowthRecipe.TYPE));
    }

    public static void clientLogOut(ClientPlayerNetworkEvent.LoggingOut event) {
        CRYSTAL_GROWTH_RECIPES.clear();
    }

    public static void datapackSync(OnDatapackSyncEvent event) {
        event.sendRecipes(CrystalGrowthRecipe.TYPE);
    }

    public static void init() {
        FLAWLESS_BUDDING_STACK = ()->AEBlocks.FLAWLESS_BUDDING_QUARTZ.stack();
        FLAWED_BUDDING_STACK = ()->AEBlocks.FLAWED_BUDDING_QUARTZ.stack();
        CHIPPED_BUDDING_STACK = ()->AEBlocks.CHIPPED_BUDDING_QUARTZ.stack();
        DAMAGED_BUDDING_STACK = ()->AEBlocks.DAMAGED_BUDDING_QUARTZ.stack();

        CHIPPED_BUDDING_ITEM = ()->AEBlocks.CHIPPED_BUDDING_QUARTZ.asItem();
        DAMAGED_BUDDING_ITEM = ()->AEBlocks.DAMAGED_BUDDING_QUARTZ.asItem();
    }

    public static CrystalGrowthRecipe getRecipeFromStack(Level level, ItemStack item) {
        if (level instanceof ServerLevel serverLevel) {
            final var result = serverLevel.recipeAccess()
                .getRecipeFor(CrystalGrowthRecipe.TYPE, new SingleRecipeInput(item), level);
            return result.map(RecipeHolder::value).orElse(null);
        }

        var recipes = CrystalGrowthRecipeStatic.getCrystalGrowthRecipes();
        for (var recipeHolder : recipes) {
            for (Ingredient ingredient : recipeHolder.value().getIngredients()) {
                if (ingredient.test(item)) {
                    return recipeHolder.value();
                }
            }
        }
        return null;
    }
}
