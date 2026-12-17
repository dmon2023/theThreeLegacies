package de.dmonski.best_mod;

import de.dmonski.best_mod.event.AttackHandler;
import de.dmonski.best_mod.event.DmonskiSummonHandler;
import de.dmonski.best_mod.item.ModItems;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Best_mod implements ModInitializer {
    public static final String MOD_ID = "best_mod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.registerModItems();
        AttackHandler.register();
        DmonskiSummonHandler.register();
        
        LOGGER.info("Seelentrinker Mod initialisiert!");
    }
}
