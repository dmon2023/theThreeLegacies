package de.dmonski.best_mod.entity;

import de.dmonski.best_mod.item.ModItems;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;

public enum Element {
    FIRE("ignara", BossBarColor.RED, 0xFF6317),
    WATER("nerith", BossBarColor.BLUE, 0x17EBCF),
    WIND("aelyra", BossBarColor.WHITE, 0xDAEAFF),
    EARTH("terrana", BossBarColor.GREEN, 0xAF73FF);

    public final String id;
    public final BossBarColor bar;
    public final int color;
    public final EntityType<Sister> type;
    public final SoundEvent music;

    Element(String id, BossBarColor bar, int color) {
        this.id = id;
        this.bar = bar;
        this.color = color;
        var key = Identifier.fromNamespaceAndPath("best_mod", id);
        type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
                EntityType.Builder.<Sister>of((t,l) -> new Sister(t,l,this), MobCategory.CREATURE)
                        .sized(1.35f, 3.5f).clientTrackingRange(12)
                        .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
        var track = Identifier.fromNamespaceAndPath("best_mod", id + "_battle");
        music = Registry.register(BuiltInRegistries.SOUND_EVENT, track, SoundEvent.createVariableRangeEvent(track));
    }

    void registerAttributes() {
        FabricDefaultAttributeRegistry.register(type, Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 500).add(Attributes.MOVEMENT_SPEED, .32)
                .add(Attributes.ARMOR, this == EARTH ? 22 : 8).add(Attributes.ATTACK_DAMAGE, 12));
    }

    public Component title() { return Component.translatable("entity.best_mod." + id); }

    Item relic() {
        return switch (this) {
            case FIRE -> ModItems.PLATE;
            case WATER -> ModItems.CROWN;
            case WIND -> ModItems.BOOTS;
            case EARTH -> ModItems.GREAVES;
        };
    }
}
