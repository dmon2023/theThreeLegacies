package de.dmonski.the_three_legacies.entity;

import net.fabricmc.fabric.api.attachment.v1.*;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.ItemStack;

public final class Powers {
    private static final Identifier TITAN=Identifier.fromNamespaceAndPath("the_three_legacies","titan");
    private static final AttachmentType<Long> READY=AttachmentRegistry.create(Identifier.fromNamespaceAndPath("the_three_legacies","next_power"));
    private static final AttachmentType<Long> DODGE=AttachmentRegistry.create(Identifier.fromNamespaceAndPath("the_three_legacies","mist_dodge"));
    private static final AttachmentType<Boolean> HELD=AttachmentRegistry.create(Identifier.fromNamespaceAndPath("the_three_legacies","titan_jump"));

    private static void bonus(ServerPlayer p, Holder<Attribute> attribute,double amount) {
        bonus(p,attribute,amount,TITAN);
    }

    private static void bonus(ServerPlayer p, Holder<Attribute> attribute,double amount,Identifier id) {
        var instance=p.getAttribute(attribute);
        if (instance==null) return;
        var old=instance.getModifier(id);
        if (amount==0) {
            if (old!=null) instance.removeModifier(id);
        } else if (old==null || old.amount()!=amount) {
            instance.addOrUpdateTransientModifier(new AttributeModifier(id,amount,AttributeModifier.Operation.ADD_VALUE));
        }
    }

    private static final Identifier TUR_TUR=Identifier.fromNamespaceAndPath("the_three_legacies","tur_tur_resistance");

    static void wandererBoost(ServerPlayer p,boolean resisting) {
        boolean active=resisting && Campaign.path(p)==Legacy.FREE && ThroneFinale.inHall(p.level()) && !p.isSpectator();
        float max=p.getMaxHealth();
        bonus(p,Attributes.MAX_HEALTH,active ? 8 : 0,TUR_TUR);
        bonus(p,Attributes.ARMOR,active ? 6 : 0,TUR_TUR);
        bonus(p,Attributes.ATTACK_DAMAGE,active ? 4 : 0,TUR_TUR);
        if (p.isAlive() && max!=p.getMaxHealth())
            p.setHealth(Math.min(p.getMaxHealth(),p.getHealth()+Math.max(0,p.getMaxHealth()-max)));
    }

    public static float duelDamage(Legacy attack,ServerPlayer victim,float damage) {
        Legacy defense=Campaign.path(victim);
        boolean counter=(attack==Legacy.SOUL && defense==Legacy.BONE
                || attack==Legacy.BONE && defense==Legacy.BLOOD
                || attack==Legacy.BLOOD && defense==Legacy.SOUL) && defense.full(victim);
        float cap=switch(attack) {
            case BONE -> 14;
            case BLOOD -> 9;
            default -> 11;
        };
        return Math.min(cap,damage*.60f)*(counter ? 1.15f : 1);
    }

    static boolean dodge(ServerPlayer p) {
        if (p.getAttachedOrElse(DODGE,0L)<=p.level().getLevelData().getGameTime() || !Legacy.BLOOD.full(p)) return false;
        p.removeAttached(DODGE);
        p.level().sendParticles(ParticleTypes.SMOKE,p.getX(),p.getY(.5),p.getZ(),40,.35,.6,.35,.04);
        return true;
    }

    public static boolean sunlit(ServerPlayer p) {
        var world=p.level();
        return world.dimension()==net.minecraft.world.level.Level.OVERWORLD && world.isBrightOutside()
                && !world.isRaining() && world.canSeeSky(p.blockPosition()) && !p.isInWater();
    }

    public static int hearts(Legacy path,int n) {
        if (path==Legacy.BLOOD) return n>=1000 ? 10 : n>=500 ? 8 : n>=250 ? 6 : n>=100 ? 4 : n>=50 ? 3 : n>=25 ? 2 : n>=10 ? 1 : 0;
        if (path==Legacy.BONE) return n>=1000 ? 30 : n>=500 ? 22 : n>=250 ? 15 : n>=100 ? 10 : n>=50 ? 7 : n>=25 ? 4 : n>=10 ? 2 : 0;
        return 0;
    }

    static void tick(ServerPlayer p) {
        var path=Campaign.path(p);
        boolean bone=path==Legacy.BONE && path.full(p);
        boolean blood=path==Legacy.BLOOD && path.full(p);
        int n=(bone || blood) ? path.essence(p) : 0;
        boolean awakened=n>=1000 && path.armed(p);
        boolean titan=bone && awakened;
        bonus(p,Attributes.SCALE,titan ? 1 : 0);
        bonus(p,Attributes.ENTITY_INTERACTION_RANGE,titan ? 2 : 0);
        bonus(p,Attributes.ARMOR_TOUGHNESS,bone ? (titan ? 12 : 5) : 0);
        if (path==Legacy.FREE && p.tickCount%40==0 && Campaign.state(p).getIntOr("pillars",0)==15) {
            for (var ally:p.level().players()) if (p.distanceToSqr(ally)<100 && (!ThroneFinale.inHall(p.level()) || ally==p))
                ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION,65,0,true,false));
        }
        if (!bone && !blood) return;
        if (bone) {
            boolean jump=p.getLastClientInput().jump();
            if (jump && !p.getAttachedOrElse(HELD,false) && !p.isPassenger() && (p.onGround() || p.getDeltaMovement().y>.25)) {
                p.setDeltaMovement(p.getDeltaMovement().x,titan ? 1.65 : 1.1,p.getDeltaMovement().z);
                p.syncVelocity=true;
            }
            p.setAttached(HELD,jump);
        }
        if (p.tickCount%10!=0) return;
        if (blood) {
            if (n>=10) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,240,0,true,false));
            if (!sunlit(p)) p.addEffect(new MobEffectInstance(MobEffects.SPEED,30,awakened ? 2 : n>=100 ? 1 : 0,true,false));
        } else {
            p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,30,0,true,false));
            if (n>=25) p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,30,awakened ? 1 : 0,true,false));
            if (n>=50 && p.tickCount%100==0) p.heal(1);
        }
        if (path.essence(p)>=250) p.addEffect(new MobEffectInstance(MobEffects.STRENGTH,30,awakened ? 1 : 0,true,false));
        if (!awakened) return;
        var dust=new DustParticleOptions(blood ? 0xD01442 : 0xFFCA61,1.3f);
        for (int side : new int[]{-1,1}) for (int i=0;i<8;i++) {
            double u=i*.18;
            double a=Math.toRadians(p.yBodyRot);
            double x=side*(.35+u), y=blood ? 1.3+Math.sin(u*2+p.tickCount*.12)*.55 : 3.2-u;
            p.level().sendParticles(dust,p.getX()+x*Math.cos(a)+.5*Math.sin(a),p.getY()+y,
                    p.getZ()+x*Math.sin(a)-.5*Math.cos(a),4,.15,.18,.15,0);
        }
    }

    // Walk the collision box along the sight line. Never cross a wall or land in midair.
    private static void blink(ServerPlayer p,int range) {
        var world=p.level();
        var direction=p.getLookAngle().multiply(1,0,1).normalize();
        var destination=p.position();
        for (int step=1;step<=range*4;step++) {
            var offset=direction.scale(step*.25);
            var box=p.getBoundingBox().move(offset);
            if (!world.noCollision(p,box) || !world.getWorldBorder().isWithinBounds(box)) break;
            var point=p.position().add(offset);
            var pos=net.minecraft.core.BlockPos.containing(point);
            if (WandererVisits.safe(world,pos) && !world.noCollision(p,box.move(0,-.15,0))) destination=point;
        }
        p.teleportTo(destination.x,destination.y,destination.z);
    }

    public static void activate(ServerPlayer p) {
        var path=Campaign.path(p);
        if (p.isSpectator() || !p.isAlive() || !path.full(p) || path==Legacy.SOUL) {
            Campaign.say(p,"need_set"); return;
        }
        long now=p.level().getLevelData().getGameTime();
        if (now<p.getAttachedOrElse(READY,0L)) { Campaign.say(p,"cooldown"); return; }
        p.setAttached(READY,now+240);
        boolean blood=path==Legacy.BLOOD;
        boolean lord=path.ready(p);
        if (blood) {
            if (path.essence(p)>=50) p.setAttached(DODGE,now+40);
            if (path.essence(p)>=100) blink(p,lord ? 10 : 6);
            p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,120,0,false,false));
            p.addEffect(new MobEffectInstance(MobEffects.SPEED,120,3,false,false));
        }
        for (var mob:p.level().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(lord ? 10 : 6))) {
            if (p.isAlliedTo(mob) || mob instanceof Scheinriese) continue;
            if (blood) {
                if (mob.getTarget()==p) mob.setTarget(null);
                mob.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,100,2));
            } else {
                mob.hurtServer(p.level(),p.damageSources().playerAttack(p),lord ? 25 : 12);
                mob.push(0,.8,0);
            }
        }
        p.level().sendParticles(new DustParticleOptions(blood ? 0xCF103A : 0xE2B565,2.4f),
                p.getX(),p.getY(.4),p.getZ(),210,3,.8,3,.1);
    }
}
