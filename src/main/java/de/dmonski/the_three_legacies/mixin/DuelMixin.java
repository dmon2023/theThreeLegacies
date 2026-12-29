package de.dmonski.the_three_legacies.mixin;

import de.dmonski.the_three_legacies.entity.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class DuelMixin {
    // Scale direct hits and vanilla projectiles/explosions attributed to the boss exactly once.
    @org.spongepowered.asm.mixin.injection.ModifyVariable(method="hurtServer",at=@At("HEAD"),argsOnly=true)
    private float bossDamage(float amount, net.minecraft.server.level.ServerLevel level, DamageSource source, float raw) {
        if ((Object)this instanceof ServerPlayer && source.getEntity() instanceof Sister boss)
            return amount * boss.attackPower();
        return amount;
    }

    @Inject(method="checkTotemDeathProtection",at=@At("HEAD"),cancellable=true)
    private void noResurrection(DamageSource source,CallbackInfoReturnable<Boolean> result) {
        if ((Object)this instanceof ServerPlayer p && ThroneFinale.inHall(p.level())) result.setReturnValue(false);
    }
    @Inject(method="tick",at=@At("HEAD"),cancellable=true)
    private void expireSwarm(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if ((Object)this instanceof net.minecraft.world.entity.ambient.Bat bat && bat.tickCount>=100
                && bat.level() instanceof net.minecraft.server.level.ServerLevel
                && bat.entityTags().contains("the_three_legacies.rescue_bat")) {
            bat.discard();
            ci.cancel();
        }
    }

    // Limit only legacy attacks, after armor penetration and before resistance.
    @Inject(method="getDamageAfterArmorAbsorb",at=@At("RETURN"),cancellable=true)
    private void balanceDuel(DamageSource source,float raw,CallbackInfoReturnable<Float> result) {
        if (!((Object)this instanceof ServerPlayer victim)
                || !(source.getEntity() instanceof ServerPlayer attacker) || attacker==victim) return;
        if (source.getDirectEntity()!=null && source.getDirectEntity().entityTags().contains("the_three_legacies.soul_fireball")) {
            result.setReturnValue(Powers.duelDamage(Legacy.SOUL,victim,result.getReturnValueF()));
            return;
        }
        if (source.getDirectEntity()!=attacker || source.is(net.minecraft.world.damagesource.DamageTypes.THORNS)) return;
        var weapon=source.getWeaponItem();
        if (weapon==null || weapon.isEmpty()) weapon=attacker.getMainHandItem();
        Legacy path=weapon==null ? null : Legacy.of(weapon);
        if (path==null || !weapon.is(path.weapon()) || Campaign.path(attacker)!=path) return;
        result.setReturnValue(Powers.duelDamage(path,victim,result.getReturnValueF()));
    }
}
