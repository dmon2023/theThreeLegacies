package de.dmonski.the_three_legacies.mixin;

import de.dmonski.the_three_legacies.entity.ThroneFinale;
import net.minecraft.world.level.ServerExplosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerExplosion.class)
abstract class ThroneExplosionMixin {
    @Inject(method={"interactWithBlocks","createFire"},at=@At("HEAD"),cancellable=true)
    private void preserveHall(CallbackInfo ci) {
        if (ThroneFinale.inHall(((ServerExplosion)(Object)this).level())) ci.cancel();
    }
}
