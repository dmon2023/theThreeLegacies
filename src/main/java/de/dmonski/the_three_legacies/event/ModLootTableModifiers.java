package de.dmonski.the_three_legacies.event;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.UniformGenerator;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import de.dmonski.the_three_legacies.item.ModItems;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;

import java.util.Set;

public class ModLootTableModifiers {
    private static final Identifier OAK_LEAVES_LOOT_TABLE_ID = Identifier.fromNamespaceAndPath("minecraft", "blocks/oak_leaves");

    private static final Set<Identifier> VILLAGE_LOOT_TABLES = Set.of(
            Identifier.fromNamespaceAndPath("minecraft", "chests/village/village_plains_house"),
            Identifier.fromNamespaceAndPath("minecraft", "chests/village/village_desert_house"),
            Identifier.fromNamespaceAndPath("minecraft", "chests/village/village_savanna_house"),
            Identifier.fromNamespaceAndPath("minecraft", "chests/village/village_snowy_house"),
            Identifier.fromNamespaceAndPath("minecraft", "chests/village/village_taiga_house"),
            Identifier.fromNamespaceAndPath("minecraft", "chests/village/village_fletcher"),
            Identifier.fromNamespaceAndPath("minecraft", "chests/village/village_butcher")
    );

    public static void modifyLootTables() {
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (OAK_LEAVES_LOOT_TABLE_ID.equals(key.identifier())) {
                LootPool.Builder poolBuilder = LootPool.lootPool()
                        .setRolls(Holder.direct(new ConstantValue(1)))
                        .when(LootItemRandomChanceCondition.randomChance(0.05f)) // 5% Chance
                        .add(LootItem.lootTableItem(ModItems.LEMON));

                tableBuilder.withPool(poolBuilder);
            }

            if (VILLAGE_LOOT_TABLES.contains(key.identifier())) {
                LootPool.Builder poolBuilder = LootPool.lootPool()
                        .setRolls(Holder.direct(new ConstantValue(1)))
                        .when(LootItemRandomChanceCondition.randomChance(0.35f)) // 35% Chance in Dörfern
                        .add(LootItem.lootTableItem(ModItems.LEMON)
                                .apply(SetItemCountFunction.setCount(Holder.direct(new UniformGenerator(Holder.direct(new ConstantValue(1)), Holder.direct(new ConstantValue(3)))))));

                tableBuilder.withPool(poolBuilder);
            }
        });
    }
}
