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

    private int nextStrike, nextSpecial, nextSummon, recoverUntil;
    private Vec3 marked;

    boolean busy(int t) { return marked!=null || t<recoverUntil; }

    void clear() {
        nextStrike=nextSpecial=nextSummon=recoverUntil=0;
        marked=null;
        shots.clear();
        storms.clear();
    }

    void tick(ServerLevel level, Sister s, ServerPlayer p, int t, boolean phase, float power, int fallen) {
        if (t==0) {
            nextStrike=s.delay(16);
            nextSpecial=s.delay(60);
            nextSummon=s.delay(90);
        }
        if (t==nextSpecial-20) {
            marked=p.position();
            level.playSound(null,p.blockPosition(),net.minecraft.sounds.SoundEvents.EVOKER_PREPARE_ATTACK,
                    net.minecraft.sounds.SoundSource.HOSTILE,1,1);
        }
        boolean special=t==nextSpecial;
        Vec3 impact=marked;
        if (marked!=null && t%2==0) {
            var dust=new DustParticleOptions(s.element.color,1.6f);
            for (int i=0;i<24;i++) {
                double a=i*Math.PI/12;
                level.sendParticles(dust,marked.x+3*Math.cos(a),marked.y+.25,marked.z+3*Math.sin(a),1,0,0,0,0);
            }
        }
        if (special) {
            marked=null;
            recoverUntil=t+30;
            nextSpecial=t+s.delay(100);
        }
        boolean strike=!busy(t) && t>=nextStrike;
        if (strike) nextStrike=t+s.delay((phase ? 32 : 46) - fallen);
        boolean summon=!busy(t) && t>=nextSummon;
        if (summon) nextSummon=t+s.delay(s.element==Element.WATER ? 180 : s.element==Element.FIRE ? 200 : 240);
        var aim = p.getEyePosition().subtract(s.getEyePosition()).normalize();
        if (strike || special) level.broadcastEntityEvent(s,Sister.CAST);
        if (s.element.path()!=Legacy.SOUL || !s.element.guardian()) {
            ancient(level,s,p,impact,phase,strike,special);
            return;
        }
        var target = special ? BlockPos.containing(impact) : p.blockPosition();
        switch (s.element) {
            case FIRE -> {
                if (strike) fireball(level,s,s.getEyePosition().add(aim.scale(1.5)),aim,phase ? 3 : 2);
                if (!busy(t) && t%8==0) ignite(level,s.blockPosition());
                if (special) {
                    for (int i=0;i<48;i++) {
                        double a = i*Math.PI/24;
                        ignite(level,target.offset((int)Math.round(5*Math.cos(a)),0,(int)Math.round(5*Math.sin(a))));
                    }
                    if (phase) for (int i=-2;i<=2;i++)
                        fireball(level,s,impact.add(2*i,14,level.getRandom().nextInt(7)-3),new Vec3(0,-1,0),2);
                }
                if (phase && summon) summon(level,EntityTypes.BLAZE,s,p);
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
                if (special) storms.add(new Storm(impact,t+(phase ? 85 : 55)));
                if (summon) summon(level,EntityTypes.DROWNED,s,p);
            }
            case WIND -> {
                if (strike) {
                    level.sendParticles(ParticleTypes.CLOUD,p.getX(),p.getY(),p.getZ(),40,1,.6,1,.15);
                    p.push(aim.x*power,.55,aim.z*power);
                    p.syncVelocity=true;
                    p.hurtServer(level,s.damageSources().mobAttack(s),7);
                }
                if (special) {
                    storms.add(new Storm(impact,t+75));
                    if (phase) {
                        DarkAge.thunder(level);
                        storms.add(new Storm(impact.add(4,0,2),t+90));
                        storms.add(new Storm(impact.add(-4,0,-2),t+90));
                        var bolt=EntityTypes.LIGHTNING_BOLT.create(level,EntitySpawnReason.TRIGGERED);
                        if (bolt!=null) {
                            bolt.setPos(impact);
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
                    level.explode(s,impact.x,impact.y-1,impact.z,2.5f,Level.ExplosionInteraction.TNT);
                    if (phase) {
                        for (int i=0;i<8;i++) {
                            double a=i*Math.PI/4;
                            var pos=target.offset((int)Math.round(3*Math.cos(a)),0,(int)Math.round(3*Math.sin(a)));
                            for (int h=-2;h<=i%3;h++) level.setBlockAndUpdate(pos.above(h),Blocks.AMETHYST_BLOCK.defaultBlockState());
                        }
                    }
                }
                if (phase && summon) summon(level,ModEntities.STONE_GOLEM,s,p);
            }
        }
        projectiles(level,s);
        storms.removeIf(storm -> storm.until<=t);
        for (var storm : storms) vortex(level,s,storm.center,t,phase);
    }

    private static void ancient(ServerLevel level,Sister boss,ServerPlayer p,Vec3 impact,
                                boolean phase,boolean strike,boolean special) {
        var dust=new DustParticleOptions(boss.element.color,1.4f);
        if (strike) {
            var ray=p.getEyePosition().subtract(boss.getEyePosition());
            if (ray.lengthSqr()<35*35 && boss.hasLineOfSight(p)) {
                for (int i=1;i<=16;i++) {
                    var v=boss.getEyePosition().add(ray.scale(i/16.0));
                    level.sendParticles(dust,v.x,v.y,v.z,3,.1,.1,.1,0);
                }
                p.hurtServer(level,boss.damageSources().mobAttack(boss),phase ? 9 : 6);
            }
        }
        if (!special) return;
        boolean inRange = p.distanceToSqr(impact)<=9;
        switch (boss.element) {
            case AURELIUS,ASTRALIS -> fireball(level,boss,impact.add(0,10,0),new Vec3(0,-1,0),2);
            case LUMINA -> { boss.healLimited(phase ? 14 : 8); if (inRange) p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,45)); }
            case CASSIAN -> { if (inRange) p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,70,2)); summon(level,EntityTypes.SKELETON,boss,p); }
            case SERAPHIEL -> {
                var bolt=EntityTypes.LIGHTNING_BOLT.create(level,EntitySpawnReason.TRIGGERED);
                if (bolt!=null) { bolt.setPos(impact); level.addFreshEntity(bolt); }
            }
            case CHRONOS -> {
                if (inRange) {
                    p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,80,3));
                    p.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE,80));
                }
            }
            case YMIRION -> {
                if (inRange) {
                    p.setTicksFrozen(180);
                    p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,80,1));
                }
            }
            case SERAPHINA,VALDRIAN -> {
                if (inRange && p.hurtServer(level,boss.damageSources().mobAttack(boss),8)) boss.healLimited(10);
                boss.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,35));
            }
            case MALAKAR,MORDAIN -> { summon(level,EntityTypes.WITHER_SKELETON,boss,p); if (inRange) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS,70)); }
            default -> {
                for (var victim:level.players()) if (!victim.isSpectator() && victim.distanceToSqr(impact)<=9) {
                    victim.push(0,.9,0);
                    victim.syncVelocity=true;
                    victim.hurtServer(level,boss.damageSources().mobAttack(boss),10);
                }
                if (phase) summon(level,ModEntities.STONE_GOLEM,boss,p);
            }
        }
    }

    private void projectiles(ServerLevel level, Sister s) {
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
                hit.ifPresent(p -> p.hurtServer(level,s.damageSources().mobAttack(s),rock ? 14 : 9));
                shots.remove(i);
            } else {
                if (rock) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.STONE.defaultBlockState()),
                        pos.x,pos.y,pos.z,30,.25,.25,.25,0);
                else level.sendParticles(new DustParticleOptions(s.element.color,1.3f),pos.x,pos.y,pos.z,12,.15,.15,.15,0);
                shots.set(i,new Shot(pos,shot.velocity,shot.life-1));
            }
        }
    }

    private static void vortex(ServerLevel level,Sister s,Vec3 center,int t,boolean phase) {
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
            if (t%20==0) player.hurtServer(level,s.damageSources().mobAttack(s),4);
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
        String tag="the_three_legacies.minion."+s.getUUID();
        if (level.getEntitiesOfClass(Mob.class,s.getBoundingBox().inflate(64),
                m -> m.isAlive() && m.entityTags().contains(tag)).size()>=s.minionLimit()) return;
        var mob=type.create(level,EntitySpawnReason.TRIGGERED);
        if (mob==null) return;
        mob.setPos(s.position().add(2,0,0));
        mob.addTag(tag);
        mob.setTarget(p);
        if (s.element==Element.EARTH) mob.setPersistenceRequired();
        level.addFreshEntity(mob);
    }
}
