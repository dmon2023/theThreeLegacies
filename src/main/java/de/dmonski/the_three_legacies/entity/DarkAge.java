package de.dmonski.the_three_legacies.entity;

import de.dmonski.the_three_legacies.item.DamnedArmor;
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
    // Called on the server thread. Persist the result before announcing it, including
    // when several players reach the threshold in the same tick.
    static boolean finish(ServerPlayer p) {
        var path=Campaign.path(p);
        if (!p.isAlive() || p.isSpectator() || path.required==0) return false;
        var personal=Campaign.state(p);
        if (personal.getBooleanOr("complete_"+path.id,false) || !path.ready(p)) return false;
        var world=p.level().getServer().overworld();
        var global=Legend.data(world);
        boolean first=!global.getBooleanOr(AGE,false);
        boolean newPath=!global.getBooleanOr("finish_"+path.id,false);
        global.putBoolean("finish_"+path.id,true);
        if (first) {
            global.putBoolean(AGE,true);
            global.putBoolean(ThroneFinale.PENDING,true);
            global.putString("winner",p.getGameProfile().name());
            global.putString("winner_uuid",p.getUUID().toString());
            global.putString("winner_path",path.id);
            global.putString("era",path.id);
        }
        Legend.save(world,global);
        personal.putBoolean("complete_"+path.id,true);
        Campaign.save(p,personal);
        var players=world.getServer().getPlayerList();
        players.broadcastSystemMessage(Component.translatable(first ? "path.winner" : "path.completed",p.getName(),path.title()),false);
        if (newPath && !global.contains(ThroneFinale.PENDING) && !global.contains("ending") && Trials.open(world))
            players.broadcastSystemMessage(Component.translatable("path.portal"),false);
        for (var viewer:players.getPlayers()) {
            if (!first && viewer!=p) continue;
            viewer.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("path.transform."+path.id,p.getName())));
            viewer.connection.send(new ClientboundSetTitleTextPacket(Component.translatable(first ? "path.throne.title" : "path.done")
                    .withStyle(net.minecraft.ChatFormatting.GOLD)));
            viewer.level().playSound(null,viewer.blockPosition(),SoundEvents.WITHER_SPAWN,SoundSource.HOSTILE,1,.6f);
            viewer.level().sendParticles(ParticleTypes.SOUL,viewer.getX(),viewer.getY(),viewer.getZ(),90,3,.4,3,.15);
        }
        return true;
    }

    static void tick(ServerLevel world) {
        for (var p:world.getServer().getPlayerList().getPlayers()) finish(p);
        var tag=Legend.data(world);
        if (!tag.getBooleanOr(AGE,false) || tag.contains(ThroneFinale.PENDING)) return;
        String era=tag.getStringOr("era","soul");
        boolean peace=tag.getStringOr("ending","").equals("peace");
        long time=Math.floorMod(world.getOverworldClockTime(),24000L);
        if (!peace && era.equals("blood") && time<11990) {
            var clock=world.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.WORLD_CLOCK)
                    .getOrThrow(net.minecraft.world.clock.WorldClocks.OVERWORLD);
            if (!world.clockManager().getInstance(clock).isPaused()) world.clockManager().addTicks(clock,10);
        }
        boolean redMoon=era.equals("blood") && time>=12000 && Math.floorMod(world.getOverworldClockTime()/24000,3)==0;
        for (var p:world.getServer().getPlayerList().getPlayers()) {
            if (p.isSpectator() || !p.isAlive()) continue;
            if (era.equals("soul")) villageReaction(p);
            if (p.level()!=world || p.isCreative() || peace) continue;
            if (redMoon && p.tickCount%100<10) {
                p.sendSystemMessage(Component.translatable("path.redmoon"),true);
                world.sendParticles(new net.minecraft.core.particles.DustParticleOptions(0xCA001E,2),
                        p.getX(),p.getY()+5,p.getZ(),60,7,3,7,.01);
            }
            if (era.equals("bone") && p.tickCount%1800<10 && p.tickCount>=1800) {
                world.playSound(null,p.blockPosition(),SoundEvents.GENERIC_EXPLODE.value(),SoundSource.HOSTILE,2,.55f);
                world.sendParticles(ParticleTypes.CLOUD,p.getX(),p.getY(),p.getZ(),75,5,.25,5,.2);
                if (p.onGround()) { p.push(0,.45,0); p.syncVelocity=true; }
                Campaign.say(p,"quake");
            }
            if (world.isSpawningMonsters() && (era.equals("bone") || time>=13000 && time<=23000)
                    && p.tickCount%200<10 && world.getRandom().nextInt(redMoon ? 2 : 4)==0) haunt(world,p,era);
        }
    }

    static void villageReaction(ServerPlayer p) {
        if (p.isCreative() || !DamnedArmor.full(p)) {
            for (var golem:p.level().getEntitiesOfClass(IronGolem.class,p.getBoundingBox().inflate(24))) {
                if (golem.getTargetUnchecked()==p && golem.removeTag("the_three_legacies.curse_target")) golem.setTarget(null);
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
                golem.addTag("the_three_legacies.curse_target");
                golem.setTarget(p);
            }
        }
    }

    private static void haunt(ServerLevel level,ServerPlayer p,String era) {
        if (level.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(64),m -> m.entityTags().contains("the_three_legacies.damned")).size()>=4) return;
        double a=level.getRandom().nextDouble()*2*Math.PI;
        var pos=p.blockPosition().offset((int)(30*Math.cos(a)),0,(int)(30*Math.sin(a)));
        if (!level.hasChunkAt(pos)) return;
        pos=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,pos);
        if (!level.getFluidState(pos.below()).isEmpty() || !level.getBlockState(pos.below()).isSolid()
                || (!era.equals("bone") && level.getMaxLocalRawBrightness(pos)>7) || Math.abs(pos.getY()-p.getY())>18) return;
        if (era.equals("soul")) {
            spawnDamned(level,p,pos,level.getRandom().nextBoolean());
            return;
        }
        boolean titan=era.equals("bone");
        Mob creature=(titan ? EntityTypes.WITHER_SKELETON : EntityTypes.HUSK).create(level,EntitySpawnReason.NATURAL);
        if (creature==null) return;
        creature.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(pos));
        creature.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE).setBaseValue(titan ? 2 : 1);
        if (!level.noCollision(creature)) return;
        creature.addTag("the_three_legacies.damned");
        creature.addTag("the_three_legacies."+era);
        creature.setCustomName(Component.translatable("path.mob."+era));
        creature.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(titan ? Items.MACE : Items.IRON_SWORD));
        creature.setItemSlot(EquipmentSlot.HEAD,new ItemStack(titan ? Items.SKELETON_SKULL : Items.NETHERITE_HELMET));
        creature.addEffect(new MobEffectInstance(titan ? MobEffects.RESISTANCE : MobEffects.SPEED,12000,1));
        creature.setTarget(p);
        level.addFreshEntity(creature);
    }

    static void spawnDamned(ServerLevel level,ServerPlayer p,net.minecraft.core.BlockPos pos,boolean knight) {
        Mob mob=(knight ? EntityTypes.WITHER_SKELETON : EntityTypes.HUSK).create(level,EntitySpawnReason.NATURAL);
        if (mob==null) return;
        mob.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(pos));
        if (!level.noCollision(mob)) return;
        mob.addTag("the_three_legacies.damned");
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
