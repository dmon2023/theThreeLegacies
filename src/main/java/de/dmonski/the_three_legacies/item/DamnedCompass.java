package de.dmonski.the_three_legacies.item;

import de.dmonski.the_three_legacies.entity.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;
import net.minecraft.world.level.Level;

public final class DamnedCompass extends Item {
    DamnedCompass(Properties properties) {
        super(properties.stacksTo(1));
    }

    static WrittenBookContent prophecy() {
        var pages = new ArrayList<Filterable<Component>>();
        for (int i=1;i<=5;i++) pages.add(Filterable.passThrough(Component.translatable("legend.page."+i)));
        return new WrittenBookContent(Filterable.passThrough("Malakar"),"✧",0,pages,true);
    }

    @Override public InteractionResult use(Level world, Player user, InteractionHand hand) {
        if (user instanceof ServerPlayer player) {
            var stack = player.getItemInHand(hand);
            if (player.isShiftKeyDown()) {
                int slot = stack.getOrDefault(ModItems.DESTINATION,0);
                var count=Trials.targets(player).size();
                stack.set(ModItems.DESTINATION,(slot+1)%(count+1));
            }
            locate(player,stack,true);
        }
        return InteractionResult.SUCCESS;
    }

    @Override public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
        if (entity instanceof ServerPlayer p && p.tickCount%20==0) locate(p,stack,false);
    }

    private static void locate(ServerPlayer p, ItemStack stack, boolean tell) {
        var level = p.level().getServer().overworld();
        int slot=stack.getOrDefault(ModItems.DESTINATION,0);
        var chosen=Trials.target(p,slot);
        var target=chosen==null ? null : Legend.site(level,chosen);
        if (!stack.isEmpty()) {
            var tracker = new LodestoneTracker(Optional.ofNullable(target).map(pos -> GlobalPos.of(Level.OVERWORLD,pos)),false);
            if (!tracker.equals(stack.get(DataComponents.LODESTONE_TRACKER))) stack.set(DataComponents.LODESTONE_TRACKER,tracker);
        }
        if (!tell) return;
        if (target==null) p.sendSystemMessage(Component.translatable(chosen==null ? "path.no_target" : "legend.search"));
        else p.sendSystemMessage(Component.translatable(slot==0 ? "legend.nearest" : "legend.fixed",chosen.title(),
                Component.translatable("legend.place."+chosen.id),target.getX(),target.getY(),target.getZ()));
    }
}
