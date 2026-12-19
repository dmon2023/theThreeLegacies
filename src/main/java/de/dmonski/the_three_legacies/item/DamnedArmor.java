package de.dmonski.the_three_legacies.item;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import de.dmonski.the_three_legacies.entity.*;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.*;

public final class DamnedArmor extends Item {
    private static final String FLIGHT = "the_three_legacies.soul_flight";
    private static final Identifier HEALTH = Identifier.fromNamespaceAndPath("the_three_legacies", "soul_health");
    private static final Identifier SHIELD = Identifier.fromNamespaceAndPath("the_three_legacies", "soul_shield");
    private final ArmorType type;

    DamnedArmor(Properties properties, ArmorType type) {
        super(properties.humanoidArmor(ArmorMaterials.NETHERITE, type).fireResistant()
                .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
                .component(DataComponents.EQUIPPABLE, equipment(type, 0)));
        this.type = type;
    }

    private static Equippable equipment(ArmorType type, int stage) {
        return Equippable.builder(type.getSlot()).setEquipSound(ArmorMaterials.NETHERITE.equipSound())
                .setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID,
                        Identifier.fromNamespaceAndPath("the_three_legacies", "damned_" + stage))).build();
    }

    private static boolean active(LivingEntity p, EquipmentSlot slot) {
        return de.dmonski.the_three_legacies.entity.Campaign.allowed(p,p.getItemBySlot(slot));
    }

    public static boolean full(LivingEntity p) {
        if (p instanceof ServerPlayer player) return de.dmonski.the_three_legacies.entity.Legacy.SOUL.full(player);
        return p.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.PLATE)
                && p.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.CROWN)
                && p.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.GREAVES)
                && p.getItemBySlot(EquipmentSlot.FEET).is(ModItems.BOOTS);
    }

    private static int souls(LivingEntity p) {
        return full(p) ? p.getItemBySlot(EquipmentSlot.CHEST).getOrDefault(ModItems.KILLS_COMPONENT, 0) : 0;
    }

    public static boolean immune(LivingEntity p, MobEffectInstance effect) {
        if (effect.is(MobEffects.BLINDNESS)) return active(p,EquipmentSlot.HEAD) && p.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.CROWN);
        return (effect.is(MobEffects.POISON) || effect.is(MobEffects.WITHER)) && souls(p) >= 250;
    }

    public static void register() {
        SoulLord.initialize();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (var player : server.getPlayerList().getPlayers()) tickArmor(player);
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((victim, source) -> {
            if (source.getEntity() instanceof ServerPlayer p && de.dmonski.the_three_legacies.entity.Campaign.grantsEssence(p, victim) && full(p) && de.dmonski.the_three_legacies.entity.Campaign.allowed(p,p.getMainHandItem())) {
                var chest = p.getItemBySlot(EquipmentSlot.CHEST);
                int count = souls(p) + (p.getMainHandItem().is(ModItems.SOULDRINKER) ? 2 : 1);
                chest.set(ModItems.KILLS_COMPONENT, count);
                p.sendSystemMessage(Component.translatable("the_three_legacies.souls", count).withStyle(ChatFormatting.LIGHT_PURPLE), true);
            }
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((victim, source, amount) ->
                !(source.is(DamageTypeTags.IS_FALL) && active(victim,EquipmentSlot.FEET) && (victim.getItemBySlot(EquipmentSlot.FEET).is(ModItems.BOOTS)
                || victim instanceof ServerPlayer p && de.dmonski.the_three_legacies.entity.Legacy.BONE.full(p))));
        ServerLivingEntityEvents.AFTER_DAMAGE.register((victim, source, base, taken, blocked) -> {
            if (!blocked && taken > 0 && victim instanceof ServerPlayer p && souls(p) >= 100
                    && source.getEntity() instanceof LivingEntity attacker && attacker != p
                    && !source.is(DamageTypes.THORNS)) {
                attacker.hurtServer(p.level(), p.damageSources().thorns(p), 4);
                p.level().sendParticles(ParticleTypes.SOUL, attacker.getX(), attacker.getY(0.5), attacker.getZ(), 6, .2, .3, .2, .02);
            }
        });
        ServerLivingEntityEvents.ALLOW_DEATH.register((victim, source, amount) -> {
            if (!(victim instanceof ServerPlayer p) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
            var path=Campaign.path(p);
            if (!path.full(p) || path.essence(p)<500) return true;
            var chest = p.getItemBySlot(EquipmentSlot.CHEST);
            long now = p.level().getLevelData().getGameTime();
            if (now < chest.getOrDefault(ModItems.RESCUE_TIME, 0L)) return true;
            chest.set(ModItems.RESCUE_TIME, now + 6000L);
            p.setHealth(1);
            p.sendSystemMessage(Component.translatable("path.rescued."+path.id),true);
            p.setInvulnerableTime(20);
            if (path==Legacy.BLOOD) {
                buff(p,MobEffects.INVISIBILITY,1);
                buff(p,MobEffects.SPEED,4);
                for (int i=0;i<6;i++) {
                    var bat=net.minecraft.world.entity.EntityTypes.BAT.create(p.level(),net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
                    if (bat!=null) {
                        bat.setPos(p.position().add(0,1,0));
                        bat.setPermanentlyInvulnerable(true);
                        bat.entityTags().add("the_three_legacies.rescue_bat");
                        p.level().addFreshEntity(bat);
                    }
                }
            } else if (path==Legacy.BONE) {
                buff(p,MobEffects.RESISTANCE,5);
            }
            p.level().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, p.getX(), p.getY(0.5), p.getZ(), 45, .4, .6, .4, .12);
            return false;
        });
    }

    private static void bonus(ServerPlayer p, Holder<Attribute> attribute, Identifier id, int amount) {
        var instance = p.getAttribute(attribute);
        var old = instance.getModifier(id);
        if (amount == 0) {
            if (old != null) instance.removeModifier(id);
        } else if (old == null || old.amount() != amount) {
            instance.addOrUpdateTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    private static void buff(ServerPlayer p, Holder<MobEffect> effect, int level) {
        p.addEffect(new MobEffectInstance(effect, 100, level - 1, true, false, true));
    }

    private static void tickArmor(ServerPlayer p) {
        if (!p.isAlive()) return;
        int count = souls(p);
        boolean set = full(p);
        boolean plate = active(p,EquipmentSlot.CHEST) && p.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.PLATE);
        int extraHearts = count >= 1000 ? 20 : count >= 500 ? 15 : count >= 250 ? 10 : count >= 50 ? 7 : plate ? 2 : 0;
        var path=Campaign.path(p);
        boolean blood=path==Legacy.BLOOD && path.full(p);
        if (blood || path==Legacy.BONE && path.full(p)) extraHearts=Powers.hearts(path,path.essence(p));
        bonus(p, Attributes.MAX_HEALTH, HEALTH, extraHearts * 2);
        bonus(p, Attributes.MAX_ABSORPTION, SHIELD, blood && path.essence(p)>=25 ? 10 : set ? 6 : 0);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
        if (p.getAbsorptionAmount() > p.getMaxAbsorption()) p.setAbsorptionAmount(p.getMaxAbsorption());
        if (count>=100 && p.tickCount%200==0 && p.getAbsorptionAmount()<6)
            p.setAbsorptionAmount(Math.min(6,p.getAbsorptionAmount()+2));
        updateFlight(p, count >= 1000);
        boolean lord = SoulLord.tick(p, count >= 1000);
        int stage = lord ? 5 : count >= 1000 ? 4 : count >= 500 ? 3 : count >= 100 ? 2 : count >= 10 ? 1 : 0;
        updateAppearance(p, stage);
        if (p.tickCount % 10 != 0) return;
        if (plate) buff(p, MobEffects.FIRE_RESISTANCE, 1);
        if (active(p,EquipmentSlot.HEAD) && p.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.CROWN)) {
            buff(p, MobEffects.WATER_BREATHING, 1);
            p.removeEffect(MobEffects.BLINDNESS);
        }
        if (active(p,EquipmentSlot.LEGS) && p.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.GREAVES)) {
            buff(p, MobEffects.SPEED, 2);
            buff(p, MobEffects.JUMP_BOOST, 2);
        }
        // Refresh once per healing interval so the duration reset cannot speed up regeneration.
        if (count >= 10 && (!p.hasEffect(MobEffects.REGENERATION) || p.tickCount % 50 == 0)) {
            buff(p, MobEffects.REGENERATION, 1);
        }
        if (count >= 25) buff(p, MobEffects.RESISTANCE, 1);
        if (count >= 250) {
            p.removeEffect(MobEffects.POISON);
            p.removeEffect(MobEffects.WITHER);
        }
        if (set) {
            p.level().sendParticles(ParticleTypes.SOUL, p.getX(), p.getY(.4), p.getZ(), 1, .35, .45, .35, .01);
            if (p.getInventory().contains(stack -> stack.is(ModItems.DMONSKI))) buff(p, MobEffects.LUCK, 2);
        }
    }

    private static void updateAppearance(ServerPlayer p, int stage) {
        for (var slot : ARMOR_SLOTS) {
            var stack = p.getItemBySlot(slot);
            if (stack.getItem() instanceof DamnedArmor armor) {
                var current = stack.get(DataComponents.EQUIPPABLE);
                if (current == null || current.assetId().isEmpty() ||
                        !current.assetId().get().identifier().getPath().equals("damned_" + stage)) {
                    stack.set(DataComponents.EQUIPPABLE, equipment(armor.type, stage));
                }
            }
        }
    }

    private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private static void updateFlight(ServerPlayer p, boolean unlocked) {
        var chest = p.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.is(ModItems.PLATE) && chest.has(DataComponents.GLIDER) != unlocked) {
            if (unlocked) chest.set(DataComponents.GLIDER, Unit.INSTANCE);
            else chest.remove(DataComponents.GLIDER);
        }
        if (p.isCreative() || p.isSpectator()) {
            p.removeTag(FLIGHT);
            return;
        }
        SoulLord.jump(p, unlocked);
        var abilities = p.getAbilities();
        // Revoke creative flight granted by earlier releases.
        if (p.removeTag(FLIGHT)) {
            abilities.mayfly = false;
            abilities.flying = false;
            p.onUpdateAbilities();
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable(getDescriptionId() + ".bonus").withStyle(ChatFormatting.LIGHT_PURPLE));
        if (type == ArmorType.CHESTPLATE) {
            tooltip.accept(Component.translatable("the_three_legacies.souls", stack.getOrDefault(ModItems.KILLS_COMPONENT, 0))
                    .withStyle(ChatFormatting.AQUA));
        }
    }
}
