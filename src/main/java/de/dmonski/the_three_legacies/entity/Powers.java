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
    private static final AttachmentType<Boolean> HELD=AttachmentRegistry.create(Identifier.fromNamespaceAndPath("the_three_legacies","titan_jump"));

    private static void bonus(ServerPlayer p, Holder<Attribute> attribute,double amount) {
        var instance=p.getAttribute(attribute);
        if (instance==null) return;
        var old=instance.getModifier(TITAN);
        if (amount==0) {
            if (old!=null) instance.removeModifier(TITAN);
        } else if (old==null || old.amount()!=amount) {
            instance.addOrUpdateTransientModifier(new AttributeModifier(TITAN,amount,AttributeModifier.Operation.ADD_VALUE));
        }
    }

    static void tick(ServerPlayer p) {
        var path=Campaign.path(p);
        boolean bone=path==Legacy.BONE && path.full(p);
        boolean blood=path==Legacy.BLOOD && path.full(p);
        boolean awakened=(bone || blood) && path.essence(p)>=1000 && path.armed(p);
        boolean titan=bone && awakened;
        bonus(p,Attributes.SCALE,titan ? 1 : 0);
        bonus(p,Attributes.ENTITY_INTERACTION_RANGE,titan ? 2 : 0);
        bonus(p,Attributes.ARMOR_TOUGHNESS,bone ? (titan ? 12 : 5) : 0);
        if (path==Legacy.FREE && p.tickCount%40==0 && Campaign.state(p).getIntOr("pillars",0)==15) {
            for (var ally:p.level().players()) if (p.distanceToSqr(ally)<100)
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
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,240,0,true,false));
            p.addEffect(new MobEffectInstance(MobEffects.SPEED,30,awakened ? 2 : 0,true,false));
        } else p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,30,awakened ? 1 : 0,true,false));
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
