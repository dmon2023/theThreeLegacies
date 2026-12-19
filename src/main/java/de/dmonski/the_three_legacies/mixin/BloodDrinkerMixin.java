package de.dmonski.the_three_legacies.mixin;

import de.dmonski.the_three_legacies.item.BloodDrinkerItem;
import de.dmonski.the_three_legacies.item.Bonecrusher;
import de.dmonski.the_three_legacies.item.SoulDrinkerItem;
import de.dmonski.the_three_legacies.item.ModItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class BloodDrinkerMixin {
    @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
    private void checkPath(Entity target, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        Player p=(Player)(Object)this;
        if (!de.dmonski.the_three_legacies.entity.Campaign.allowed(p,p.getMainHandItem())) ci.cancel();
    }

    // The vanilla critical flag is computed after the attack charge check.
    @ModifyVariable(method = "attack", at = @At("STORE"), index = 9)
    private boolean legacyCritical(boolean critical) {
        var stack = ((Player)(Object)this).getMainHandItem();
        return critical || (stack.is(ModItems.SOULDRINKER)
                && SoulDrinkerItem.hasUpgrade(stack,SoulDrinkerItem.LEVEL_ALWAYS_CRIT))
                || (stack.getItem() instanceof Bonecrusher && Bonecrusher.power(stack) >= 40);
    }

    @ModifyVariable(method = "stabAttack", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float criticalStab(float damage, EquipmentSlot slot) {
        Player player = (Player)(Object)this;
        return BloodDrinkerItem.alwaysCrit(player.getItemBySlot(slot)) ? damage * 1.5F : damage;
    }

    @Inject(method = "stabAttack", at = @At("HEAD"), cancellable = true)
    private void disableShield(EquipmentSlot slot, Entity target, float damage, boolean hurt,
                               boolean knockback, boolean dismount, CallbackInfoReturnable<Boolean> result) {
        Player player = (Player)(Object)this;
        if (!de.dmonski.the_three_legacies.entity.Campaign.allowed(player,player.getItemBySlot(slot))) {
            result.setReturnValue(false);
            return;
        }
        if (hurt && !player.level().isClientSide() && target instanceof Player defender
                && defender.isBlocking() && BloodDrinkerItem.breaksShield(player.getItemBySlot(slot))) {
            defender.getCooldowns().addCooldown(defender.getUseItem(), 100);
            defender.stopUsingItem();
        }
    }

    @Inject(method = "stabAttack", at = @At("RETURN"))
    private void showCriticalHit(EquipmentSlot slot, Entity target, float damage, boolean hurt,
                                 boolean knockback, boolean dismount, CallbackInfoReturnable<Boolean> result) {
        Player player = (Player)(Object)this;
        if (hurt && result.getReturnValue() && BloodDrinkerItem.alwaysCrit(player.getItemBySlot(slot))) {
            player.crit(target);
        }
    }
}
