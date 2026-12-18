package de.dmonski.best_mod.event;

import de.dmonski.best_mod.item.ModItems;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.provider.number.UniformLootNumberProvider;
import net.minecraft.util.Identifier;

import java.util.Set;

public class ModLootTableModifiers {
    private static final Identifier OAK_LEAVES_LOOT_TABLE_ID = Identifier.of("minecraft", "blocks/oak_leaves");

    private static final Set<Identifier> VILLAGE_LOOT_TABLES = Set.of(
            Identifier.of("minecraft", "chests/village/village_plains_house"),
            Identifier.of("minecraft", "chests/village/village_desert_house"),
            Identifier.of("minecraft", "chests/village/village_savanna_house"),
            Identifier.of("minecraft", "chests/village/village_snowy_house"),
            Identifier.of("minecraft", "chests/village/village_taiga_house"),
            Identifier.of("minecraft", "chests/village/village_fletcher"),
            Identifier.of("minecraft", "chests/village/village_butcher")
    );

    public static void modifyLootTables() {
        LootTableEvents.MODIFY.register((key, tableBuilder, source) -> {
            if (OAK_LEAVES_LOOT_TABLE_ID.equals(key.getValue())) {
                LootPool.Builder poolBuilder = LootPool.builder()
                        .rolls(ConstantLootNumberProvider.create(1))
                        .conditionally(RandomChanceLootCondition.builder(0.05f)) // 5% Chance
                        .with(ItemEntry.builder(ModItems.LEMON));

                tableBuilder.pool(poolBuilder);
            }

            if (VILLAGE_LOOT_TABLES.contains(key.getValue())) {
                LootPool.Builder poolBuilder = LootPool.builder()
                        .rolls(ConstantLootNumberProvider.create(1))
                        .conditionally(RandomChanceLootCondition.builder(0.35f)) // 35% Chance in Dörfern
                        .with(ItemEntry.builder(ModItems.LEMON)
                                .apply(net.minecraft.loot.function.SetCountLootFunction.builder(UniformLootNumberProvider.create(1.0f, 3.0f))));

                tableBuilder.pool(poolBuilder);
            }
        });
    }
}
