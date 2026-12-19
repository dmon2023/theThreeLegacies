package de.dmonski.the_three_legacies.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import de.dmonski.the_three_legacies.item.Bonecrusher;
import de.dmonski.the_three_legacies.item.ModItems;
import de.dmonski.the_three_legacies.item.BloodDrinkerItem;
import de.dmonski.the_three_legacies.item.SoulDrinkerItem;

public class SouldrinkerAscensionRecipe extends CustomRecipe {

    private static boolean ready(ItemStack stack) {
        return (stack.is(ModItems.BONECRUSHER) && Bonecrusher.kills(stack) >= 100)
                || (stack.is(ModItems.SOULDRINKER) && SoulDrinkerItem.isReadyToAscend(stack))
                || (stack.is(ModItems.BLOODDRINKER) && BloodDrinkerItem.ready(stack));
    }

    @Override
    public boolean matches(CraftingInput input, Level world) {
        if (input.width() != 3 || input.height() != 3) {
            return false;
        }

        ItemStack center = input.getItem(1, 1);
        if (!ready(center)) {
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
        if (!ready(center)) {
            return ItemStack.EMPTY;
        }

        ItemStack result = center.copyWithCount(1);
        if (result.is(ModItems.BONECRUSHER)) {
            Bonecrusher.ascend(result);
        } else if (result.is(ModItems.BLOODDRINKER)) {
            BloodDrinkerItem.consecrate(result);
        } else {
            SoulDrinkerItem.ascend(result);
        }
        return result;
    }

    @Override
    public RecipeSerializer<SouldrinkerAscensionRecipe> getSerializer() {
        return ModRecipes.SOULDRINKER_ASCENSION;
    }
}
