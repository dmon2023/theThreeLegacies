package de.dmonski.best_mod.entity;

import de.dmonski.best_mod.item.DamnedArmor;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.memory.*;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.*;
import net.minecraft.world.level.levelgen.Heightmap;

final class DarkAge {
    static void thunder(ServerLevel level) {
        var weather=level.getWeatherData();
        weather.setClearWeatherTime(0);
        weather.setRainTime(Math.max(weather.getRainTime(),1200));
        weather.setThunderTime(Math.max(weather.getThunderTime(),1200));
        weather.setRaining(true);
        weather.setThundering(true);
    }

    private static final String AGE = "age";
    static void tick(ServerLevel world) {
        var tag=Legend.data(world);
        boolean begun=tag.getBooleanOr(AGE,false);
        long time=Math.floorMod(world.getOverworldClockTime(),24000L);
        for (var p:world.getServer().getPlayerList().getPlayers()) {
            if (p.isSpectator() || !p.isAlive()) continue;
            if (!begun && DamnedArmor.full(p)) {
                begun=true;
                tag.putBoolean(AGE,true);
                Legend.save(world,tag);
                thunder(world);
                for (var viewer:world.getServer().getPlayerList().getPlayers()) {
                    viewer.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("legend.subtitle")));
                    viewer.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("legend.age")
                            .withStyle(net.minecraft.ChatFormatting.DARK_RED)));
                    viewer.sendSystemMessage(Component.translatable("legend.malakar"));
                    viewer.level().playSound(null,viewer.blockPosition(),SoundEvents.WITHER_SPAWN,SoundSource.HOSTILE,1,.6f);
                    viewer.level().sendParticles(ParticleTypes.SOUL,viewer.getX(),viewer.getY(),viewer.getZ(),90,3,.4,3,.15);
                }
            }
            if (begun) villageReaction(p);
            if (begun && p.level()==world && time>=13000 && time<=23000 && !p.isCreative()
                    && world.isSpawningMonsters() && p.tickCount%200<10 && world.getRandom().nextInt(4)==0) haunt(world,p);
        }
    }

    static void villageReaction(ServerPlayer p) {
        if (p.isCreative() || !DamnedArmor.full(p)) {
            for (var golem:p.level().getEntitiesOfClass(IronGolem.class,p.getBoundingBox().inflate(24))) {
                if (golem.getTargetUnchecked()==p && golem.removeTag("best_mod.curse_target")) golem.setTarget(null);
            }
            return;
        }
        var area=p.getBoundingBox().inflate(16);
        for (var villager:p.level().getEntitiesOfClass(Villager.class,area)) {
            var away=villager.position().subtract(p.position()).normalize().scale(10);
            villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET,new WalkTarget(villager.position().add(away),1.2f,2));
        }
        for (var golem:p.level().getEntitiesOfClass(IronGolem.class,area)) {
            if (golem.getType()==EntityTypes.IRON_GOLEM && golem.getTarget()!=p) {
                golem.addTag("best_mod.curse_target");
                golem.setTarget(p);
            }
        }
    }

    private static void haunt(ServerLevel level,ServerPlayer p) {
        if (level.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(64),m -> m.entityTags().contains("best_mod.damned")).size()>=4) return;
        double a=level.getRandom().nextDouble()*2*Math.PI;
        var pos=p.blockPosition().offset((int)(30*Math.cos(a)),0,(int)(30*Math.sin(a)));
        if (!level.hasChunkAt(pos)) return;
        pos=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,pos);
        if (!level.getFluidState(pos.below()).isEmpty() || !level.getBlockState(pos.below()).isSolid()
                || level.getMaxLocalRawBrightness(pos)>7 || Math.abs(pos.getY()-p.getY())>18) return;
        spawnDamned(level,p,pos,level.getRandom().nextBoolean());
    }

    static void spawnDamned(ServerLevel level,ServerPlayer p,net.minecraft.core.BlockPos pos,boolean knight) {
        Mob mob=(knight ? EntityTypes.WITHER_SKELETON : EntityTypes.HUSK).create(level,EntitySpawnReason.NATURAL);
        if (mob==null) return;
        mob.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(pos));
        if (!level.noCollision(mob)) return;
        mob.addTag("best_mod.damned");
        mob.setRemainingFireTicks(0);
        mob.setCustomName(Component.translatable(knight ? "legend.knight" : "legend.wraith"));
        mob.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(knight ? Items.IRON_SWORD : Items.IRON_AXE));
        mob.setItemSlot(EquipmentSlot.HEAD,new ItemStack(knight ? Items.CHAINMAIL_HELMET : Items.WITHER_SKELETON_SKULL));
        mob.addEffect(new MobEffectInstance(knight ? MobEffects.RESISTANCE : MobEffects.SPEED,12000,1));
        mob.setTarget(p);
        level.addFreshEntity(mob);
        level.sendParticles(ParticleTypes.SOUL,pos.getX(),pos.getY(),pos.getZ(),16,.4,1,.4,.06);
    }
}
