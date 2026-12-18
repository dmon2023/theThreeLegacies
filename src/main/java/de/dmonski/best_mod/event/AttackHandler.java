package de.dmonski.best_mod.event;

import de.dmonski.best_mod.item.ModItems;
import de.dmonski.best_mod.item.SoulDrinkerItem;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.FishEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypeFilter;

import java.util.List;

public class AttackHandler {
    private static final double SOUL_SPLIT_RADIUS = 6.0D;

    private static boolean sharingDamage = false;

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (!world.isClient
                && stack.isOf(ModItems.SOULDRINKER)
                && SoulDrinkerItem.hasUpgrade(stack, SoulDrinkerItem.LEVEL_SHIELD_BREAK)
                && entity instanceof PlayerEntity targetPlayer
                && targetPlayer.isBlocking()) {
                targetPlayer.disableShield();
            }

            return ActionResult.PASS;
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((LivingEntity entity, DamageSource damageSource, float amount) -> {
            if (!sharingDamage
                && amount > 0.0F
                && damageSource.getSource() instanceof ServerPlayerEntity player
                && damageSource.getAttacker() == player) {
                ItemStack stack = player.getMainHandStack();
                if (stack.isOf(ModItems.SOULDRINKER) && SoulDrinkerItem.hasUpgrade(stack, SoulDrinkerItem.LEVEL_SOUL_SPLIT)) {
                    shareDamageWithNearbyMobs(player, entity, damageSource, amount * 0.5F);
                }
            }

            return true;
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((LivingEntity entity, DamageSource damageSource) -> {
            Entity attacker = damageSource.getAttacker();
            if (attacker instanceof ServerPlayerEntity player) {
                ItemStack stack = player.getMainHandStack();
                if (stack.isOf(ModItems.SOULDRINKER) && !(entity instanceof FishEntity)) {
                    SoulDrinkerItem.addKill(stack, player.getWorld().getRegistryManager());
                }
            }
        });
    }

    private static void shareDamageWithNearbyMobs(ServerPlayerEntity player, LivingEntity target, DamageSource damageSource, float sharedDamage) {
        if (!(player.getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }

        List<MobEntity> mobs = serverWorld.getEntitiesByType(
            TypeFilter.instanceOf(MobEntity.class),
            target.getBoundingBox().expand(SOUL_SPLIT_RADIUS),
            mob -> mob.isAlive()
                && mob != target
                && mob.squaredDistanceTo(target) <= SOUL_SPLIT_RADIUS * SOUL_SPLIT_RADIUS
        );

        if (mobs.isEmpty()) {
            return;
        }

        sharingDamage = true;
        try {
            for (MobEntity mob : mobs) {
                mob.damage(damageSource, sharedDamage);
                serverWorld.spawnParticles(ParticleTypes.SOUL, mob.getX(), mob.getBodyY(0.5D), mob.getZ(), 8, 0.25D, 0.25D, 0.25D, 0.02D);
            }
        } finally {
            sharingDamage = false;
        }

        serverWorld.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PARTICLE_SOUL_ESCAPE, player.getSoundCategory(), 0.8F, 1.0F);
    }
}
