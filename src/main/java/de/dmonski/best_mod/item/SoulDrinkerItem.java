package de.dmonski.best_mod.item;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MaceItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class SoulDrinkerItem extends SwordItem {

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

    public static final Identifier ATTACK_DAMAGE_MODIFIER_ID = Identifier.of("best_mod", "souldrinker_attack_damage");

    public SoulDrinkerItem(ToolMaterial toolMaterial, Item.Settings settings) {
        super(toolMaterial, settings.attributeModifiers(SwordItem.createAttributeModifiers(toolMaterial, 3, -2.4F)));
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
        int kills = getKills(stack);
        int ascensions = getAscensions(stack);
        int damageBonus = getDamageBonus(kills);
        int nextUpgradeProgress = kills % SOULS_PER_DAMAGE_UPGRADE;

        tooltip.add(Text.translatable("item.best_mod.souldrinker.kills", kills).formatted(Formatting.DARK_PURPLE));
        if (ascensions > 0) {
            tooltip.add(Text.translatable("item.best_mod.souldrinker.ascensions", ascensions).formatted(Formatting.LIGHT_PURPLE));
        }
        if (damageBonus > 0) {
            tooltip.add(Text.translatable("item.best_mod.souldrinker.damage_bonus", damageBonus).formatted(Formatting.RED));
        }
        tooltip.add(Text.translatable("item.best_mod.souldrinker.next_upgrade", nextUpgradeProgress, SOULS_PER_DAMAGE_UPGRADE).formatted(Formatting.GRAY));
        if (isReadyToAscend(stack)) {
            tooltip.add(Text.translatable("item.best_mod.souldrinker.ready_to_ascend").formatted(Formatting.AQUA));
        }
        appendUpgradeTooltip(tooltip, getEffectiveUpgradeLevel(stack));
        appendAscendedUpgradeTooltip(tooltip, stack);
        tooltip.add(Text.translatable("item.best_mod.souldrinker.description").formatted(Formatting.DARK_RED, Formatting.ITALIC));
        super.appendTooltip(stack, context, tooltip, type);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (!world.isClient && selected && entity instanceof LivingEntity livingEntity) {
            if (hasUpgrade(stack, LEVEL_PASSIVE_EFFECTS)) {
                livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, PASSIVE_EFFECT_DURATION_TICKS, 0, true, false, true));
                livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, PASSIVE_EFFECT_DURATION_TICKS, 0, true, false, true));
                livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, PASSIVE_EFFECT_DURATION_TICKS, 0, true, false, true));

                if (hasUpgrade(stack, LEVEL_FIREBALL)) {
                    livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, PASSIVE_EFFECT_DURATION_TICKS, 0, true, false, true));
                }
            }

            addAscendedPassiveEffects(stack, livingEntity);
            damageNearbyHostiles(stack, world, livingEntity);
        }

        super.inventoryTick(stack, world, entity, slot, selected);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!hasUpgrade(stack, LEVEL_FIREBALL)) {
            return super.use(world, user, hand);
        }

        if (user.getItemCooldownManager().isCoolingDown(this)) {
            return TypedActionResult.fail(stack);
        }

        if (!world.isClient) {
            Vec3d direction = user.getRotationVec(1.0F).normalize();
            Vec3d position = user.getEyePos().add(direction.multiply(1.4D));
            FireballEntity fireball = new FireballEntity(world, user, direction.multiply(2.0D), FIREBALL_EXPLOSION_POWER);
            fireball.setPosition(position);
            world.spawnEntity(fireball);

            if (world instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, position.x, position.y, position.z, 18, 0.25D, 0.25D, 0.25D, 0.02D);
            }

            world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_GHAST_SHOOT, user.getSoundCategory(), 1.0F, 0.75F);
            user.getItemCooldownManager().set(this, FIREBALL_COOLDOWN_TICKS);
        }

        user.swingHand(hand);
        return TypedActionResult.success(stack, world.isClient);
    }

    @Override
    public float getBonusAttackDamage(Entity target, float baseAttackDamage, DamageSource damageSource) {
        Entity source = damageSource.getSource();
        if (!(source instanceof LivingEntity attacker)) {
            return 0.0F;
        }

        ItemStack stack = attacker.getWeaponStack();
        if (!stack.isOf(ModItems.SOULDRINKER)) {
            return 0.0F;
        }

        float bonusDamage = 0.0F;
        if (hasUpgrade(stack, LEVEL_ALWAYS_CRIT)) {
            bonusDamage += baseAttackDamage * 0.5F;
        }

        if (hasUpgrade(stack, LEVEL_MACE_SMASH)) {
            bonusDamage += getMaceSmashDamage(target, damageSource, attacker);
        }

        return bonusDamage;
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (hasUpgrade(stack, LEVEL_SHIELD_BREAK) && target instanceof PlayerEntity targetPlayer && targetPlayer.isBlocking()) {
            targetPlayer.disableShield();
        }

        if (hasUpgrade(stack, LEVEL_ALWAYS_CRIT) && attacker instanceof ServerPlayerEntity serverPlayer) {
            serverPlayer.addCritParticles(target);
        }

        if (hasUpgrade(stack, LEVEL_MACE_SMASH) && MaceItem.shouldDealAdditionalDamage(attacker)) {
            attacker.onLanding();
        }

        return super.postHit(stack, target, attacker);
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

    public static void addKill(ItemStack stack, RegistryWrapper.WrapperLookup registries) {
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
        if (!MaceItem.shouldDealAdditionalDamage(attacker)) {
            return 0.0F;
        }

        float fallDistance = attacker.fallDistance;
        float smashDamage;
        if (fallDistance <= 3.0F) {
            smashDamage = 4.0F * fallDistance;
        } else if (fallDistance <= 8.0F) {
            smashDamage = 12.0F + 2.0F * (fallDistance - 3.0F);
        } else {
            smashDamage = 22.0F + fallDistance - 8.0F;
        }

        if (attacker.getWorld() instanceof ServerWorld serverWorld) {
            smashDamage += EnchantmentHelper.getSmashDamagePerFallenBlock(serverWorld, attacker.getWeaponStack(), target, damageSource, 0.0F) * fallDistance;
        }

        return smashDamage;
    }

    private static void appendUpgradeTooltip(List<Text> tooltip, int kills) {
        addUnlockedUpgradeTooltip(tooltip, kills, LEVEL_SHIELD_BREAK, "item.best_mod.souldrinker.upgrade.shield_break");
        addUnlockedUpgradeTooltip(tooltip, kills, LEVEL_ALWAYS_CRIT, "item.best_mod.souldrinker.upgrade.always_crit");
        addUnlockedUpgradeTooltip(tooltip, kills, LEVEL_MACE_SMASH, "item.best_mod.souldrinker.upgrade.mace_smash");
        addUnlockedUpgradeTooltip(tooltip, kills, LEVEL_PASSIVE_EFFECTS, "item.best_mod.souldrinker.upgrade.passive_effects");
        addUnlockedUpgradeTooltip(tooltip, kills, LEVEL_FIREBALL, "item.best_mod.souldrinker.upgrade.fireball");
        addUnlockedUpgradeTooltip(tooltip, kills, LEVEL_SOUL_SPLIT, "item.best_mod.souldrinker.upgrade.soul_split");
    }

    private static void addUnlockedUpgradeTooltip(List<Text> tooltip, int kills, int requiredKills, String translationKey) {
        if (kills >= requiredKills) {
            tooltip.add(Text.translatable(translationKey).formatted(Formatting.GOLD));
        }
    }

    private static void appendAscendedUpgradeTooltip(List<Text> tooltip, ItemStack stack) {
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

    private static void addUnlockedAscendedUpgradeTooltip(List<Text> tooltip, ItemStack stack, int requiredKills, String translationKey) {
        if (hasAscendedUpgrade(stack, requiredKills)) {
            tooltip.add(Text.translatable(translationKey).formatted(Formatting.AQUA));
        }
    }

    private static void applyAscendedEnchantments(ItemStack stack, RegistryWrapper.WrapperLookup registries) {
        if (getAscensions(stack) <= 0) {
            return;
        }

        RegistryWrapper.Impl<Enchantment> enchantments = registries.getWrapperOrThrow(RegistryKeys.ENCHANTMENT);
        addEnchantmentIfUnlocked(stack, enchantments, ASCENDED_LEVEL_SHARPNESS, Enchantments.SHARPNESS, 10);
        addEnchantmentIfUnlocked(stack, enchantments, ASCENDED_LEVEL_FIRE_ASPECT, Enchantments.FIRE_ASPECT, 10);
        addEnchantmentIfUnlocked(stack, enchantments, ASCENDED_LEVEL_SMITE, Enchantments.SMITE, 10);
        addEnchantmentIfUnlocked(stack, enchantments, ASCENDED_LEVEL_DENSITY, Enchantments.DENSITY, 10);
        addEnchantmentIfUnlocked(stack, enchantments, ASCENDED_LEVEL_WIND_BURST, Enchantments.WIND_BURST, 5);
        addEnchantmentIfUnlocked(stack, enchantments, ASCENDED_LEVEL_BREACH, Enchantments.BREACH, 10);
    }

    private static void addEnchantmentIfUnlocked(ItemStack stack, RegistryWrapper.Impl<Enchantment> enchantments, int requiredKills, RegistryKey<Enchantment> enchantment, int level) {
        if (hasAscendedUpgrade(stack, requiredKills)) {
            stack.addEnchantment(enchantments.getOrThrow(enchantment), level);
        }
    }

    private static void addAscendedPassiveEffects(ItemStack stack, LivingEntity livingEntity) {
        if (hasAscendedUpgrade(stack, ASCENDED_LEVEL_RESISTANCE)) {
            livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, PASSIVE_EFFECT_DURATION_TICKS, 3, true, false, true));
        }

        if (hasAscendedUpgrade(stack, ASCENDED_LEVEL_STRENGTH)) {
            livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, PASSIVE_EFFECT_DURATION_TICKS, 3, true, false, true));
        }

        if (hasAscendedUpgrade(stack, ASCENDED_LEVEL_REGENERATION)) {
            livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, PASSIVE_EFFECT_DURATION_TICKS, 1, true, false, true));
        }
    }

    private static void damageNearbyHostiles(ItemStack stack, World world, LivingEntity holder) {
        if (!hasAscendedUpgrade(stack, ASCENDED_LEVEL_AURA) || world.getTime() % 20L != 0L || !(world instanceof ServerWorld serverWorld)) {
            return;
        }

        List<HostileEntity> hostiles = serverWorld.getEntitiesByType(
            TypeFilter.instanceOf(HostileEntity.class),
            holder.getBoundingBox().expand(ASCENDED_AURA_RADIUS),
            hostile -> hostile.isAlive() && hostile.squaredDistanceTo(holder) <= ASCENDED_AURA_RADIUS * ASCENDED_AURA_RADIUS
        );

        for (HostileEntity hostile : hostiles) {
            hostile.damage(world.getDamageSources().magic(), ASCENDED_AURA_DAMAGE);
            serverWorld.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, hostile.getX(), hostile.getBodyY(0.5D), hostile.getZ(), 10, 0.25D, 0.35D, 0.25D, 0.02D);
        }

        if (!hostiles.isEmpty()) {
            world.playSound(null, holder.getX(), holder.getY(), holder.getZ(), SoundEvents.PARTICLE_SOUL_ESCAPE, holder.getSoundCategory(), 0.8F, 0.65F);
        }
    }

    private static void updateAttributes(ItemStack stack, int extraDamage) {
        AttributeModifiersComponent currentModifiers = stack.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
        AttributeModifiersComponent.Builder builder = AttributeModifiersComponent.builder();

        // Keep vanilla sword modifiers and replace only our scaling damage modifier.
        for (AttributeModifiersComponent.Entry entry : currentModifiers.modifiers()) {
            if (!entry.modifier().id().equals(ATTACK_DAMAGE_MODIFIER_ID)) {
                builder.add(entry.attribute(), entry.modifier(), entry.slot());
            }
        }

        if (extraDamage > 0) {
            builder.add(EntityAttributes.GENERIC_ATTACK_DAMAGE,
                new EntityAttributeModifier(ATTACK_DAMAGE_MODIFIER_ID, extraDamage, EntityAttributeModifier.Operation.ADD_VALUE),
                AttributeModifierSlot.MAINHAND);
        }

        stack.set(DataComponentTypes.ATTRIBUTE_MODIFIERS, builder.build());
    }
}
