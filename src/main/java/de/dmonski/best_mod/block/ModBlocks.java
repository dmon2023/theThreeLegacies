package de.dmonski.best_mod.block;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import de.dmonski.best_mod.Best_mod;
import de.dmonski.best_mod.world.ModConfiguredFeatures;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import net.minecraft.util.random.WeightedList;

public class ModBlocks {

    public static final Block LEMON_LOG = registerBlock("lemon_log",
            new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG).setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Best_mod.MOD_ID, "lemon_log")))));

    public static final Block LEMON_LEAVES = registerBlock("lemon_leaves",
            new TintedParticleLeavesBlock(0.01f, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Best_mod.MOD_ID, "lemon_leaves")))));

    public static final Block LEMON_SAPLING = registerBlock("lemon_sapling",
            new SaplingBlock(new TreeGrower(WeightedList.of(ModConfiguredFeatures.LEMON_KEY), WeightedList.of(), WeightedList.of(), ModConfiguredFeatures.LEMON_KEY),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING).setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Best_mod.MOD_ID, "lemon_sapling")))) {});

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath(Best_mod.MOD_ID, name), block);
    }

    private static void registerBlockItem(String name, Block block) {
        Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(Best_mod.MOD_ID, name),
                new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Best_mod.MOD_ID, name)))));
    }

    public static void registerModBlocks() {
        Best_mod.LOGGER.info("Registering Mod Blocks for " + Best_mod.MOD_ID);

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(content -> {
            content.accept(LEMON_LOG);
            content.accept(LEMON_LEAVES);
            content.accept(LEMON_SAPLING);
        });
    }
}
