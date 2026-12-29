package de.dmonski.the_three_legacies.item;

import de.dmonski.the_three_legacies.entity.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

final class QuestTablet extends Item {
    QuestTablet(Properties properties) { super(properties); }

    @Override public InteractionResult useOn(UseOnContext context) {
        // Consume the client click so it cannot send a second, untargeted use.
        // On the server Campaign already consumed any ritual before this fallback.
        var player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        return use(context.getLevel(),player,context.getHand());
    }

    @Override public InteractionResult use(Level world,Player player,InteractionHand hand) {
        if (player instanceof ServerPlayer p) {
            if (p.isShiftKeyDown()) Powers.activate(p);
            else JourneyMenu.status(p);
        }
        return InteractionResult.SUCCESS;
    }
}
