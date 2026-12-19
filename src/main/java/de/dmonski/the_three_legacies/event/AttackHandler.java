package de.dmonski.the_three_legacies.event;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import de.dmonski.the_three_legacies.item.ModItems;
import de.dmonski.the_three_legacies.entity.Campaign;
import de.dmonski.the_three_legacies.item.BloodDrinkerItem;
import de.dmonski.the_three_legacies.item.SoulDrinkerItem;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

import java.util.List;

public class AttackHandler {
    private static final double SOUL_SPLIT_RADIUS = 6.0D;

    private static boolean sharingDamage = false;

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!Campaign.allowed(player,stack)) return InteractionResult.FAIL;
            if (!world.isClientSide()
                && stack.is(ModItems.SOULDRINKER)
                && SoulDrinkerItem.hasUpgrade(stack, SoulDrinkerItem.LEVEL_SHIELD_BREAK)
                && entity instanceof Player targetPlayer
                && targetPlayer.isBlocking()) {
                targetPlayer.getCooldowns().addCooldown(targetPlayer.getUseItem(), 100);
                targetPlayer.stopUsingItem();
            }

            return InteractionResult.PASS;
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((LivingEntity entity, DamageSource damageSource, float amount) -> {
            if (!sharingDamage
                && amount > 0.0F
                && damageSource.getEntity() instanceof ServerPlayer player) {
                ItemStack stack = player.getMainHandItem();
                if (Campaign.allowed(player,stack) && stack.is(ModItems.SOULDRINKER) && SoulDrinkerItem.hasUpgrade(stack, SoulDrinkerItem.LEVEL_SOUL_SPLIT)) {
                    shareDamageWithNearbyMobs(player, entity, damageSource, amount * 0.5F);
                }
            }

            return true;
        });

        ServerLivingEntityEvents.AFTER_DAMAGE.register((target, source, base, taken, blocked) -> {
            if (!blocked && taken > 0 && !source.is(net.minecraft.world.damagesource.DamageTypes.THORNS)
                    && source.getDirectEntity() instanceof ServerPlayer player
                    && Campaign.allowed(player,player.getMainHandItem()) && (player.getMainHandItem().is(ModItems.BLOODDRINKER) || de.dmonski.the_three_legacies.entity.Legacy.BLOOD.full(player))) {
                BloodDrinkerItem.onHit(player.getMainHandItem(), player, target, taken);
            }
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((LivingEntity entity, DamageSource damageSource) -> {
            Entity attacker = damageSource.getEntity();
            if (attacker instanceof ServerPlayer player) {
                ItemStack stack = player.getMainHandItem();
                if (!Campaign.allowed(player,stack) || entity instanceof AbstractFish) return;
                if (stack.is(ModItems.BONECRUSHER) && damageSource.getDirectEntity() == player
                        && !damageSource.is(net.minecraft.world.damagesource.DamageTypes.THORNS)) {
                    de.dmonski.the_three_legacies.item.Bonecrusher.addKill(stack);
                } else if (stack.is(ModItems.BLOODDRINKER) && damageSource.getDirectEntity() == player) {
                    BloodDrinkerItem.onKill(stack, player);
                } else if (stack.is(ModItems.SOULDRINKER)) {
                    SoulDrinkerItem.addKill(stack, player.level().registryAccess());
                }
            }
        });
    }

    private static void shareDamageWithNearbyMobs(ServerPlayer player, LivingEntity target, DamageSource damageSource, float sharedDamage) {
        if (!(player.level() instanceof ServerLevel serverWorld)) {
            return;
        }

        List<Mob> mobs = serverWorld.getEntitiesOfClass(
            Mob.class,
            target.getBoundingBox().inflate(SOUL_SPLIT_RADIUS),
            mob -> mob.isAlive()
                && mob != target
                && mob.distanceToSqr(target) <= SOUL_SPLIT_RADIUS * SOUL_SPLIT_RADIUS
        );

        if (mobs.isEmpty()) {
            return;
        }

        sharingDamage = true;
        try {
            for (Mob mob : mobs) {
                mob.hurtServer(serverWorld, damageSource, sharedDamage);
                serverWorld.sendParticles(ParticleTypes.SOUL, mob.getX(), mob.getY(0.5D), mob.getZ(), 8, 0.25D, 0.25D, 0.25D, 0.02D);
            }
        } finally {
            sharingDamage = false;
        }

        serverWorld.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.SOUL_ESCAPE.value(), player.getSoundSource(), 0.8F, 1.0F);
    }
}
