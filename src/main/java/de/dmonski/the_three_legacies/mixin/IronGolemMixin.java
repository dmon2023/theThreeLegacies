package de.dmonski.the_three_legacies.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.dmonski.the_three_legacies.item.DamnedArmor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(IronGolem.class)
abstract class IronGolemMixin {
    @ModifyExpressionValue(method = "canAttack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/golem/IronGolem;isPlayerCreated()Z"))
    private boolean recognizesCurse(boolean builtByPlayer, LivingEntity target) {
        return builtByPlayer && !(target instanceof Player && DamnedArmor.full(target));
    }
}
