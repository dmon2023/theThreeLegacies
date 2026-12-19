package de.dmonski.the_three_legacies.mixin;

import de.dmonski.the_three_legacies.entity.LemonBombEntity;
import de.dmonski.the_three_legacies.item.Lemonade;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
abstract class BombProtectionMixin {
    @Inject(method = "ignoreExplosion", at = @At("HEAD"), cancellable = true)
    private void lemonProtection(Explosion explosion, CallbackInfoReturnable<Boolean> result) {
        if (explosion.getDirectSourceEntity() instanceof LemonBombEntity
                && (Object)this instanceof LivingEntity living && Lemonade.protectedFromBombs(living))
            result.setReturnValue(true);
    }
}
