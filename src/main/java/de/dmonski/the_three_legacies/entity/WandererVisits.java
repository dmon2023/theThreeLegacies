package de.dmonski.the_three_legacies.entity;

import com.mojang.serialization.Codec;
import de.dmonski.the_three_legacies.item.ModItems;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class WandererVisits {
    private static final AttachmentType<Boolean> GIFT = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath("the_three_legacies","wanderer_gift"), b -> b.persistent(Codec.BOOL).copyOnDeath());
    private static final AttachmentType<Long> LAST_CALL = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath("the_three_legacies","wanderer_call"), b -> b.persistent(Codec.LONG).copyOnDeath());
    static final DustParticleOptions GOLD = new DustParticleOptions(0xFFD04A, 1.4f);
    static final int VISIT_TICKS = 5 * 60 * 20;
    private static final int SEPARATION = 150;

    static boolean night(long time) {
        return Math.floorMod(time, 24000L) >= 12000;
    }

    static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 100 != 0) return;
            var world = server.overworld();
            if (!night(world.getOverworldClockTime())) return;
            for (var player : world.players()) tryDesertVisit(player);
        });
    }

    static boolean tryDesertVisit(ServerPlayer player) {
        var world = player.level();
        return world.dimension() == Level.OVERWORLD && night(world.getOverworldClockTime())
                && !player.isSpectator() && player.isAlive()
                && world.getBiome(player.blockPosition()).is(Biomes.DESERT)
                && nearby(world, player.position()) == null && appear(player, false);
    }

    static void gift(ServerPlayer p) {
        if (p.getAttachedOrElse(GIFT,false)) return;
        int slot = p.getInventory().getFreeSlot();
        if (slot < 0) {
            p.sendSystemMessage(Component.translatable("wanderer.full"));
            return;
        }
        p.getInventory().setItem(slot, new ItemStack(ModItems.WANDERER_LANTERN));
        p.setAttached(GIFT,true);
        p.sendSystemMessage(Component.translatable("wanderer.gift"));
    }

    public static void call(ServerPlayer p) {
        var world = p.level();
        long time = world.getOverworldClockTime();
        long day = Math.floorDiv(time, 24000L);
        if (world.dimension() != Level.OVERWORLD || !night(time)) {
            p.sendSystemMessage(Component.translatable("wanderer.night"), true);
        } else if (p.getAttachedOrElse(LAST_CALL,Long.MIN_VALUE) == day) {
            p.sendSystemMessage(Component.translatable("wanderer.used"), true);
        } else {
            var guide = nearby(world, p.position());
            if (guide != null) {
                p.sendSystemMessage(Component.translatable("wanderer.near",guide.getBlockX(),guide.getBlockY(),guide.getBlockZ()));
            } else if (appear(p, true)) {
                p.setAttached(LAST_CALL, day);
            } else {
                p.sendSystemMessage(Component.translatable("wanderer.blocked"), true);
            }
        }
    }

    private static Scheinriese nearby(ServerLevel world, Vec3 point) {
        var area = AABB.ofSize(point, SEPARATION*2, world.getHeight()*2, SEPARATION*2);
        for (var guide : world.getEntitiesOfClass(Scheinriese.class, area)) {
            double x=guide.getX()-point.x, z=guide.getZ()-point.z;
            if (guide.isAlive() && x*x+z*z <= SEPARATION*SEPARATION) return guide;
        }
        return null;
    }

    private static boolean appear(ServerPlayer p, boolean called) {
        var world = p.level();
        var random = world.getRandom();
        for (int attempt=0; attempt<48; attempt++) {
            double angle = random.nextDouble()*2*Math.PI;
            double radius = called ? 3+random.nextDouble()*3 : 31+random.nextDouble()*28;
            int x = (int)Math.floor(p.getX()+Math.cos(angle)*radius);
            int z = (int)Math.floor(p.getZ()+Math.sin(angle)*radius);
            if (!world.hasChunk(x >> 4,z >> 4)) continue;
            int y = called ? p.getBlockY() : world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
            for (int offset : called ? CALL_HEIGHTS : SURFACE) {
                var pos = new BlockPos(x,y+offset,z);
                if (!world.getWorldBorder().isWithinBounds(pos) || !safe(world,pos)) continue;
                if (!called && (!world.getBiome(pos).is(Biomes.DESERT) || !world.canSeeSky(pos))) continue;
                var point = Vec3.atBottomCenterOf(pos);
                if (nearby(world,point) != null) continue;
                var guide = ModEntities.SCHEINRIESE.create(world,EntitySpawnReason.TRIGGERED);
                if (guide == null) return false;
                guide.setPos(point);
                if (!world.noCollision(guide)) continue;
                if (called) guide.visitUntil(world.getLevelData().getGameTime()+VISIT_TICKS);
                if (!world.addFreshEntity(guide)) return false;
                for (var viewer : world.players()) {
                    if (viewer.distanceToSqr(guide)<=100*100)
                        viewer.sendSystemMessage(Component.translatable(called ? "wanderer.called" : "wanderer.arrival"));
                }
                world.sendParticles(GOLD,guide.getX(),guide.getY(.5),guide.getZ(),40,.35,.7,.35,.03);
                world.playSound(null,pos,ModEntities.TUR_TUR,SoundSource.NEUTRAL,4,1);
                return true;
            }
        }
        return false;
    }

    private static final int[] CALL_HEIGHTS = {0,1,-1,2,-2};
    private static final int[] SURFACE = {0};

    static boolean safe(ServerLevel world, BlockPos pos) {
        return world.isEmptyBlock(pos) && world.isEmptyBlock(pos.above())
                && world.getBlockState(pos.below()).isFaceSturdy(world,pos.below(),Direction.UP);
    }
}
