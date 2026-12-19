package de.dmonski.the_three_legacies.entity;

import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.projectile.arrow.*;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.Vec3;

final class ElementalMagic {
    private record Shot(Vec3 pos, Vec3 velocity, int life) {}
    private record Storm(Vec3 center, int until) {}
    private final ArrayList<Shot> shots = new ArrayList<>();
    private final ArrayList<Storm> storms = new ArrayList<>();

    void clear() {
        shots.clear();
        storms.clear();
    }

    void tick(ServerLevel level, Sister s, ServerPlayer p, int t, boolean phase, float power, int fallen) {
        int interval = (phase ? 32 : 46) - 3*fallen;
        var aim = p.getEyePosition().subtract(s.getEyePosition()).normalize();
        var target = p.blockPosition();
        boolean strike = t%interval==0;
        boolean special = t%100==40;
        if (strike || special) level.broadcastEntityEvent(s,Sister.CAST);
        if (s.element.path()!=Legacy.SOUL || !s.element.guardian()) {
            ancient(level,s,p,t,phase,power,strike,special);
            return;
        }
        switch (s.element) {
            case FIRE -> {
                if (strike) fireball(level,s,s.getEyePosition().add(aim.scale(1.5)),aim,phase ? 3 : 2);
                if (t%8==0) ignite(level,s.blockPosition());
                if (special) {
                    for (int i=0;i<48;i++) {
                        double a = i*Math.PI/24;
                        ignite(level,target.offset((int)Math.round(5*Math.cos(a)),0,(int)Math.round(5*Math.sin(a))));
                    }
                    if (phase) for (int i=-2;i<=2;i++)
                        fireball(level,s,p.position().add(2*i,14,level.getRandom().nextInt(7)-3),new Vec3(0,-1,0),2);
                }
                if (phase && t%200==70) summon(level,EntityTypes.BLAZE,s,p);
            }
            case WATER -> {
                if (strike) {
                    shots.add(new Shot(s.getEyePosition(),aim.scale(1.2),45));
                    if (phase) {
                        var spear = new ThrownTrident(level,s,new ItemStack(Items.TRIDENT));
                        spear.pickup=AbstractArrow.Pickup.DISALLOWED;
                        spear.shoot(aim.x,aim.y,aim.z,2.1f,1);
                        level.addFreshEntity(spear);
                    }
                }
                if (special) storms.add(new Storm(s.position(),t+(phase ? 85 : 55)));
                if (t%180==80) summon(level,EntityTypes.DROWNED,s,p);
            }
            case WIND -> {
                if (strike) {
                    level.sendParticles(ParticleTypes.CLOUD,p.getX(),p.getY(),p.getZ(),40,1,.6,1,.15);
                    p.push(aim.x*power,.55,aim.z*power);
                    p.syncVelocity=true;
                    p.hurtServer(level,s.damageSources().mobAttack(s),7*power);
                }
                if (special) {
                    storms.add(new Storm(p.position(),t+75));
                    if (phase) {
                        DarkAge.thunder(level);
                        storms.add(new Storm(p.position().add(4,0,2),t+90));
                        storms.add(new Storm(p.position().add(-4,0,-2),t+90));
                        var bolt=EntityTypes.LIGHTNING_BOLT.create(level,EntitySpawnReason.TRIGGERED);
                        if (bolt!=null) {
                            bolt.setPos(p.position());
                            level.addFreshEntity(bolt);
                        }
                    }
                }
            }
            case EARTH -> {
                if (strike) shots.add(new Shot(s.getEyePosition(),aim.scale(.85),60));
                if (special) {
                    var wall = BlockPos.containing(s.position().add(aim.scale(3)));
                    for (int i=-2;i<=2;i++) for (int h=0;h<4;h++) {
                        var pos = Math.abs(aim.x)>Math.abs(aim.z) ? wall.offset(0,h,i) : wall.offset(i,h,0);
                        if (level.isEmptyBlock(pos)) level.setBlockAndUpdate(pos,Blocks.STONE.defaultBlockState());
                    }
                    level.explode(s,p.getX(),p.getY()-1,p.getZ(),2.5f,Level.ExplosionInteraction.TNT);
                    if (phase) {
                        for (int i=0;i<8;i++) {
                            double a=i*Math.PI/4;
                            var pos=target.offset((int)Math.round(3*Math.cos(a)),0,(int)Math.round(3*Math.sin(a)));
                            for (int h=-2;h<=i%3;h++) level.setBlockAndUpdate(pos.above(h),Blocks.AMETHYST_BLOCK.defaultBlockState());
                        }
                    }
                }
                if (phase && t%240==90) summon(level,ModEntities.STONE_GOLEM,s,p);
            }
        }
        projectiles(level,s,power);
        storms.removeIf(storm -> storm.until<=t);
        for (var storm : storms) vortex(level,s,storm.center,t,phase,power);
    }

    private static void ancient(ServerLevel level,Sister boss,ServerPlayer p,int tick,
                                boolean phase,float power,boolean strike,boolean special) {
        var dust=new DustParticleOptions(boss.element.color,1.4f);
        if (strike) {
            var ray=p.getEyePosition().subtract(boss.getEyePosition());
            if (ray.lengthSqr()<35*35 && boss.hasLineOfSight(p)) {
                for (int i=1;i<=16;i++) {
                    var v=boss.getEyePosition().add(ray.scale(i/16.0));
                    level.sendParticles(dust,v.x,v.y,v.z,3,.1,.1,.1,0);
                }
                p.hurtServer(level,boss.damageSources().mobAttack(boss),(phase ? 9 : 6)*power);
            }
        }
        if (tick%100>=20 && tick%100<=40) {
            double radius=4+(40-tick%100)*.3;
            for (int i=0;i<16;i++) {
                double a=i*Math.PI/8;
                level.sendParticles(dust,boss.getX()+radius*Math.cos(a),boss.getY()+.25,
                        boss.getZ()+radius*Math.sin(a),2,.15,.25,.15,0);
            }
        }
        if (!special) return;
        switch (boss.element) {
            case AURELIUS,ASTRALIS -> fireball(level,boss,p.position().add(0,10,0),new Vec3(0,-1,0),2);
            case LUMINA -> { boss.heal(phase ? 14 : 8); p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,45)); }
            case CASSIAN -> { p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,70,2)); summon(level,EntityTypes.SKELETON,boss,p); }
            case SERAPHIEL -> {
                var bolt=EntityTypes.LIGHTNING_BOLT.create(level,EntitySpawnReason.TRIGGERED);
                if (bolt!=null) { bolt.setPos(p.position()); level.addFreshEntity(bolt); }
            }
            case CHRONOS -> { p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,80,3)); p.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE,80)); }
            case YMIRION -> { p.setTicksFrozen(180); p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,80,1)); }
            case SERAPHINA,VALDRIAN -> {
                if (p.hurtServer(level,boss.damageSources().mobAttack(boss),8*power)) boss.heal(10);
                boss.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,35));
            }
            case MALAKAR,MORDAIN -> { summon(level,EntityTypes.WITHER_SKELETON,boss,p); p.addEffect(new MobEffectInstance(MobEffects.DARKNESS,70)); }
            default -> {
                for (var victim:level.players()) if (!victim.isSpectator() && victim.distanceToSqr(boss)<100) {
                    victim.push(0,.9,0);
                    victim.syncVelocity=true;
                    victim.hurtServer(level,boss.damageSources().mobAttack(boss),10*power);
                }
                if (phase) summon(level,ModEntities.STONE_GOLEM,boss,p);
            }
        }
    }

    private void projectiles(ServerLevel level, Sister s, float power) {
        boolean rock=s.element==Element.EARTH;
        for (int i=shots.size()-1;i>=0;i--) {
            var shot=shots.get(i);
            var pos=shot.pos.add(shot.velocity);
            var hit=level.players().stream().filter(p -> !p.isSpectator() && p.getBoundingBox().inflate(.75).contains(pos)).findFirst();
            if (shot.life<=0 || !level.hasChunkAt(BlockPos.containing(pos))) {
                shots.remove(i);
                continue;
            }
            if (hit.isPresent() || !level.getBlockState(BlockPos.containing(pos)).getCollisionShape(level,BlockPos.containing(pos)).isEmpty()) {
                if (rock) level.explode(s,pos.x,pos.y,pos.z,2,Level.ExplosionInteraction.TNT);
                hit.ifPresent(p -> p.hurtServer(level,s.damageSources().mobAttack(s),power*(rock ? 14 : 9)));
                shots.remove(i);
            } else {
                if (rock) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.STONE.defaultBlockState()),
                        pos.x,pos.y,pos.z,30,.25,.25,.25,0);
                else level.sendParticles(new DustParticleOptions(s.element.color,1.3f),pos.x,pos.y,pos.z,12,.15,.15,.15,0);
                shots.set(i,new Shot(pos,shot.velocity,shot.life-1));
            }
        }
    }

    private static void vortex(ServerLevel level,Sister s,Vec3 center,int t,boolean phase,float power) {
        boolean water=s.element==Element.WATER;
        double radius=water && phase ? 9 : 5;
        for (int i=0;i<12;i++) {
            double a=t*.3+i*1.1;
            double r=radius*(i+1)/14;
            var at=center.add(r*Math.cos(a),i*.4,r*Math.sin(a));
            level.sendParticles(water ? ParticleTypes.BUBBLE : ParticleTypes.CLOUD,at.x,at.y,at.z,3,.25,.3,.25,.02);
        }
        if (t%4!=0) return;
        for (var player:level.players()) {
            if (player.isSpectator() || player.distanceToSqr(center)>radius*radius) continue;
            Vec3 d=center.subtract(player.position()).normalize();
            player.push(d.x*.4-d.z*.23,water ? d.y*.35 : .32,d.z*.4+d.x*.23);
            player.syncVelocity=true;
            if (t%20==0) player.hurtServer(level,s.damageSources().mobAttack(s),4*power);
        }
    }

    private static void ignite(ServerLevel level, BlockPos p) {
        if (level.isEmptyBlock(p) && Blocks.FIRE.defaultBlockState().canSurvive(level,p))
            level.setBlockAndUpdate(p,Blocks.FIRE.defaultBlockState());
    }

    private static void fireball(ServerLevel level,Sister s,Vec3 pos,Vec3 direction,int strength) {
        var ball=new LargeFireball(level,s,direction,strength);
        ball.setPos(pos);
        level.addFreshEntity(ball);
    }

    private static void summon(ServerLevel level,EntityType<? extends Mob> type,Sister s,ServerPlayer p) {
        if (level.getEntitiesOfClass(Mob.class,s.getBoundingBox().inflate(40),
                m -> m.getType()==type).size()>=4) return;
        var mob=type.create(level,EntitySpawnReason.TRIGGERED);
        if (mob==null) return;
        mob.setPos(s.position().add(2,0,0));
        mob.setTarget(p);
        if (s.element==Element.EARTH) mob.setPersistenceRequired();
        level.addFreshEntity(mob);
    }
}
