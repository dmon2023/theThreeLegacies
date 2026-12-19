package de.dmonski.best_mod.entity;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.component.DataComponents;
import de.dmonski.best_mod.item.ModItems;

public class SistersTest {
    @GameTest(maxTicks = 2000)
    public void guardians(GameTestHelper test) {
        var world = test.getLevel();
        Legend.save(world,new net.minecraft.nbt.CompoundTag());
        var player = test.makeMockServerPlayerInLevel();
        var compass = new ItemStack(ModItems.COMPASS);
        test.assertTrue(new ItemStack(ModItems.TABLET).get(DataComponents.WRITTEN_BOOK_CONTENT).pages().size()==5,"Prophecy pages");
        for (var element : Element.values()) {
            var chunk = ChunkPos.containing(test.absolutePos(net.minecraft.core.BlockPos.ZERO)
                    .offset(1024+64*element.ordinal(),0,1024));
            var pos = chunk.getMiddleBlockPosition(64);
            var data = Legend.data(world);
            data.putLong(element.id,pos.asLong());
            Legend.save(world,data);
            world.setChunkForced(chunk.x(),chunk.z(),true);
            world.getChunk(pos);
        }
        test.runAfterDelay(10, () -> awaitGeneration(test,player,compass));
    }

    private void awaitGeneration(GameTestHelper test,net.minecraft.server.level.ServerPlayer player,ItemStack compass) {
        for (var element : Element.values()) {
            if (!Legend.data(test.getLevel()).contains(element.id + "_owner")) {
                test.runAfterDelay(10, () -> awaitGeneration(test,player,compass));
                return;
            }
        }
        verify(test,player,compass);
    }

    private void verify(GameTestHelper test,net.minecraft.server.level.ServerPlayer player,ItemStack compass) {
        var world=test.getLevel();
        for (var element : Element.values()) {
            var chunk = ChunkPos.containing(test.absolutePos(net.minecraft.core.BlockPos.ZERO)
                    .offset(1024+64*element.ordinal(),0,1024));
            var actual = Legend.site(world,element);
            test.assertTrue(actual != null && chunk.contains(actual),"Fresh sanctuary generated");
            var list = world.getEntitiesOfClass(Sister.class,new AABB(actual).inflate(4));
            test.assertTrue(list.size()==1,"Single guardian in " + element.id);
            var boss = list.getFirst();
            if (element == Element.FIRE) {
                var land = actual.offset(6,15,0);
                world.setBlockAndUpdate(land,Blocks.STONE.defaultBlockState());
                world.setBlockAndUpdate(land.above(),Blocks.WATER.defaultBlockState());
                test.assertTrue(!Sanctuary.dryVolcanoSite(world,actual),"Water at rim disqualifies volcano");
                world.setBlockAndUpdate(land.above(),Blocks.AIR.defaultBlockState());
            }
            test.assertTrue(boss.getHealth()==500,"Initial health");
            player.tickCount=20;
            ModItems.COMPASS.inventoryTick(compass,world,player,null);
            test.assertTrue(compass.get(DataComponents.LODESTONE_TRACKER).target().isPresent(),"Compass target");
            boss.hurtServer(world,player.damageSources().playerAttack(player),9999);
            test.assertTrue(boss.getHealth()>=450 && boss.getHealth()<500,"Hit cap");
            player.setPos(boss.position().add(2,0,0));
            boolean full = element == Element.EARTH;
            if (full) {
                while (player.getInventory().getFreeSlot()>=0)
                    player.getInventory().setItem(player.getInventory().getFreeSlot(),new ItemStack(Items.STONE));
            }
            boss.die(player.damageSources().playerAttack(player));
            Legend.defeat(world,boss,player);
            test.assertTrue(Legend.dead(world,element),"Permanent defeat");
            var drops=world.getEntitiesOfClass(ItemEntity.class,boss.getBoundingBox().inflate(4),
                    item -> item.getItem().is(element.relic()));
            int count=0;
            for (int i=0;i<player.getInventory().getContainerSize();i++)
                if (player.getInventory().getItem(i).is(element.relic())) count++;
            test.assertTrue(count==(full ? 0 : 1) && drops.size()==(full ? 1 : 0),"Exactly one relic");
            if (full) test.assertTrue(drops.getFirst().hasGlowingTag() && drops.getFirst().distanceToSqr(player)<1,
                    "Visible fallback at winner");
            var duplicate = test.spawn(element.type,1,1,1);
            test.assertTrue(duplicate.isRemoved(),"No respawn");
            world.setChunkForced(chunk.x(),chunk.z(),false);
        }
        test.assertTrue(Legend.fallen(world)==4,"All four sisters defeated");
        var wearer=(net.minecraft.server.level.ServerPlayer) test.makeMockServerPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var golem=test.spawn(net.minecraft.world.entity.EntityTypes.IRON_GOLEM,1,1,1);
        golem.setPlayerCreated(true);
        wearer.setPos(golem.position().add(2,0,0));
        var villager=test.spawn(net.minecraft.world.entity.EntityTypes.VILLAGER,2,1,2);
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(ModItems.CROWN));
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST,new ItemStack(ModItems.PLATE));
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS,new ItemStack(ModItems.GREAVES));
        DarkAge.tick(world);
        test.assertTrue(!Legend.data(world).getBooleanOr("age",false),"Incomplete set stays dormant");
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET,new ItemStack(ModItems.BOOTS));
        DarkAge.tick(world);
        test.assertTrue(Legend.data(world).getBooleanOr("age",false),"Full set begins the dark age");
        for (var element : Element.values()) {
            var stack = new ItemStack(element.relic());
            wearer.setItemSlot(stack.get(DataComponents.EQUIPPABLE).slot(), stack);
        }
        DarkAge.villageReaction(wearer);
        test.assertTrue(golem.getTarget()==wearer,"Golem targets the wearer");
        test.assertTrue(villager.getBrain().getMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.WALK_TARGET).isPresent(),
                "Villager flees");
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,ItemStack.EMPTY);
        DarkAge.tick(world);
        wearer.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,ItemStack.EMPTY);
        DarkAge.villageReaction(wearer);
        test.assertTrue(golem.getTargetUnchecked()!=wearer,"Golem disengages");
        test.assertTrue(Legend.data(world).getBooleanOr("age",false),"Dark age persists");
        var point = test.absolutePos(net.minecraft.core.BlockPos.ZERO).above(12);
        DarkAge.spawnDamned(world,wearer,point,true);
        DarkAge.spawnDamned(world,wearer,point.offset(3,0,0),false);
        var foes=world.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,new AABB(point).inflate(6),
                mob -> mob.entityTags().contains("best_mod.damned"));
        test.assertTrue(foes.size()==2 && foes.getFirst().getType()!=foes.getLast().getType(),"Two cursed variants");
        test.succeed();
    }
}
