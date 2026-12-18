package de.dmonski.best_mod.recipe;

import de.dmonski.best_mod.Best_mod;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialRecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModRecipes {
    public static final RecipeSerializer<SouldrinkerAscensionRecipe> SOULDRINKER_ASCENSION = Registry.register(
        Registries.RECIPE_SERIALIZER,
        Identifier.of(Best_mod.MOD_ID, "souldrinker_ascension"),
        new SpecialRecipeSerializer<>(SouldrinkerAscensionRecipe::new)
    );

    public static void registerRecipes() {
        Best_mod.LOGGER.info("Registering Mod Recipes for best_mod");
    }
}
