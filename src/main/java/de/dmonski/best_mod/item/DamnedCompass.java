package de.dmonski.best_mod.item;

import de.dmonski.best_mod.entity.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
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
        super(properties.stacksTo(1).component(DataComponents.ITEM_MODEL, Identifier.withDefaultNamespace("compass")));
    }

    static WrittenBookContent prophecy() {
        var pages = new ArrayList<Filterable<Component>>();
        for (int i=1;i<=5;i++) pages.add(Filterable.passThrough(Component.translatable("legend.page."+i)));
        return new WrittenBookContent(Filterable.passThrough("Malakar"),"✧",0,pages,true);
    }

    public static void guide(ServerPlayer player) {
        if (!player.getInventory().contains(s -> s.is(ModItems.TABLET))) {
            var tablet = new ItemStack(ModItems.TABLET);
            if (!player.addItem(tablet)) player.spawnAtLocation(player.level(),tablet);
        }
        player.sendSystemMessage(Component.translatable("legend.guide"));
        locate(player,ItemStack.EMPTY,true);
    }

    @Override public InteractionResult use(Level world, Player user, InteractionHand hand) {
        if (user instanceof ServerPlayer player) {
            var stack = player.getItemInHand(hand);
            if (player.isShiftKeyDown()) {
                int slot = stack.getOrDefault(ModItems.DESTINATION,0);
                do {
                    slot=(slot+1)%5;
                } while (slot!=0 && Legend.dead(player.level(),Element.values()[slot-1]));
                stack.set(ModItems.DESTINATION,slot);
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
        var all=Element.values();
        if (slot<0 || slot>all.length || (slot>0 && Legend.dead(level,all[slot-1]))) {
            slot=0;
            stack.remove(ModItems.DESTINATION);
        }
        Element chosen=null;
        BlockPos target=null;
        int remaining=0;
        double best=Double.MAX_VALUE;
        for (var e:all) {
            if (Legend.dead(level,e)) continue;
            remaining++;
            var pos=Legend.site(level,e);
            if (pos==null || (slot!=0 && slot!=e.ordinal()+1)) continue;
            double distance=pos.distSqr(p.blockPosition());
            if (distance<best) {
                best=distance;
                chosen=e;
                target=pos;
            }
        }
        if (!stack.isEmpty()) {
            var tracker = new LodestoneTracker(Optional.ofNullable(target).map(pos -> GlobalPos.of(Level.OVERWORLD,pos)),false);
            if (!tracker.equals(stack.get(DataComponents.LODESTONE_TRACKER))) stack.set(DataComponents.LODESTONE_TRACKER,tracker);
        }
        if (!tell) return;
        if (target==null) p.sendSystemMessage(Component.translatable(remaining==0 ? "legend.done" : "legend.search"));
        else p.sendSystemMessage(Component.translatable(slot==0 ? "legend.nearest" : "legend.fixed",chosen.title(),
                Component.translatable("legend.place."+chosen.id),target.getX(),target.getY(),target.getZ()));
    }
}
