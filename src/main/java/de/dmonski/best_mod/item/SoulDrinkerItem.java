package de.dmonski.best_mod.item;

import net.minecraft.util.Unit;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class SoulDrinkerItem extends Item {

    private static final int SOULS_PER_DAMAGE_UPGRADE = 5;
    public static final int LEVEL_SHIELD_BREAK = 5;
    public static final int LEVEL_ALWAYS_CRIT = 10;
    public static final int LEVEL_MACE_SMASH = 20;
    public static final int LEVEL_PASSIVE_EFFECTS = 30;
    public static final int LEVEL_FIREBALL = 40;
    public static final int LEVEL_SOUL_SPLIT = 50;
    public static final int LEVEL_ASCEND = 100;

    public static final int ASCENDED_LEVEL_SHARPNESS = 10;
    public static final int ASCENDED_LEVEL_FIRE_ASPECT = 20;
    public static final int ASCENDED_LEVEL_SMITE = 30;
    public static final int ASCENDED_LEVEL_DENSITY = 40;
    public static final int ASCENDED_LEVEL_WIND_BURST = 50;
    public static final int ASCENDED_LEVEL_BREACH = 60;
    public static final int ASCENDED_LEVEL_RESISTANCE = 70;
    public static final int ASCENDED_LEVEL_STRENGTH = 80;
    public static final int ASCENDED_LEVEL_REGENERATION = 90;
    public static final int ASCENDED_LEVEL_AURA = 100;

    private static final int PASSIVE_EFFECT_DURATION_TICKS = 5 * 20;
    private static final int FIREBALL_COOLDOWN_TICKS = 5 * 20;
    private static final int FIREBALL_EXPLOSION_POWER = 4;
    private static final double ASCENDED_AURA_RADIUS = 10.0D;
    private static final float ASCENDED_AURA_DAMAGE = 5.0F;

    public static final Identifier ATTACK_DAMAGE_MODIFIER_ID = Identifier.fromNamespaceAndPath("best_mod", "souldrinker_attack_damage");

    public SoulDrinkerItem(ToolMaterial toolMaterial, Item.Properties settings) {
        super(settings.sword(toolMaterial, 3, -2.4F).component(DataComponents.UNBREAKABLE, Unit.INSTANCE));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag type) {
        int kills = getKills(stack);
        int ascensions = getAscensions(stack);
        int damageBonus = getDamageBonus(kills);
        int nextUpgradeProgress = kills % SOULS_PER_DAMAGE_UPGRADE;

        tooltip.accept(Component.translatable("item.best_mod.souldrinker.kills", kills).withStyle(ChatFormatting.DARK_PURPLE));
        if (ascensions > 0) {
            tooltip.accept(Component.translatable("item.best_mod.souldrinker.ascensions", ascensions).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        if (damageBonus > 0) {
            tooltip.accept(Component.translatable("item.best_mod.souldrinker.damage_bonus", damageBonus).withStyle(ChatFormatting.RED));
        }
        tooltip.accept(Component.translatable("item.best_mod.souldrinker.next_upgrade", nextUpgradeProgress, SOULS_PER_DAMAGE_UPGRADE).withStyle(ChatFormatting.GRAY));
        if (isReadyToAscend(stack)) {
            tooltip.accept(Component.translatable("item.best_mod.souldrinker.ready_to_ascend").withStyle(ChatFormatting.AQUA));
        }
        appendUpgradeTooltip(tooltip, getEffectiveUpgradeLevel(stack));
        appendAscendedUpgradeTooltip(tooltip, stack);
        tooltip.accept(Component.translatable("item.best_mod.souldrinker.description").withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
        super.appendHoverText(stack, context, display, tooltip, type);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel world, Entity entity, EquipmentSlot slot) {
        if (!world.isClientSide() && slot == EquipmentSlot.MAINHAND && entity instanceof LivingEntity livingEntity) {
            if (hasUpgrade(stack, LEVEL_PASSIVE_EFFECTS)) {
                livingEntity.addEffect(new MobEffectInstance(MobEffects.STRENGTH, PASSIVE_EFFECT_DURATION_TICKS, 0, true, false, true));
                livingEntity.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, PASSIVE_EFFECT_DURATION_TICKS, 0, true, false, true));
                livingEntity.addEffect(new MobEffectInstance(MobEffects.SPEED, PASSIVE_EFFECT_DURATION_TICKS, 0, true, false, true));

                if (hasUpgrade(stack, LEVEL_FIREBALL)) {
                    livingEntity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, PASSIVE_EFFECT_DURATION_TICKS, 0, true, false, true));
                }
            }

            addAscendedPassiveEffects(stack, livingEntity);
            damageNearbyHostiles(stack, world, livingEntity);
        }

        super.inventoryTick(stack, world, entity, slot);
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (!hasUpgrade(stack, LEVEL_FIREBALL)) {
            return InteractionResult.PASS;
        }

        if (user.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }

        if (!world.isClientSide()) {
            Vec3 direction = user.getLookAngle().normalize();
            Vec3 position = user.getEyePosition().add(direction.scale(1.4D));
            LargeFireball fireball = new LargeFireball(world, user, direction.scale(2.0D), FIREBALL_EXPLOSION_POWER);
            fireball.setPos(position);
            world.addFreshEntity(fireball);

            if (world instanceof ServerLevel serverWorld) {
                serverWorld.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, position.x, position.y, position.z, 18, 0.25D, 0.25D, 0.25D, 0.02D);
            }

            world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.GHAST_SHOOT, user.getSoundSource(), 1.0F, 0.75F);
            user.getCooldowns().addCooldown(stack, FIREBALL_COOLDOWN_TICKS);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (hasUpgrade(stack, LEVEL_SHIELD_BREAK) && target instanceof Player targetPlayer && targetPlayer.isBlocking()) {
            targetPlayer.getCooldowns().addCooldown(targetPlayer.getUseItem(), 100);
            targetPlayer.stopUsingItem();
        }

        if (hasUpgrade(stack, LEVEL_ALWAYS_CRIT) && attacker instanceof ServerPlayer serverPlayer) {
            serverPlayer.crit(target);
        }

        if (hasUpgrade(stack, LEVEL_MACE_SMASH) && MaceItem.canSmashAttack(attacker)) {
            attacker.resetFallDistance();
        }

    }

    public static int getKills(ItemStack stack) {
        return stack.getOrDefault(ModItems.KILLS_COMPONENT, 0);
    }

    public static int getAscensions(ItemStack stack) {
        return stack.getOrDefault(ModItems.ASCENSIONS_COMPONENT, 0);
    }

    public static boolean isReadyToAscend(ItemStack stack) {
        return getKills(stack) >= LEVEL_ASCEND;
    }

    public static boolean hasUpgrade(ItemStack stack, int requiredKills) {
        return getEffectiveUpgradeLevel(stack) >= requiredKills;
    }

    public static boolean hasAscendedUpgrade(ItemStack stack, int requiredKills) {
        return getAscensions(stack) > 0 && getKills(stack) >= requiredKills;
    }

    public static void addKill(ItemStack stack, HolderLookup.Provider registries) {
        int newKills = getKills(stack) + 1;
        stack.set(ModItems.KILLS_COMPONENT, newKills);

        updateAttributes(stack, getDamageBonus(newKills));
        applyAscendedEnchantments(stack, registries);
    }

    public static void ascend(ItemStack stack) {
        stack.set(ModItems.KILLS_COMPONENT, 0);
        stack.set(ModItems.ASCENSIONS_COMPONENT, getAscensions(stack) + 1);
        updateAttributes(stack, 0);
    }

    private static int getDamageBonus(int kills) {
        return kills / SOULS_PER_DAMAGE_UPGRADE;
    }

    private static int getEffectiveUpgradeLevel(ItemStack stack) {
        return getKills(stack) + getAscensions(stack) * LEVEL_ASCEND;
    }

    private static float getMaceSmashDamage(Entity target, DamageSource damageSource, LivingEntity attacker) {
        if (!MaceItem.canSmashAttack(attacker)) {
            return 0.0F;
        }

        float fallDistance = (float) attacker.fallDistance;
        float smashDamage;
        if (fallDistance <= 3.0F) {
            smashDamage = 4.0F * fallDistance;
        } else if (fallDistance <= 8.0F) {
            smashDamage = 12.0F + 2.0F * (fallDistance - 3.0F);
        } else {
            smashDamage = 22.0F + fallDistance - 8.0F;
        }

        if (attacker.level() instanceof ServerLevel serverWorld) {
            smashDamage += EnchantmentHelper.modifyFallBasedDamage(serverWorld, attacker.getWeaponItem(), target, damageSource, 0.0F) * fallDistance;
        }

        return smashDamage;
    }

    private static void appendUpgradeTooltip(java.util.function.Consumer<Component> tooltip, int kills) {
        addUnlockedUpgradeTooltip(tooltip, kills, LEVEL_SHIELD_BREAK, "item.best_mod.souldrinker.upgrade.shield_break");
        addUnlockedUpgradeTooltip(tooltip, kills, LEVEL_ALWAYS_CRIT, "item.best_mod.souldrinker.upgrade.always_crit");
        addUnlockedUpgradeTooltip(tooltip, kills, LEVEL_MACE_SMASH, "item.best_mod.souldrinker.upgrade.mace_smash");
        addUnlockedUpgradeTooltip(tooltip, kills, LEVEL_PASSIVE_EFFECTS, "item.best_mod.souldrinker.upgrade.passive_effects");
        addUnlockedUpgradeTooltip(tooltip, kills, LEVEL_FIREBALL, "item.best_mod.souldrinker.upgrade.fireball");
        addUnlockedUpgradeTooltip(tooltip, kills, LEVEL_SOUL_SPLIT, "item.best_mod.souldrinker.upgrade.soul_split");
    }

    private static void addUnlockedUpgradeTooltip(java.util.function.Consumer<Component> tooltip, int kills, int requiredKills, String translationKey) {
        if (kills >= requiredKills) {
            tooltip.accept(Component.translatable(translationKey).withStyle(ChatFormatting.GOLD));
        }
    }

    private static void appendAscendedUpgradeTooltip(java.util.function.Consumer<Component> tooltip, ItemStack stack) {
        addUnlockedAscendedUpgradeTooltip(tooltip, stack, ASCENDED_LEVEL_SHARPNESS, "item.best_mod.souldrinker.ascended.sharpness");
        addUnlockedAscendedUpgradeTooltip(tooltip, stack, ASCENDED_LEVEL_FIRE_ASPECT, "item.best_mod.souldrinker.ascended.fire_aspect");
        addUnlockedAscendedUpgradeTooltip(tooltip, stack, ASCENDED_LEVEL_SMITE, "item.best_mod.souldrinker.ascended.smite");
        addUnlockedAscendedUpgradeTooltip(tooltip, stack, ASCENDED_LEVEL_DENSITY, "item.best_mod.souldrinker.ascended.density");
        addUnlockedAscendedUpgradeTooltip(tooltip, stack, ASCENDED_LEVEL_WIND_BURST, "item.best_mod.souldrinker.ascended.wind_burst");
        addUnlockedAscendedUpgradeTooltip(tooltip, stack, ASCENDED_LEVEL_BREACH, "item.best_mod.souldrinker.ascended.breach");
        addUnlockedAscendedUpgradeTooltip(tooltip, stack, ASCENDED_LEVEL_RESISTANCE, "item.best_mod.souldrinker.ascended.resistance");
        addUnlockedAscendedUpgradeTooltip(tooltip, stack, ASCENDED_LEVEL_STRENGTH, "item.best_mod.souldrinker.ascended.strength");
        addUnlockedAscendedUpgradeTooltip(tooltip, stack, ASCENDED_LEVEL_REGENERATION, "item.best_mod.souldrinker.ascended.regeneration");
        addUnlockedAscendedUpgradeTooltip(tooltip, stack, ASCENDED_LEVEL_AURA, "item.best_mod.souldrinker.ascended.aura");
    }

    private static void addUnlockedAscendedUpgradeTooltip(java.util.function.Consumer<Component> tooltip, ItemStack stack, int requiredKills, String translationKey) {
        if (hasAscendedUpgrade(stack, requiredKills)) {
            tooltip.accept(Component.translatable(translationKey).withStyle(ChatFormatting.AQUA));
        }
    }

    private static void applyAscendedEnchantments(ItemStack stack, HolderLookup.Provider registries) {
        if (getAscensions(stack) <= 0) {
            return;
        }

        HolderLookup.RegistryLookup<Enchantment> enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT);
        addEnchantmentIfUnlocked(stack, enchantments, ASCENDED_LEVEL_SHARPNESS, Enchantments.SHARPNESS, 10);
        addEnchantmentIfUnlocked(stack, enchantments, ASCENDED_LEVEL_FIRE_ASPECT, Enchantments.FIRE_ASPECT, 10);
        addEnchantmentIfUnlocked(stack, enchantments, ASCENDED_LEVEL_SMITE, Enchantments.SMITE, 10);
        addEnchantmentIfUnlocked(stack, enchantments, ASCENDED_LEVEL_DENSITY, Enchantments.DENSITY, 10);
        addEnchantmentIfUnlocked(stack, enchantments, ASCENDED_LEVEL_WIND_BURST, Enchantments.WIND_BURST, 5);
        addEnchantmentIfUnlocked(stack, enchantments, ASCENDED_LEVEL_BREACH, Enchantments.BREACH, 10);
    }

    private static void addEnchantmentIfUnlocked(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> enchantments, int requiredKills, ResourceKey<Enchantment> enchantment, int level) {
        if (hasAscendedUpgrade(stack, requiredKills)) {
            stack.enchant(enchantments.getOrThrow(enchantment), level);
        }
    }

    private static void addAscendedPassiveEffects(ItemStack stack, LivingEntity livingEntity) {
        if (hasAscendedUpgrade(stack, ASCENDED_LEVEL_RESISTANCE)) {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, PASSIVE_EFFECT_DURATION_TICKS, 3, true, false, true));
        }

        if (hasAscendedUpgrade(stack, ASCENDED_LEVEL_STRENGTH)) {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.STRENGTH, PASSIVE_EFFECT_DURATION_TICKS, 3, true, false, true));
        }

        if (hasAscendedUpgrade(stack, ASCENDED_LEVEL_REGENERATION)) {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, PASSIVE_EFFECT_DURATION_TICKS, 1, true, false, true));
        }
    }

    private static void damageNearbyHostiles(ItemStack stack, Level world, LivingEntity holder) {
        if (!hasAscendedUpgrade(stack, ASCENDED_LEVEL_AURA) || world.getGameTime() % 20L != 0L || !(world instanceof ServerLevel serverWorld)) {
            return;
        }

        List<Monster> hostiles = serverWorld.getEntitiesOfClass(
            Monster.class,
            holder.getBoundingBox().inflate(ASCENDED_AURA_RADIUS),
            hostile -> hostile.isAlive() && hostile.distanceToSqr(holder) <= ASCENDED_AURA_RADIUS * ASCENDED_AURA_RADIUS
        );

        for (Monster hostile : hostiles) {
            hostile.hurtServer(serverWorld, world.damageSources().magic(), ASCENDED_AURA_DAMAGE);
            serverWorld.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, hostile.getX(), hostile.getY(0.5D), hostile.getZ(), 10, 0.25D, 0.35D, 0.25D, 0.02D);
        }

        if (!hostiles.isEmpty()) {
            world.playSound(null, holder.getX(), holder.getY(), holder.getZ(), SoundEvents.SOUL_ESCAPE.value(), holder.getSoundSource(), 0.8F, 0.65F);
        }
    }

    private static void updateAttributes(ItemStack stack, int extraDamage) {
        ItemAttributeModifiers currentModifiers = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();

        // Keep vanilla sword modifiers and replace only our scaling damage modifier.
        for (ItemAttributeModifiers.Entry entry : currentModifiers.modifiers()) {
            if (!entry.modifier().id().equals(ATTACK_DAMAGE_MODIFIER_ID)) {
                builder.add(entry.attribute(), entry.modifier(), entry.slot());
            }
        }

        if (extraDamage > 0) {
            builder.add(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(ATTACK_DAMAGE_MODIFIER_ID, extraDamage, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND);
        }

        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, builder.build());
    }
}
