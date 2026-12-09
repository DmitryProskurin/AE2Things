package io.github.projectet.ae2things.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.projectet.ae2things.definitions.AE2TRecipeSerializer;
import io.github.projectet.ae2things.definitions.AE2TRecipeTypes;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class CrystalGrowthRecipe implements Recipe<SingleRecipeInput> {

    public final static RecipeType<CrystalGrowthRecipe> TYPE = AE2TRecipeTypes.CRYSTAL_GROWTH_RECIPE;

    public static final MapCodec<CrystalGrowthRecipe> CODEC = RecordCodecBuilder.mapCodec(
        builder -> builder
            .group(
                    Ingredient.CODEC.fieldOf("ingredients").forGetter(CrystalGrowthRecipe::getIngredient),
                    ItemStackTemplate.CODEC.fieldOf("result").forGetter(CrystalGrowthRecipe::getResultItem))
            .apply(builder, CrystalGrowthRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CrystalGrowthRecipe> STREAM_CODEC = StreamCodec.composite(
        Ingredient.CONTENTS_STREAM_CODEC,
        CrystalGrowthRecipe::getIngredient,
        ItemStackTemplate.STREAM_CODEC,
        CrystalGrowthRecipe::getResultItem,
        CrystalGrowthRecipe::new);

    private final ItemStackTemplate outputIngredient;
    private final Ingredient inputIngredient;

    public CrystalGrowthRecipe(Ingredient inputIngredient, ItemStackTemplate outputIngredient) {
        this.inputIngredient = inputIngredient;
        this.outputIngredient = outputIngredient;
    }

    public Ingredient getIngredient() {
        return inputIngredient;
    }

    public ItemStackTemplate getResultItem() {
        return outputIngredient;
    }

    public boolean isFromFlawlessOrFlawed(ItemStack testStack) {
        return isFromFlawless(testStack) || isFromFlawed(testStack);
    }

    public boolean isFromFlawless(ItemStack testStack) {
        return testInternal(testStack, CrystalGrowthRecipeStatic.FLAWLESS_BUDDING_STACK.get());
    }

    public boolean isFromFlawed(ItemStack testStack) {
        return testInternal(testStack, CrystalGrowthRecipeStatic.FLAWED_BUDDING_STACK.get());
    }

    public boolean isFromChipped(ItemStack testStack) {
        return testInternal(testStack, CrystalGrowthRecipeStatic.CHIPPED_BUDDING_STACK.get());
    }

    public boolean isFromDamaged(ItemStack testStack) {
        return testInternal(testStack, CrystalGrowthRecipeStatic.DAMAGED_BUDDING_STACK.get());
    }

    public boolean isFromFlawlessOrFlawed() {
        return inputIngredient.test(CrystalGrowthRecipeStatic.FLAWLESS_BUDDING_STACK.get()) || inputIngredient.test(CrystalGrowthRecipeStatic.FLAWED_BUDDING_STACK.get());
    }

    public boolean isFromChipped() {
        return inputIngredient.test(CrystalGrowthRecipeStatic.CHIPPED_BUDDING_STACK.get());
    }

    public boolean isFromDamaged() {
        return inputIngredient.test(CrystalGrowthRecipeStatic.DAMAGED_BUDDING_STACK.get());
    }

    private boolean testInternal(ItemStack testStack, ItemStack requiredStack) {
        return inputIngredient.test(testStack) && inputIngredient.test(requiredStack);
    }

    public Item nextStage(ItemStack item) {
        if(isFromFlawless(item))
            return Items.AIR;
        else if(isFromFlawed(item))
            return CrystalGrowthRecipeStatic.CHIPPED_BUDDING_ITEM.get();
        else if(isFromChipped(item))
            return CrystalGrowthRecipeStatic.DAMAGED_BUDDING_ITEM.get();;
        return Items.AIR;
    }

    @Override
    public boolean matches(SingleRecipeInput recipeInput, Level level) {
        return !recipeInput.isEmpty() && this.inputIngredient.test(recipeInput.getItem(0));
    }

    @Override
    public ItemStack assemble(SingleRecipeInput recipeInput) {
        return outputIngredient.create();
    }

    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.add(this.inputIngredient);
        return ingredients;
    }

    @Override
    public RecipeSerializer<CrystalGrowthRecipe> getSerializer() {
        return AE2TRecipeSerializer.CRYSTAL_GROWTH_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<CrystalGrowthRecipe> getType() {
        return TYPE;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }
}
