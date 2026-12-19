package de.dmonski.the_three_legacies.item;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public final class Lemonade extends Item {
    private static final AttachmentType<Long> UNTIL = AttachmentRegistry.createPersistent(
            Identifier.fromNamespaceAndPath("the_three_legacies", "lemon_protection"), Codec.LONG);

    Lemonade(Properties properties) { super(properties); }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!level.isClientSide()) user.setAttached(UNTIL,
                level.getLevelData().getGameTime() + ModItems.LEMONADE_EFFECT_DURATION_TICKS);
        return super.finishUsingItem(stack, level, user);
    }

    public static boolean protectedFromBombs(LivingEntity user) {
        return user.getAttachedOrElse(UNTIL, 0L) > user.level().getLevelData().getGameTime();
    }
}
