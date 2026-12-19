package de.dmonski.best_mod;

import de.dmonski.best_mod.block.ModBlocks;
import de.dmonski.best_mod.event.AttackHandler;
import de.dmonski.best_mod.event.DmonskiSummonHandler;
import de.dmonski.best_mod.event.ModLootTableModifiers;
import de.dmonski.best_mod.entity.ModEntities;
import de.dmonski.best_mod.item.ModItems;
import de.dmonski.best_mod.recipe.ModRecipes;
import de.dmonski.best_mod.world.gen.ModWorldGeneration;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Best_mod implements ModInitializer {
    public static final String MOD_ID = "best_mod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModBlocks.registerModBlocks();
        ModItems.registerModItems();
        ModEntities.registerModEntities();
        ModRecipes.registerRecipes();
        de.dmonski.best_mod.entity.Legend.register();
        AttackHandler.register();
        de.dmonski.best_mod.item.DamnedArmor.register();
        DmonskiSummonHandler.register();
        ModLootTableModifiers.modifyLootTables();

        // ModWorldGeneration.generateModWorldGen();

        LOGGER.info("Seelentrinker Mod initialisiert!");
    }
}
