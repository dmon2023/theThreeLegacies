package de.dmonski.best_mod.entity;

import de.dmonski.best_mod.Best_mod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<LemonBombEntity> LEMON_BOMB = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(Best_mod.MOD_ID, "lemon_bomb"),
            EntityType.Builder.<LemonBombEntity>create(LemonBombEntity::new, SpawnGroup.MISC)
                    .dimensions(0.25f, 0.25f)
                    .build()
    );

    public static void registerModEntities() {
        Best_mod.LOGGER.info("Registering Mod Entities for " + Best_mod.MOD_ID);
    }
}
