package de.dmonski.the_three_legacies.item;

import de.dmonski.the_three_legacies.TheThreeLegacies;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import de.dmonski.the_three_legacies.entity.LemonBombEntity;

public class LemonBombItem extends Item {
    private static final Identifier THROW_ID = Identifier.fromNamespaceAndPath(TheThreeLegacies.MOD_ID, "lemon_bomb_throw");
    private static final SoundEvent THROW_SOUND = Registry.register(
            BuiltInRegistries.SOUND_EVENT, THROW_ID, SoundEvent.createVariableRangeEvent(THROW_ID));

    public LemonBombItem(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        ItemStack itemStack = user.getItemInHand(hand);
        if (!world.isClientSide()) {
            LemonBombEntity lemonBombEntity = new LemonBombEntity(world, user);
            lemonBombEntity.setItem(itemStack);
            lemonBombEntity.shootFromRotation(user, user.getXRot(), user.getYRot(), 0.0f, 1.5f, 1.0f);
            if (world.addFreshEntity(lemonBombEntity)) {
                world.playSound(null, user.getX(), user.getY(), user.getZ(),
                        THROW_SOUND, SoundSource.PLAYERS, 1.0f, 1.0f);
            }
        }

        user.awardStat(Stats.ITEM_USED.get(this));
        if (!user.getAbilities().instabuild) {
            itemStack.shrink(1);
        }

        return InteractionResult.SUCCESS;
    }
}
