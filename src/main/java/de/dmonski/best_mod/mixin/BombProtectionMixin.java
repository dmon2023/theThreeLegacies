package de.dmonski.best_mod.mixin;

import de.dmonski.best_mod.entity.LemonBombEntity;
import de.dmonski.best_mod.item.Lemonade;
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
