package de.dmonski.best_mod.entity;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import de.dmonski.best_mod.Best_mod;

public class ModEntities {
    public static final EntityType<LemonBombEntity> LEMON_BOMB = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(Best_mod.MOD_ID, "lemon_bomb"),
            EntityType.Builder.<LemonBombEntity>of(LemonBombEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Best_mod.MOD_ID, "lemon_bomb")))
    );

    public static void registerModEntities() {
        Best_mod.LOGGER.info("Registering Mod Entities for " + Best_mod.MOD_ID);
    }
}
