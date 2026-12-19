package de.dmonski.best_mod.entity;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.fabricmc.fabric.api.biome.v1.*;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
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

    private static final Identifier STONE = Identifier.fromNamespaceAndPath(Best_mod.MOD_ID, "stone_golem");
    public static final EntityType<net.minecraft.world.entity.animal.golem.IronGolem> STONE_GOLEM =
            Registry.register(BuiltInRegistries.ENTITY_TYPE, STONE,
                    EntityType.Builder.<net.minecraft.world.entity.animal.golem.IronGolem>of(
                            net.minecraft.world.entity.animal.golem.IronGolem::new, MobCategory.CREATURE)
                            .sized(1.4f, 2.7f).build(ResourceKey.create(Registries.ENTITY_TYPE, STONE)));

    private static final Identifier ID = Identifier.fromNamespaceAndPath(Best_mod.MOD_ID, "scheinriese");
    public static final EntityType<Scheinriese> SCHEINRIESE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, ID,
            EntityType.Builder.<Scheinriese>of(Scheinriese::new, MobCategory.CREATURE)
                    .sized(0.6f, 1.95f).clientTrackingRange(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, ID)));
    private static final Identifier CALL = Identifier.fromNamespaceAndPath(Best_mod.MOD_ID, "tur_tur");
    public static final net.minecraft.sounds.SoundEvent TUR_TUR = Registry.register(
            BuiltInRegistries.SOUND_EVENT, CALL, net.minecraft.sounds.SoundEvent.createVariableRangeEvent(CALL));

    public static void registerModEntities() {
        FabricDefaultAttributeRegistry.register(STONE_GOLEM,net.minecraft.world.entity.animal.golem.IronGolem.createAttributes());
        FabricDefaultAttributeRegistry.register(SCHEINRIESE, Villager.createAttributes());
        Scheinriese.registerUniqueness();
        SpawnPlacements.register(SCHEINRIESE, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, reason, pos, random) ->
                        random.nextInt(12) == 0 && level.canSeeSky(pos)
                        && level.getBlockState(pos.below()).is(Blocks.SAND)
                        && !Scheinriese.exists(level.getLevel()));
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(Biomes.DESERT),
                MobCategory.CREATURE, SCHEINRIESE, 1, 1, 1);
        Best_mod.LOGGER.info("Registering Mod Entities for " + Best_mod.MOD_ID);
    }
}

