package de.dmonski.best_mod.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeSerializer;
import de.dmonski.best_mod.Best_mod;

public class ModRecipes {
    public static final RecipeSerializer<SouldrinkerAscensionRecipe> SOULDRINKER_ASCENSION = Registry.register(
        BuiltInRegistries.RECIPE_SERIALIZER,
        Identifier.fromNamespaceAndPath(Best_mod.MOD_ID, "souldrinker_ascension"),
        new RecipeSerializer<>(MapCodec.unit(SouldrinkerAscensionRecipe::new), StreamCodec.unit(new SouldrinkerAscensionRecipe()))
    );

    public static void registerRecipes() {
        Best_mod.LOGGER.info("Registering Mod Recipes for best_mod");
    }
}
