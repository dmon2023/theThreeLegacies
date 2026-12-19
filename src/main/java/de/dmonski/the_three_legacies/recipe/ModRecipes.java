package de.dmonski.the_three_legacies.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeSerializer;
import de.dmonski.the_three_legacies.TheThreeLegacies;

public class ModRecipes {
    public static final RecipeSerializer<SouldrinkerAscensionRecipe> SOULDRINKER_ASCENSION = Registry.register(
        BuiltInRegistries.RECIPE_SERIALIZER,
        Identifier.fromNamespaceAndPath(TheThreeLegacies.MOD_ID, "souldrinker_ascension"),
        new RecipeSerializer<>(MapCodec.unit(SouldrinkerAscensionRecipe::new), StreamCodec.unit(new SouldrinkerAscensionRecipe()))
    );

    public static void registerRecipes() {
        TheThreeLegacies.LOGGER.info("Registering Mod Recipes for the_three_legacies");
    }
}
