package de.dmonski.best_mod.block;

import de.dmonski.best_mod.Best_mod;
import de.dmonski.best_mod.world.ModConfiguredFeatures;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.*;
import net.minecraft.block.cauldron.CauldronBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.Optional;

public class ModBlocks {

    public static final Block LEMON_LOG = registerBlock("lemon_log",
            new PillarBlock(AbstractBlock.Settings.copy(Blocks.OAK_LOG)));

    public static final Block LEMON_LEAVES = registerBlock("lemon_leaves",
            new LeavesBlock(AbstractBlock.Settings.copy(Blocks.OAK_LEAVES)));

    public static final Block LEMON_SAPLING = registerBlock("lemon_sapling",
            new SaplingBlock(new SaplingGenerator("lemon", 
                    Optional.empty(), 
                    Optional.of(ModConfiguredFeatures.LEMON_KEY), 
                    Optional.empty()), 
                    AbstractBlock.Settings.copy(Blocks.OAK_SAPLING)));

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK, Identifier.of(Best_mod.MOD_ID, name), block);
    }

    private static void registerBlockItem(String name, Block block) {
        Registry.register(Registries.ITEM, Identifier.of(Best_mod.MOD_ID, name),
                new BlockItem(block, new Item.Settings()));
    }

    public static void registerModBlocks() {
        Best_mod.LOGGER.info("Registering Mod Blocks for " + Best_mod.MOD_ID);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(content -> {
            content.add(LEMON_LOG);
            content.add(LEMON_LEAVES);
            content.add(LEMON_SAPLING);
        });
    }
}
