package de.dmonski.the_three_legacies.mixin;

import de.dmonski.the_three_legacies.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LiquidBlock.class)
abstract class LavaWalkMixin {
    @Inject(method = "getCollisionShape", at = @At("HEAD"), cancellable = true)
    private void lavaSurface(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context,
                             CallbackInfoReturnable<VoxelShape> result) {
        if (context instanceof EntityCollisionContext collision && collision.getEntity() instanceof Player p
                && state.getFluidState().is(FluidTags.LAVA) && context.isAbove(Shapes.block(), pos, true)
                && de.dmonski.the_three_legacies.entity.Campaign.allowed(p,p.getItemBySlot(EquipmentSlot.FEET))
                && p.getItemBySlot(EquipmentSlot.FEET).is(ModItems.BOOTS)) {
            result.setReturnValue(Shapes.block());
        }
    }
}
