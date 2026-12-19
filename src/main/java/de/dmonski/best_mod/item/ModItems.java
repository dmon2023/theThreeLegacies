package de.dmonski.best_mod.item;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import de.dmonski.best_mod.Best_mod;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import com.mojang.serialization.Codec;

import java.util.function.UnaryOperator;
import net.minecraft.world.item.equipment.ArmorType;

public class ModItems {

    static final int LEMONADE_EFFECT_DURATION_TICKS = 3 * 60 * 20;

    public static final DataComponentType<Integer> KILLS_COMPONENT = registerComponent("kills", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DataComponentType<Integer> ASCENSIONS_COMPONENT = registerComponent("ascensions", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final Item SOULDRINKER = registerItem("souldrinker",
        new SoulDrinkerItem(ToolMaterial.NETHERITE, properties("souldrinker")
            .fireResistant()
            .stacksTo(1)));

    public static final DataComponentType<Integer> DESTINATION = registerComponent("destination",
            b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final Item COMPASS = registerItem("damned_compass", new DamnedCompass(properties("damned_compass")));
    public static final Item TABLET = registerItem("prophecy", new net.minecraft.world.item.WrittenBookItem(
            properties("prophecy").stacksTo(1).fireResistant().component(
                    net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT, DamnedCompass.prophecy())));

    public static final Item BONECRUSHER = registerItem("bonecrusher", new Bonecrusher(properties("bonecrusher")));
    public static final Item LEMON_NUKE = registerItem("lemon_nuke", new LemonBombItem(properties("lemon_nuke").stacksTo(4)));

    public static final Item BLOODDRINKER = registerItem("blooddrinker",
        new BloodDrinkerItem(properties("blooddrinker")));

    public static final DataComponentType<Long> RESCUE_TIME = registerComponent("rescue_time", b -> b.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));
    public static final Item CROWN = armor("crown", ArmorType.HELMET);
    public static final Item PLATE = armor("chestplate", ArmorType.CHESTPLATE);
    public static final Item GREAVES = armor("leggings", ArmorType.LEGGINGS);
    public static final Item BOOTS = armor("boots", ArmorType.BOOTS);

    private static Item armor(String piece, ArmorType type) {
        String name = "damned_" + piece;
        return registerItem(name, new DamnedArmor(properties(name), type));
    }

    public static final Item LEMON = registerItem("lemon",
        new Item(properties("lemon").food(new FoodProperties.Builder()
            .nutrition(2)
            .saturationModifier(0.2f)
            .alwaysEdible()
            .build())));

    public static final Item LEMONADE = registerItem("lemonade",
        new Lemonade(properties("lemonade").stacksTo(16).food(new FoodProperties.Builder()
            .nutrition(6)
            .saturationModifier(1.2f).alwaysEdible().build(), Consumables.defaultDrink()
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, LEMONADE_EFFECT_DURATION_TICKS, 1)))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.RESISTANCE, LEMONADE_EFFECT_DURATION_TICKS, 1)))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.SPEED, LEMONADE_EFFECT_DURATION_TICKS, 1)))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.STRENGTH, LEMONADE_EFFECT_DURATION_TICKS, 1)))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.GLOWING, LEMONADE_EFFECT_DURATION_TICKS, 0)))
            .build())));

    public static final Item DMONSKI = registerItem("dmonski",
        new PocketDemonItem(properties("dmonski").stacksTo(1).fireResistant()));

    public static final Item LEMON_BOMB = registerItem("lemon_bomb",
        new LemonBombItem(properties("lemon_bomb").stacksTo(16)));

    private static <T> DataComponentType<T> registerComponent(String name, UnaryOperator<DataComponentType.Builder<T>> builderOperator) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Identifier.fromNamespaceAndPath("best_mod", name), (builderOperator.apply(DataComponentType.builder())).build());
    }

    private static Item.Properties properties(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Best_mod.MOD_ID, name)));
    }

    private static Item registerItem(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath("best_mod", name), item);
    }

    public static void registerModItems() {
        Best_mod.LOGGER.info("Registering Mod Items for " + "best_mod");

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(content -> {
            content.accept(SOULDRINKER);
            content.accept(BLOODDRINKER);
            content.accept(LEMON_BOMB);
            content.accept(LEMON_NUKE);
            content.accept(BONECRUSHER);
            content.accept(CROWN);
            content.accept(PLATE);
            content.accept(GREAVES);
            content.accept(BOOTS);
        });

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(content -> {
            content.accept(LEMON);
            content.accept(LEMONADE);
        });

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(content -> {
            content.accept(DMONSKI);
            content.accept(COMPASS);
            content.accept(TABLET);
        });
    }
}
