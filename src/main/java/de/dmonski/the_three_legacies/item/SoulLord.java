package de.dmonski.the_three_legacies.item;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.*;
import net.minecraft.core.particles.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;

final class SoulLord {
    private static final AttachmentType<Boolean> AWAKENED = AttachmentRegistry.create(
            id("awakened"), b -> b.persistent(Codec.BOOL).copyOnDeath());
    private static final AttachmentType<Integer> SCENE = AttachmentRegistry.create(id("scene"));
    private static final AttachmentType<Integer> PRESS = AttachmentRegistry.create(id("jump_press"));
    private static final AttachmentType<Boolean> HELD = AttachmentRegistry.create(id("jump_held"));
    private static final DustParticleOptions VIOLET = new DustParticleOptions(0xB63AFF, 1.4f);
    private static final DustParticleOptions BLACK = new DustParticleOptions(0x140D21, 1.8f);

    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath("the_three_legacies", path); }

    // Load persistent attachment types before the first player is deserialized.
    static void initialize() {}

    static void jump(ServerPlayer p, boolean unlocked) {
        boolean down = p.getLastClientInput().jump();
        boolean held = p.getAttachedOrElse(HELD, false);
        if (down != held) p.setAttached(HELD, down);
        if (!unlocked || p.isPassenger()) {
            p.removeAttached(PRESS);
            return;
        }
        if (!down || held) return;
        int previous = p.getAttachedOrElse(PRESS, -100);
        if (p.tickCount - previous > 8 || p.onGround()) {
            p.setAttached(PRESS, p.tickCount);
            return;
        }
        p.removeAttached(PRESS);
        Vec3 v = p.getDeltaMovement();
        // Ten blocks at level pitch. Gliding applies gravity before moving, normal jumps after.
        p.setDeltaMovement(v.x, p.isFallFlying() ? .789 : 1.344, v.z);
        p.syncVelocity = true;
        p.level().sendParticles(VIOLET, p.getX(), p.getY(), p.getZ(), 40, .45, .2, .45, .1);
    }

    static boolean tick(ServerPlayer p, boolean unlocked) {
        if (!unlocked || p.isSpectator() || !p.getInventory().contains(s -> s.is(ModItems.SOULDRINKER))) {
            p.removeAttached(SCENE);
            return false;
        }
        if (p.getAttachedOrElse(AWAKENED, false)) {
            if (p.tickCount % 4 == 0) wings(p, 1, false);
            return true;
        }
        int t = p.getAttachedOrElse(SCENE, 0);
        var level = p.level();
        if (t == 0) {
            p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 100, 0, true, false));
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0, true, false));
            level.playSound(null, p.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 2, .65f);
            for (var viewer : level.players()) {
                if (viewer.distanceToSqr(p) <= 1024 && !viewer.isSpectator())
                    viewer.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0, true, false));
            }
        }
        for (int i = 0; i < 6; i++) {
            double a = t * (.055 + t * .0016) + i * Math.PI / 3;
            double radius = 4 - t * .022;
            level.sendParticles(i % 2 == 0 ? BLACK : VIOLET,
                    p.getX()+radius*Math.cos(a), p.getY()+1+Math.sin(a*2), p.getZ()+radius*Math.sin(a),
                    3, .1, .1, .1, .01);
        }
        if (t >= 40 && t % 30 == 10) {
            var bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
            if (bolt != null) {
                bolt.setVisualOnly(true);
                bolt.setPos(p.position().add(4*Math.cos(t), 0, 4*Math.sin(t)));
                level.addFreshEntity(bolt);
            }
        }
        if (t >= 80) wings(p, Math.min(1, (t-80)/60.0), true);
        if (t == 159) {
            p.setAttached(AWAKENED, true);
            p.removeAttached(SCENE);
            for (var viewer : level.players()) {
                if (viewer.distanceToSqr(p) <= 1024) viewer.connection.send(new ClientboundSetTitleTextPacket(
                        Component.translatable("the_three_legacies.awake").withStyle(net.minecraft.ChatFormatting.DARK_PURPLE)));
            }
            level.playSound(null, p.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 3, .7f);
            for (var mob : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(9))) {
                if (!p.isAlliedTo(mob)) mob.push(mob.position().subtract(p.position()).normalize().scale(2).add(0, .6, 0));
            }
            level.sendParticles(VIOLET, p.getX(), p.getY(), p.getZ(), 240, 2, .4, 2, .4);
        } else p.setAttached(SCENE, t+1);
        return t >= 100;
    }

    private static void wings(ServerPlayer p, double spread, boolean scene) {
        double yaw = Math.toRadians(p.yBodyRot);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 1; i <= 16; i += scene ? 1 : 4) {
                double u = i / 16.0;
                double x = side * u * spread * (scene ? 3.8 : 1.45);
                double back = .35 + u * .55;
                double y = 1.35 + u * spread * (scene ? 2.2 : .6) + Math.sin(p.tickCount*.1)*u*.2;
                p.level().sendParticles(i % 3 == 0 ? VIOLET : BLACK,
                        p.getX()+x*Math.cos(yaw)+back*Math.sin(yaw), p.getY()+y,
                        p.getZ()+x*Math.sin(yaw)-back*Math.cos(yaw), scene ? 4 : 1, .04, scene ? .38*u : .06, .04, 0);
            }
        }
    }
}
