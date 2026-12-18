package de.dmonski.best_mod.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import de.dmonski.best_mod.item.ModItems;
import de.dmonski.best_mod.item.SoulDrinkerItem;

public class SouldrinkerAscensionRecipe extends CustomRecipe {

    @Override
    public boolean matches(CraftingInput input, Level world) {
        if (input.width() != 3 || input.height() != 3) {
            return false;
        }

        ItemStack center = input.getItem(1, 1);
        if (!center.is(ModItems.SOULDRINKER) || !SoulDrinkerItem.isReadyToAscend(center)) {
            return false;
        }

        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                if (x == 1 && y == 1) {
                    continue;
                }

                if (!input.getItem(x, y).is(Items.NETHERITE_INGOT)) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack center = input.getItem(1, 1);
        if (!center.is(ModItems.SOULDRINKER) || !SoulDrinkerItem.isReadyToAscend(center)) {
            return ItemStack.EMPTY;
        }

        ItemStack result = center.copyWithCount(1);
        SoulDrinkerItem.ascend(result);
        return result;
    }

    @Override
    public RecipeSerializer<SouldrinkerAscensionRecipe> getSerializer() {
        return ModRecipes.SOULDRINKER_ASCENSION;
    }
}
