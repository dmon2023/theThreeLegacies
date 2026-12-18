package de.dmonski.best_mod.item;

import de.dmonski.best_mod.Best_mod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.component.type.UnbreakableComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import com.mojang.serialization.Codec;
import net.minecraft.network.codec.PacketCodecs;

import java.util.function.UnaryOperator;

public class ModItems {

    private static final int LEMONADE_EFFECT_DURATION_TICKS = 3 * 60 * 20;

    public static final ComponentType<Integer> KILLS_COMPONENT = registerComponent("kills", builder -> builder.codec(Codec.INT).packetCodec(PacketCodecs.VAR_INT));
    public static final ComponentType<Integer> ASCENSIONS_COMPONENT = registerComponent("ascensions", builder -> builder.codec(Codec.INT).packetCodec(PacketCodecs.VAR_INT));

    public static final Item SOULDRINKER = registerItem("souldrinker", 
        new SoulDrinkerItem(ToolMaterials.NETHERITE, new Item.Settings()
            .fireproof()
            .maxCount(1)
            .component(DataComponentTypes.UNBREAKABLE, new UnbreakableComponent(true))));

    public static final Item LEMON = registerItem("lemon",
        new Item(new Item.Settings().food(new FoodComponent.Builder()
            .nutrition(2)
            .saturationModifier(0.2f)
            .alwaysEdible()
            .build())));

    public static final Item LEMONADE = registerItem("lemonade",
        new Item(new Item.Settings().maxCount(16).food(new FoodComponent.Builder()
            .nutrition(6)
            .saturationModifier(1.2f)
            .statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, LEMONADE_EFFECT_DURATION_TICKS, 1), 1.0f)
            .statusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, LEMONADE_EFFECT_DURATION_TICKS, 1), 1.0f)
            .statusEffect(new StatusEffectInstance(StatusEffects.SPEED, LEMONADE_EFFECT_DURATION_TICKS, 1), 1.0f)
            .statusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, LEMONADE_EFFECT_DURATION_TICKS, 1), 1.0f)
            .statusEffect(new StatusEffectInstance(StatusEffects.GLOWING, LEMONADE_EFFECT_DURATION_TICKS, 0), 1.0f)
            .alwaysEdible()
            .build())));

    public static final Item DMONSKI = registerItem("dmonski",
        new PocketDemonItem(new Item.Settings().maxCount(1).fireproof()));

    public static final Item LEMON_BOMB = registerItem("lemon_bomb",
        new LemonBombItem(new Item.Settings().maxCount(16)));

    private static <T> ComponentType<T> registerComponent(String name, UnaryOperator<ComponentType.Builder<T>> builderOperator) {
        return Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of("best_mod", name), (builderOperator.apply(ComponentType.builder())).build());
    }

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of("best_mod", name), item);
    }

    public static void registerModItems() {
        Best_mod.LOGGER.info("Registering Mod Items for " + "best_mod");
        
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(content -> {
            content.add(SOULDRINKER);
            content.add(LEMON_BOMB);
        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(content -> {
            content.add(LEMON);
            content.add(LEMONADE);
        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(content -> {
            content.add(DMONSKI);
        });
    }
}
