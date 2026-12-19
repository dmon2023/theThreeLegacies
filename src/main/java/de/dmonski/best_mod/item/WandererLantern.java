package de.dmonski.best_mod.item;

import de.dmonski.best_mod.entity.WandererVisits;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

final class WandererLantern extends Item {
    WandererLantern(Properties properties) { super(properties); }

    @Override public InteractionResult use(Level world, Player user, InteractionHand hand) {
        if (user instanceof ServerPlayer player) WandererVisits.call(player);
        return InteractionResult.SUCCESS;
    }
}
