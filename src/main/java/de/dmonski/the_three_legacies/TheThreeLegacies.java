package de.dmonski.the_three_legacies;

import de.dmonski.the_three_legacies.block.ModBlocks;
import de.dmonski.the_three_legacies.event.AttackHandler;
import de.dmonski.the_three_legacies.event.DmonskiSummonHandler;
import de.dmonski.the_three_legacies.entity.ModEntities;
import de.dmonski.the_three_legacies.item.ModItems;
import de.dmonski.the_three_legacies.recipe.ModRecipes;
import de.dmonski.the_three_legacies.world.gen.ModWorldGeneration;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TheThreeLegacies implements ModInitializer {
    public static final String MOD_ID = "the_three_legacies";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModBlocks.registerModBlocks();
        ModItems.registerModItems();
        ModEntities.registerModEntities();
        ModRecipes.registerRecipes();
        de.dmonski.the_three_legacies.entity.Legend.register();
        de.dmonski.the_three_legacies.entity.ThroneFinale.register();
        AttackHandler.register();
        de.dmonski.the_three_legacies.item.DamnedArmor.register();
        DmonskiSummonHandler.register();
        de.dmonski.the_three_legacies.entity.Campaign.register();

        // ModWorldGeneration.generateModWorldGen();

        LOGGER.info("Die drei Vermächtnisse initialisiert!");
    }
}
