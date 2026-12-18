package de.dmonski.best_mod.recipe;

import de.dmonski.best_mod.item.ModItems;
import de.dmonski.best_mod.item.SoulDrinkerItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.World;

public class SouldrinkerAscensionRecipe extends SpecialCraftingRecipe {
    public SouldrinkerAscensionRecipe(CraftingRecipeCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingRecipeInput input, World world) {
        if (input.getWidth() != 3 || input.getHeight() != 3) {
            return false;
        }

        ItemStack center = input.getStackInSlot(1, 1);
        if (!center.isOf(ModItems.SOULDRINKER) || !SoulDrinkerItem.isReadyToAscend(center)) {
            return false;
        }

        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                if (x == 1 && y == 1) {
                    continue;
                }

                if (!input.getStackInSlot(x, y).isOf(Items.NETHERITE_INGOT)) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public ItemStack craft(CraftingRecipeInput input, RegistryWrapper.WrapperLookup registries) {
        ItemStack center = input.getStackInSlot(1, 1);
        if (!center.isOf(ModItems.SOULDRINKER) || !SoulDrinkerItem.isReadyToAscend(center)) {
            return ItemStack.EMPTY;
        }

        ItemStack result = center.copyWithCount(1);
        SoulDrinkerItem.ascend(result);
        return result;
    }

    @Override
    public boolean fits(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public ItemStack getResult(RegistryWrapper.WrapperLookup registries) {
        return new ItemStack(ModItems.SOULDRINKER);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.SOULDRINKER_ASCENSION;
    }
}
