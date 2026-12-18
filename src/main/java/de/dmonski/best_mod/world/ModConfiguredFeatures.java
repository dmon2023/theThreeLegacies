package de.dmonski.best_mod.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import de.dmonski.best_mod.Best_mod;

import net.minecraft.world.level.levelgen.feature.Feature;

public class ModConfiguredFeatures {
    public static final ResourceKey<Feature> LEMON_KEY = registerKey("lemon");

    public static ResourceKey<Feature> registerKey(String name) {
        return ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(Best_mod.MOD_ID, name));
    }
}
