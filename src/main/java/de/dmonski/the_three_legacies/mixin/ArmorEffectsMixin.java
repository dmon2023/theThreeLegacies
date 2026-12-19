package de.dmonski.the_three_legacies.mixin;

import de.dmonski.the_three_legacies.item.DamnedArmor;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class ArmorEffectsMixin {
    @Inject(method = "canBeAffected", at = @At("HEAD"), cancellable = true)
    private void preventDebuff(MobEffectInstance effect, CallbackInfoReturnable<Boolean> result) {
        if (DamnedArmor.immune((LivingEntity)(Object)this, effect)) result.setReturnValue(false);
    }
}
