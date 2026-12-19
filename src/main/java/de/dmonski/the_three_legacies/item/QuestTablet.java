package de.dmonski.the_three_legacies.item;

import de.dmonski.the_three_legacies.entity.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

final class QuestTablet extends Item {
    QuestTablet(Properties properties) { super(properties); }

    @Override public InteractionResult use(Level world,Player player,InteractionHand hand) {
        if (player instanceof ServerPlayer p) {
            if (p.isShiftKeyDown()) Powers.activate(p);
            else JourneyMenu.status(p);
        }
        return InteractionResult.SUCCESS;
    }
}
