package de.dmonski.the_three_legacies.entity;

import de.dmonski.the_three_legacies.item.ModItems;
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
    EARTH("terrana", BossBarColor.GREEN, 0xAF73FF),
    AURELIUS("aurelius", BossBarColor.YELLOW, 0xFFC438),
    LUMINA("lumina", BossBarColor.WHITE, 0xFFFFDD),
    CASSIAN("cassian", BossBarColor.RED, 0xE44C37),
    SERAPHIEL("seraphiel", BossBarColor.WHITE, 0xFFDE91),
    THORGRIM("thorgrim", BossBarColor.YELLOW, 0xFFB338),
    ASTRALIS("astralis", BossBarColor.BLUE, 0x72BBFF),
    CHRONOS("chronos", BossBarColor.PURPLE, 0xD695FF),
    YMIRION("ymirion", BossBarColor.BLUE, 0xB0F8FF),
    MORDAIN("mordain",BossBarColor.PURPLE,0xAB44FA),
    SERAPHINA("seraphina",BossBarColor.RED,0xF5124A),
    KHARUM("kharum",BossBarColor.YELLOW,0xEBA838),
    MALAKAR("malakar",BossBarColor.PURPLE,0x9911EF),
    VALDRIAN("valdrian",BossBarColor.RED,0xD02F39),
    GORATH("gorath",BossBarColor.YELLOW,0xFFC368);

    public static final java.util.List<Element> GUARDIANS = java.util.List.of(FIRE,WATER,WIND,EARTH,
            AURELIUS,LUMINA,CASSIAN,SERAPHIEL,THORGRIM,ASTRALIS,CHRONOS,YMIRION);
    public static final java.util.List<Element> SITES = java.util.List.of(FIRE,WATER,WIND,EARTH,
            AURELIUS,LUMINA,CASSIAN,SERAPHIEL,THORGRIM,ASTRALIS,CHRONOS,YMIRION,MORDAIN,SERAPHINA,KHARUM,MALAKAR);

    public boolean guardian() { return GUARDIANS.contains(this); }
    public boolean trial() { return this==MORDAIN || this==SERAPHINA || this==KHARUM; }
    public Legacy path() {
        return switch (this) {
            case FIRE,WATER,WIND,EARTH,MORDAIN,MALAKAR -> Legacy.SOUL;
            case AURELIUS,LUMINA,CASSIAN,SERAPHIEL,SERAPHINA,VALDRIAN -> Legacy.BLOOD;
            default -> Legacy.BONE;
        };
    }

    public static Element trial(Legacy path) {
        return switch (path) {
            case SOUL -> MORDAIN;
            case BLOOD -> SERAPHINA;
            case BONE -> KHARUM;
            default -> throw new IllegalArgumentException(path.id);
        };
    }

    public Element style() {
        return switch (this) {
            case AURELIUS,ASTRALIS,KHARUM -> FIRE;
            case LUMINA,YMIRION,SERAPHINA,VALDRIAN -> WATER;
            case SERAPHIEL,CHRONOS,MALAKAR -> WIND;
            case CASSIAN,THORGRIM,MORDAIN,GORATH -> EARTH;
            default -> this;
        };
    }

    public final String id;
    public final BossBarColor bar;
    public final int color;
    public final EntityType<Sister> type;
    public final SoundEvent music;

    Element(String id, BossBarColor bar, int color) {
        this.id = id;
        this.bar = bar;
        this.color = color;
        var key = Identifier.fromNamespaceAndPath("the_three_legacies", id);
        type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
                EntityType.Builder.<Sister>of((t,l) -> new Sister(t,l,this), MobCategory.CREATURE)
                        .sized(1.35f, 3.5f).clientTrackingRange(12)
                        .build(ResourceKey.create(Registries.ENTITY_TYPE, key)));
        if (ordinal()>=4) { music=null; return; }
        var track = Identifier.fromNamespaceAndPath("the_three_legacies", id + "_battle");
        music = Registry.register(BuiltInRegistries.SOUND_EVENT, track, SoundEvent.createVariableRangeEvent(track));
    }

    void registerAttributes() {
        FabricDefaultAttributeRegistry.register(type, Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, BossBalance.health(this,1)).add(Attributes.MOVEMENT_SPEED, .32)
                .add(Attributes.ARMOR, this == EARTH ? 22 : 8).add(Attributes.ATTACK_DAMAGE, 12));
    }

    public Component title() { return Component.translatable("entity.the_three_legacies." + id); }

    public Item relic() {
        if (!guardian()) throw new IllegalStateException(id);
        return path().piece(GUARDIANS.indexOf(this)%4);
    }
}
