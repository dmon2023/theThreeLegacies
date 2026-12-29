package de.dmonski.the_three_legacies.entity;

import de.dmonski.the_three_legacies.item.*;
import net.fabricmc.fabric.api.attachment.v1.*;
import net.fabricmc.fabric.api.entity.event.v1.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.*;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;

public final class Campaign {
    private static final AttachmentType<CompoundTag> SAVE = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath("the_three_legacies","journey"), b -> b.persistent(CompoundTag.CODEC).copyOnDeath());
    private static final AttachmentType<java.util.List<ItemStack>> DISPLACED = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath("the_three_legacies","unequipped"), b -> b.persistent(ItemStack.CODEC.listOf()).copyOnDeath());
    private static final AttachmentType<Integer> DREAM = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath("the_three_legacies","dream_tick"));

    public static CompoundTag state(ServerPlayer p) {
        var tag=p.getAttached(SAVE);
        return tag==null ? new CompoundTag() : tag.copy();
    }

    static void save(ServerPlayer p, CompoundTag data) { p.setAttached(SAVE,data); }

    public static Legacy path(ServerPlayer p) {
        var data=p.getAttached(SAVE);
        if (data!=null) {
            var name=data.getStringOr("path","");
            for (var option:Legacy.values()) if (option.id.equals(name)) return option;
        }
        return Legacy.UNDECIDED;
    }

    public static boolean allowed(Entity user, ItemStack stack) {
        if (!(user instanceof ServerPlayer p)) return true;
        var owner=Legacy.of(stack);
        return owner==null || owner==path(p) && current(p,stack);
    }

    static boolean current(ServerPlayer p, ItemStack stack) {
        for (var e:Element.GUARDIANS) if (stack.is(e.relic()))
            return stack.getOrDefault(ModItems.GENERATION,0)==Legend.serial(p.level(),e);
        return true;
    }

    static ItemStack relic(ServerLevel world,Element e) {
        var item=new ItemStack(e.relic());
        int serial=Legend.data(world).getIntOr(e.id+"_serial",0);
        if (serial!=0) item.set(ModItems.GENERATION,serial);
        return item;
    }

    static void recover(ServerPlayer p,Element e) {
        if (!p.canUseGameMasterBlocks() || !e.guardian() || !Legend.dead(p.level(),e)) return;
        int slot=p.getInventory().getFreeSlot();
        if (slot<0) { say(p,"space"); return; }
        var world=p.level();
        var tag=Legend.data(world);
        tag.putInt(e.id+"_serial",tag.getIntOr(e.id+"_serial",0)+1);
        Legend.save(world,tag);
        p.getInventory().setItem(slot,relic(world,e));
        say(p,"recovered",e.title());
    }

    static void say(ServerPlayer p,String key,Object...args) {
        p.sendSystemMessage(Component.translatable("path."+key,args));
    }

    public static void register() {
        JourneyMenu.register();
        EntitySleepEvents.START_SLEEPING.register((entity,pos) -> {
            if (entity instanceof ServerPlayer p && path(p)==Legacy.UNDECIDED) {
                var tag=state(p);
                tag.putBoolean("dream",true);
                save(p,tag);
                p.removeAttached(DREAM);
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (var p:server.getPlayerList().getPlayers()) {
                if (!p.isAlive() || p.isSpectator()) continue;
                if (path(p)==Legacy.UNDECIDED && !p.isSleeping() && state(p).getBooleanOr("dream",false)) {
                    int t=p.getAttachedOrElse(DREAM,0);
                    if (t<=120) {
                        if (t%40==0) JourneyMenu.dream(p,t/40);
                        p.setAttached(DREAM,t+1);
                    }
                }
                var pending=p.getAttached(DISPLACED);
                if (pending!=null && p.getInventory().getFreeSlot()>=0) {
                    p.getInventory().setItem(p.getInventory().getFreeSlot(),pending.getFirst());
                    if (pending.size()==1) p.removeAttached(DISPLACED);
                    else p.setAttached(DISPLACED,java.util.List.copyOf(pending.subList(1,pending.size())));
                }
                removeForeign(p,path(p),false);
                Powers.tick(p);
            }
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((target,source) -> {
            if (source.getEntity() instanceof ServerPlayer p && p!=target) killed(p,target);
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((target,source,amount) ->
                !(amount>0 && target instanceof ServerPlayer p && source.getEntity() instanceof LivingEntity
                  && source.getEntity()!=target && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)
                  && Powers.dodge(p)));
        ServerLivingEntityEvents.AFTER_DAMAGE.register((target,source,base,taken,blocked) -> {
            if (!blocked && taken>0 && source.getDirectEntity() instanceof Mob mob && mob.entityTags().contains("the_three_legacies.blood"))
                mob.heal(taken/2);
        });
        UseItemCallback.EVENT.register((user,world,hand) -> {
            if (user instanceof ServerPlayer p && !allowed(p,p.getItemInHand(hand))) {
                p.sendSystemMessage(Component.translatable("path.locked"),true);
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
        UseBlockCallback.EVENT.register((user,world,hand,hit) -> {
            if (!(user instanceof ServerPlayer p) || p.isSpectator()) return InteractionResult.PASS;
            var pos=hit.getBlockPos();
            if (p.getItemInHand(hand).is(ModItems.TABLET) && Trials.touch(p,pos)) return InteractionResult.SUCCESS;
            if (hand!=InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (world.getBlockState(pos).is(Blocks.ENCHANTING_TABLE) && p.getMainHandItem().is(Items.ECHO_SHARD)
                    && p.getOffhandItem().is(Items.NETHER_STAR)) {
                if (p.getInventory().getFreeSlot()<0) { say(p,"space"); return InteractionResult.FAIL; }
                p.getMainHandItem().shrink(1);
                p.getOffhandItem().shrink(1);
                p.getInventory().setItem(p.getInventory().getFreeSlot(),new ItemStack(ModItems.SPLINTER));
                say(p,"crafted");
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
    }

    public static boolean grantsEssence(ServerPlayer player, LivingEntity victim) {
        return victim instanceof Enemy || victim instanceof ServerPlayer && victim != player;
    }

    static void killed(ServerPlayer p,LivingEntity target) {
        var path=path(p);
        if (path.required==0 || !allowed(p,p.getMainHandItem())) return;
        boolean counts=switch(path) {
            case SOUL -> target.getType().builtInRegistryHolder().is(EntityTypeTags.UNDEAD);
            case BLOOD -> target instanceof Enemy;
            case BONE -> target.getType().builtInRegistryHolder().is(EntityTypeTags.SKELETONS);
            default -> false;
        };
        var data=state(p);
        String key=path.id+"_count";
        int n=data.getIntOr(key,0);
        if (counts && n<path.required && !data.getBooleanOr(path.id+"_claimed",false)) {
            data.putInt(key,n+1);
            save(p,data);
            p.sendSystemMessage(Component.translatable("path.count",path.title(),n+1,path.required),true);
            if (n+1==path.required) say(p,"ritual."+path.id);
        }
        // The original soul armor already counts its own kills.
        if (path!=Legacy.SOUL && grantsEssence(p,target) && path.full(p)) {
            int value=path.essence(p)+(p.getMainHandItem().is(path.weapon()) ? 2 : 1);
            p.getItemBySlot(EquipmentSlot.CHEST).set(ModItems.KILLS_COMPONENT,value);
            p.sendSystemMessage(Component.translatable("path.essence",value),true);
        }
    }

    public static void guide(ServerPlayer p) {
        if (path(p)==Legacy.UNDECIDED) {
            if (state(p).getBooleanOr("dream",false)) JourneyMenu.choose(p);
            else say(p,"sleep");
            return;
        }
        if (p.getMainHandItem().is(ModItems.SPLINTER) || p.getOffhandItem().is(ModItems.SPLINTER)) {
            JourneyMenu.choose(p);
            return;
        }
        if (path(p)==Legacy.FREE) {
            var tag=state(p);
            tag.putBoolean("balance",true);
            save(p,tag);
        }
        tablet(p);
        say(p,"guide."+path(p).id);
        JourneyMenu.status(p);
    }

    static boolean nearGuide(ServerPlayer p) {
        return !p.level().getEntitiesOfClass(Scheinriese.class,p.getBoundingBox().inflate(6),
                guide -> guide.isAlive() && guide.distanceToSqr(p)<=36).isEmpty();
    }

    static boolean change(ServerPlayer p, Legacy next) {
        if (ThroneFinale.locked(p)) return false;
        Legacy old=path(p);
        if (next==old || next==Legacy.UNDECIDED || p.isSpectator() || !p.isAlive() || p.isSleeping()) return false;
        var data=state(p);
        var shard=p.getMainHandItem().is(ModItems.SPLINTER) ? p.getMainHandItem() : p.getOffhandItem();
        if (old==Legacy.UNDECIDED) {
            if (!data.getBooleanOr("dream",false)) return false;
        } else if (!nearGuide(p) || !shard.is(ModItems.SPLINTER)) {
            say(p,"shard");
            return false;
        }
        if (!removeForeign(p,next,true)) { say(p,"space"); return false; }
        data.putString("path",next.id);
        data.remove("dream");
        save(p,data);
        if (old!=Legacy.UNDECIDED) shard.shrink(1);
        p.stopUsingItem();
        if (next!=Legacy.FREE) tablet(p);
        say(p,"chosen",next.title());
        return true;
    }

    private static void tablet(ServerPlayer p) {
        if (p.getInventory().contains(s -> s.is(ModItems.TABLET))) return;
        int slot=p.getInventory().getFreeSlot();
        if (slot<0) { say(p,"tablet_full"); return; }
        p.getInventory().setItem(slot,new ItemStack(ModItems.TABLET));
    }

    private static boolean removeForeign(ServerPlayer p,Legacy next,boolean switching) {
        int need=0;
        for (var slot:Legacy.SLOTS) {
            var stack=p.getItemBySlot(slot);
            var owner=Legacy.of(stack);
            if (owner!=null && (owner!=next || !current(p,stack))) need++;
        }
        if (need==0) return true;
        var inv=p.getInventory();
        if (switching && inv.getNonEquipmentItems().stream().filter(ItemStack::isEmpty).count()<need) return false;
        for (var slot:Legacy.SLOTS) {
            var stack=p.getItemBySlot(slot);
            var owner=Legacy.of(stack);
            if (owner==null || owner==next && current(p,stack)) continue;
            int empty=inv.getFreeSlot();
            if (empty<0) {
                // Keep displaced equipment safe while migrating a full older inventory.
                var held=new java.util.ArrayList<>(p.getAttachedOrElse(DISPLACED,java.util.List.of()));
                held.add(stack);
                p.setItemSlot(slot,ItemStack.EMPTY);
                p.setAttached(DISPLACED,java.util.List.copyOf(held));
                say(p,"stored");
                continue;
            }
            p.setItemSlot(slot,ItemStack.EMPTY);
            inv.setItem(empty,stack);
            p.sendSystemMessage(Component.translatable("path.locked"),true);
        }
        return true;
    }
}
