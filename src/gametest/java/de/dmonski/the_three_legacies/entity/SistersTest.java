package de.dmonski.the_three_legacies.entity;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.component.DataComponents;
import de.dmonski.the_three_legacies.item.ModItems;

public class SistersTest {
    @GameTest
    public void bossScaling(GameTestHelper test) {
        var world=test.getLevel();
        var boss=Element.LUMINA.type.create(world,net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        var first=test.makeMockServerPlayerInLevel();
        var second=test.makeMockServerPlayerInLevel();
        first.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        boss.setPos(first.position());
        second.setPos(first.position());
        boss.setHealth(125);
        boss.join(first);
        second.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        boss.join(second);
        test.assertTrue(boss.getMaxHealth()==250 && boss.delay(24)==30 && boss.minionLimit()==1,"Solo rules");
        first.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket());
        float before=first.getHealth();
        first.hurtServer(world,boss.damageSources().mobAttack(boss),10);
        test.assertTrue(Math.abs(before-first.getHealth()-6.5f)<.01f,"Solo hit scaled exactly once: "+(before-first.getHealth()));
        second.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        second.setPos(first.position().add(49,0,0));
        boss.join(second);
        test.assertTrue(boss.getMaxHealth()==250,"Outside combat radius");
        second.setPos(first.position());
        boss.join(second);
        boss.join(second);
        test.assertTrue(boss.getMaxHealth()==400 && boss.getHealth()==200 && boss.minionLimit()==2,"Duo preserves half health");
        boss.healLimited(100);
        boss.healLimited(100);
        test.assertTrue(boss.getHealth()==260,"Healing capped at 15 percent");
        test.assertTrue(BossBalance.health(Element.KHARUM,2)==180,"Personal trial");
        test.assertTrue(BossBalance.health(Element.MALAKAR,7)==1150 && BossBalance.delay(100,9)==91,"Large group");
        test.assertTrue(Math.abs(BossBalance.damage(6,3)-1.43f)<.001f,"Fourth guardian damage");
        var magic=new ElementalMagic();
        for (int t=0;t<=boss.delay(60);t++) magic.tick(world,boss,first,t,false,.8f,0);
        test.assertTrue(magic.busy(boss.delay(60)+29) && !magic.busy(boss.delay(60)+30),"Special recovery");
        test.succeed();
    }

    @GameTest
    public void soloAndWanderers(GameTestHelper test) {
        var first=test.makeMockServerPlayerInLevel();
        var ally=test.makeMockServerPlayerInLevel();
        var players=java.util.List.of(first,ally);
        test.assertTrue(ThroneFinale.alone(first,java.util.List.of(first)),"Solo crown");
        ally.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        test.assertTrue(!ThroneFinale.alone(first,players),"Second player triggers assembly");
        ally.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
        test.assertTrue(ThroneFinale.alone(first,players),"Spectators do not block solo crown");
        ally.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        var data=Campaign.state(ally);
        data.putString("path",Legacy.FREE.id);
        Campaign.save(ally,data);
        float max=ally.getMaxHealth();
        Powers.wandererBoost(ally,true);
        test.assertTrue(ally.getMaxHealth()==max,"No boost outside the hall");
        var arena=test.getLevel().getServer().getLevel(ThroneHall.KEY);
        new ThroneFinale(first,arena).enter(ally,0);
        var damage=net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE;
        var armor=net.minecraft.world.entity.ai.attributes.Attributes.ARMOR;
        double base=ally.getAttributeValue(damage), protection=ally.getAttributeValue(armor);
        Powers.wandererBoost(ally,false);
        test.assertTrue(ally.getMaxHealth()==max,"No blessing on submission");
        Powers.wandererBoost(ally,true);
        Powers.wandererBoost(ally,true);
        test.assertTrue(ally.getHealth()==max+8 && ally.getMaxHealth()==max+8
                && ally.getAttributeValue(damage)==base+4 && ally.getAttributeValue(armor)==protection+6,"Non-stacking blessing");
        ThroneFinale.restore(ally);
        test.assertTrue(ally.getHealth()==max && ally.getMaxHealth()==max && ally.getAttributeValue(damage)==base
                && ally.getAttributeValue(armor)==protection,"No permanent modifiers");
        test.succeed();
    }

    @GameTest
    public void throneClaim(GameTestHelper test) {
        var claim=new ThroneFinale.Claim();
        var one=java.util.UUID.randomUUID();
        var two=java.util.UUID.randomUUID();
        for(int i=0;i<299;i++) test.assertTrue(!claim.advance(one),"No early crown");
        test.assertTrue(!claim.advance(null),"A contested or empty seat resets progress");
        test.assertTrue(!claim.advance(one),"No progress after leaving");
        for(int i=0;i<299;i++) test.assertTrue(!claim.advance(two),"No inherited progress");
        test.assertTrue(claim.advance(two),"15 seconds win");
        test.assertTrue(ThroneFinale.radius(6000)==75 && ThroneFinale.radius(6060)==74
                && ThroneFinale.radius(11500)==4,"Shrinking boundary");
        test.succeed();
    }

    @GameTest
    public void throneHall(GameTestHelper test) {
        var arena=test.getLevel().getServer().getLevel(ThroneHall.KEY);
        test.assertTrue(arena!=null && arena!=test.getLevel(),"Separate throne dimension");
        var hall=new ThroneHall(arena);
        for(int x=-75;x<=75;x++) hall.strip(x,Legacy.SOUL);
        hall.gates();
        for (var path:Legacy.values()) hall.throne(path);
        var visitor=test.makeMockServerPlayerInLevel();
        var before=visitor.position();
        var mode=visitor.gameMode();
        var round=new ThroneFinale(visitor,arena);
        round.enter(visitor,0);
        test.assertTrue(visitor.level()==arena && visitor.getBlockY()==72,"Claimant enters on seat");
        visitor.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
        ThroneFinale.restore(visitor);
        test.assertTrue(visitor.level()==test.getLevel() && visitor.position().distanceToSqr(before)<.01
                && visitor.gameMode()==mode,"Restore position and mode after elimination");
        for (int[] pos:new int[][]{{0,72,0},{61,65,0},{-61,65,0},{0,65,61},{0,65,-61}}) {
            var feet=new net.minecraft.core.BlockPos(pos[0],pos[1],pos[2]);
            test.assertTrue(arena.isEmptyBlock(feet) && arena.isEmptyBlock(feet.above())
                    && !arena.isEmptyBlock(feet.below()),"Safe spawn "+feet);
        }
        test.succeed();
    }

    @GameTest
    public void farmingLimits(GameTestHelper test) {
        var p = test.makeMockServerPlayerInLevel();
        var other = test.makeMockServerPlayerInLevel();
        de.dmonski.the_three_legacies.event.DmonskiSummonHandler.summon(p);
        de.dmonski.the_three_legacies.event.DmonskiSummonHandler.summon(p);
        de.dmonski.the_three_legacies.event.DmonskiSummonHandler.summon(other);
        test.assertTrue(p.getInventory().countItem(ModItems.DMONSKI) == 1, "Repeated summon");
        test.assertTrue(other.getInventory().countItem(ModItems.DMONSKI) == 1, "Independent cooldown");
        test.assertTrue(!Campaign.grantsEssence(p, test.spawn(net.minecraft.world.entity.EntityTypes.COW,1,1,1)), "Cow");
        test.assertTrue(!Campaign.grantsEssence(p, test.spawn(net.minecraft.world.entity.EntityTypes.COD,1,1,1)), "Cod");
        test.assertTrue(Campaign.grantsEssence(p, test.spawn(net.minecraft.world.entity.EntityTypes.ZOMBIE,1,1,1)), "Zombie");
        test.assertTrue(Campaign.grantsEssence(p, other) && !Campaign.grantsEssence(p, p), "PvP");
        test.succeed();
    }

    @GameTest
    public void soulSmash(GameTestHelper test) {
        var p=test.makeMockServerPlayerInLevel();
        var state=Campaign.state(p);
        state.putString("path",Legacy.SOUL.id);
        Campaign.save(p,state);
        var sword=new ItemStack(ModItems.SOULDRINKER);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,sword);
        var target=test.spawn(net.minecraft.world.entity.EntityTypes.IRON_GOLEM,1,1,1);
        p.setPos(target.position().add(1,0,0));
        var hit=p.damageSources().playerAttack(p);
        p.fallDistance=5;
        sword.set(ModItems.KILLS_COMPONENT,19);
        test.assertTrue(ModItems.SOULDRINKER.getAttackDamageBonus(target,8,hit)==0,"No smash before 20");
        sword.set(ModItems.KILLS_COMPONENT,20);
        for (var pair:new double[][]{{0,0},{1.5,0},{2,8},{3,12},{5,16},{8,22},{10,24}}) {
            p.fallDistance=pair[0];
            test.assertTrue(ModItems.SOULDRINKER.getAttackDamageBonus(target,8,hit)==pair[1],"Fall bonus at "+pair[0]);
        }
        float before=target.getHealth();
        p.attack(target);
        test.assertTrue(before-target.getHealth()>=24,"Real sword hit includes fall bonus");
        test.assertTrue(p.fallDistance==0,"Hit consumes the fall");
        sword.set(ModItems.KILLS_COMPONENT,0);
        sword.set(ModItems.ASCENSIONS_COMPONENT,1);
        p.fallDistance=5;
        test.assertTrue(ModItems.SOULDRINKER.getAttackDamageBonus(target,8,hit)==16,"Ascension keeps smash");
        sword.enchant(p.level().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                .getOrThrow(net.minecraft.world.item.enchantment.Enchantments.DENSITY),10);
        float enchanted=ModItems.SOULDRINKER.getAttackDamageBonus(target,8,hit);
        test.assertTrue(enchanted>16 && enchanted==Items.MACE.getAttackDamageBonus(target,8,hit),"Density applies once");
        state=Campaign.state(p);
        state.putString("path",Legacy.BLOOD.id);
        Campaign.save(p,state);
        test.assertTrue(ModItems.SOULDRINKER.getAttackDamageBonus(target,8,hit)==0,"Foreign path blocked");
        test.succeed();
    }

    @GameTest
    public void balance(GameTestHelper test) throws ReflectiveOperationException {
        var attacker=test.makeMockServerPlayerInLevel();
        var victim=test.makeMockServerPlayerInLevel();
        var world=test.getLevel();
        var armor=net.minecraft.world.entity.LivingEntity.class.getDeclaredMethod("getDamageAfterArmorAbsorb",
                net.minecraft.world.damagesource.DamageSource.class,float.class);
        armor.setAccessible(true);
        for (var entry:new int[][]{{0,0},{5,1},{99,19},{100,20},{119,20},{120,21},{300,30},{800,40},{1800,50},{5000,50}})
            test.assertTrue(de.dmonski.the_three_legacies.item.WeaponDamage.bonus(entry[0])==entry[1],"Damage at "+entry[0]);
        for (var path:Legacy.HOUSES) {
            var data=Campaign.state(attacker);
            data.putString("path",path.id);
            Campaign.save(attacker,data);
            var stack=new ItemStack(path.weapon());
            attacker.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,stack);
            stack.set(ModItems.KILLS_COMPONENT,350);
            switch (path) {
                case SOUL -> de.dmonski.the_three_legacies.item.SoulDrinkerItem.ascend(stack);
                case BLOOD -> de.dmonski.the_three_legacies.item.BloodDrinkerItem.consecrate(stack);
                case BONE -> de.dmonski.the_three_legacies.item.Bonecrusher.ascend(stack);
            }
            test.assertTrue(stack.getOrDefault(ModItems.KILLS_COMPONENT,0)==250,"Surplus kills retained");
            test.assertTrue(stack.get(DataComponents.ATTRIBUTE_MODIFIERS).modifiers().stream()
                    .anyMatch(entry -> entry.modifier().amount()==31),"Bonus retained "+path.id);
            float hit=(float)armor.invoke(victim,attacker.damageSources().playerAttack(attacker),1000f);
            test.assertTrue(hit==(path==Legacy.BONE ? 14 : path==Legacy.SOUL ? 11 : 9),"Duel cap "+path.id+" got "+hit);
            var rival=path==Legacy.BONE ? Legacy.BLOOD : path==Legacy.SOUL ? Legacy.BONE : Legacy.SOUL;
            var target=Campaign.state(victim);
            target.putString("path",rival.id);
            Campaign.save(victim,target);
            for (int i=0;i<4;i++) victim.setItemSlot(Legacy.SLOTS[i],new ItemStack(rival.piece(i)));
            float counter=(float)armor.invoke(victim,attacker.damageSources().playerAttack(attacker),1000f);
            test.assertTrue(counter>hit && counter<20,"Counter bonus and survival");
            for (var slot:Legacy.SLOTS) victim.setItemSlot(slot,ItemStack.EMPTY);
            var mob=test.spawn(net.minecraft.world.entity.EntityTypes.ZOMBIE,1,1,1);
            test.assertTrue((float)armor.invoke(mob,attacker.damageSources().playerAttack(attacker),1000f)>100,"PvE uncapped");
            mob.discard();
        }
        attacker.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));
        test.assertTrue((float)armor.invoke(victim,attacker.damageSources().playerAttack(attacker),1000f)==1000,"Vanilla PvP");
        test.succeed();
    }

    @GameTest
    public void protection(GameTestHelper test) throws ReflectiveOperationException {
        var p=test.makeMockServerPlayerInLevel();
        var other=test.makeMockServerPlayerInLevel();
        var tick=de.dmonski.the_three_legacies.item.DamnedArmor.class.getDeclaredMethod("tickArmor",net.minecraft.server.level.ServerPlayer.class);
        tick.setAccessible(true);
        var death=net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DEATH.invoker();
        for (var path:Legacy.HOUSES) {
            var data=Campaign.state(p);
            data.putString("path",path.id);
            Campaign.save(p,data);
            for (int i=0;i<4;i++) p.setItemSlot(Legacy.SLOTS[i],new ItemStack(path.piece(i)));
            var chest=p.getItemBySlot(Legacy.SLOTS[0]);
            var hit=p.damageSources().playerAttack(other);
            chest.set(ModItems.KILLS_COMPONENT,499);
            test.assertTrue(death.allowDeath(p,hit,200),"No early rescue");
            chest.set(ModItems.KILLS_COMPONENT,500);
            test.assertTrue(!death.allowDeath(p,hit,200) && p.getHealth()==1,"Saved "+path.id);
            test.assertTrue(death.allowDeath(p,hit,200),"Rescue cooldown");
            chest.set(ModItems.KILLS_COMPONENT,1000);
            tick.invoke(null,p);
            test.assertTrue(p.getMaxHealth()==(path==Legacy.SOUL ? 60 : path==Legacy.BLOOD ? 40 : 80),"Max health "+path.id);
            if (path==Legacy.BLOOD) {
                var spear=new ItemStack(path.weapon());
                spear.set(ModItems.KILLS_COMPONENT,100);
                p.setHealth(p.getMaxHealth());
                p.setAbsorptionAmount(0);
                de.dmonski.the_three_legacies.item.BloodDrinkerItem.onHit(spear,p,other,50);
                test.assertTrue(p.getAbsorptionAmount()>0 && p.getAbsorptionAmount()<=2,"Blood shield capped in PvP");
                Powers.activate(p);
                test.assertTrue(Powers.dodge(p) && !Powers.dodge(p),"Dodge once");
            }
        }
        for (var slot:Legacy.SLOTS) p.setItemSlot(slot,ItemStack.EMPTY);
        tick.invoke(null,p);
        test.assertTrue(p.getMaxHealth()==20,"Health reset");
        test.succeed();
    }

    @GameTest
    public void turTur(GameTestHelper test) {
        var world = test.getLevel();
        var guide = test.spawn(ModEntities.SCHEINRIESE, 1, 1, 1);
        float health = guide.getHealth();
        var sources = world.damageSources();
        for (var source : java.util.List.of(sources.generic(), sources.lava(), sources.drown(),
                sources.fellOutOfWorld(), sources.genericKill())) {
            test.assertTrue(!guide.hurtServer(world, source, 1000), "Tur Tur resisted " + source);
        }
        test.assertTrue(guide.isAlive() && guide.getHealth() == health, "Tur Tur remains unharmed");
        var player = test.makeMockServerPlayerInLevel();
        var center = guide.blockPosition().above(16);
        player.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(center));
        guide.mobInteract(player, net.minecraft.world.InteractionHand.MAIN_HAND);
        guide.mobInteract(player, net.minecraft.world.InteractionHand.MAIN_HAND);
        int gifts = 0;
        for (int i=0; i<player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(ModItems.WANDERER_LANTERN)) gifts++;
        }
        test.assertTrue(gifts==1, "Exactly one lantern");
        test.assertTrue(!WandererVisits.night(11999) && WandererVisits.night(12000)
                && WandererVisits.night(23999) && !WandererVisits.night(24000), "Dusk and dawn");
        var clock = world.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.WORLD_CLOCK)
                .getOrThrow(net.minecraft.world.clock.WorldClocks.OVERWORLD);
        long original = world.getOverworldClockTime();
        var area = new AABB(center).inflate(10);
        try {
            for (int x=-7;x<=7;x++) for (int z=-7;z<=7;z++)
                world.setBlockAndUpdate(center.offset(x,-1,z),Blocks.SAND.defaultBlockState());
            world.clockManager().setTotalTicks(clock,12000);
            WandererVisits.call(player);
            test.assertTrue(world.getEntitiesOfClass(Scheinriese.class,area).isEmpty(),"Nearby guide prevents duplicate");
            world.clockManager().setTotalTicks(clock,0);
            for (int i=0;i<40;i++) guide.tick();
            test.assertTrue(guide.isRemoved(),"Desert guide leaves at sunrise");
            WandererVisits.call(player);
            test.assertTrue(world.getEntitiesOfClass(Scheinriese.class,area).isEmpty(),"No daylight call");
            world.clockManager().setTotalTicks(clock,23999);
            WandererVisits.call(player);
            var visits=world.getEntitiesOfClass(Scheinriese.class,area);
            test.assertTrue(visits.size()==1,"Night summon after unsuccessful attempts");
            var guest=visits.getFirst();
            guest.discard();
            WandererVisits.call(player);
            test.assertTrue(world.getEntitiesOfClass(Scheinriese.class,area).isEmpty(),"One call per night");
            world.clockManager().setTotalTicks(clock,36000);
            WandererVisits.call(player);
            var next=world.getEntitiesOfClass(Scheinriese.class,area).getFirst();
            world.clockManager().setTotalTicks(clock,48000);
            next.tick();
            test.assertTrue(!next.isRemoved(),"Lantern summons survive dawn");
            next.visitUntil(world.getLevelData().getGameTime());
            for (int i=0;i<40;i++) next.tick();
            test.assertTrue(next.isRemoved(),"Summoned guide leaves at deadline");
            verifyDesert(test, player);
        } finally {
            world.clockManager().setTotalTicks(clock,original);
            for (int x=-7;x<=7;x++) for (int z=-7;z<=7;z++)
                world.setBlockAndUpdate(center.offset(x,-1,z),Blocks.AIR.defaultBlockState());
        }
        test.succeed();
    }

    private void verifyDesert(GameTestHelper test, net.minecraft.server.level.ServerPlayer player) {
        var world = test.getLevel();
        var desert = world.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME)
                .getOrThrow(net.minecraft.world.level.biome.Biomes.DESERT);
        var center = player.blockPosition();
        for (int dx=-64; dx<=64; dx+=16) for (int dz=-64; dz<=64; dz+=16)
            world.getChunk(center.offset(dx,0,dz)).fillBiomes((x,y,z) -> desert);
        test.assertTrue(!WandererVisits.tryDesertVisit(player),"No desert visit at sunrise");
        var clock = world.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.WORLD_CLOCK)
                .getOrThrow(net.minecraft.world.clock.WorldClocks.OVERWORLD);
        world.clockManager().setTotalTicks(clock,60000);
        test.assertTrue(WandererVisits.tryDesertVisit(player),"Desert visit at sunset");
        var guides=world.getEntitiesOfClass(Scheinriese.class,new AABB(center).inflate(65));
        test.assertTrue(guides.size()==1,"Single local encounter");
        var guide=guides.getFirst();
        double distance=Math.hypot(guide.getX()-player.getX(),guide.getZ()-player.getZ());
        test.assertTrue(distance>=30 && distance<=60,"Arrival distance");
        var other=(net.minecraft.server.level.ServerPlayer)test.makeMockServerPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        other.setPos(player.position().add(1,0,1));
        test.assertTrue(!WandererVisits.tryDesertVisit(other),"Nearby players share Tur Tur");
        guide.discard();
    }

    @GameTest(maxTicks = 6000)
    public void guardians(GameTestHelper test) {
        var world = test.getLevel();
        Legend.save(world,new net.minecraft.nbt.CompoundTag());
        var player = test.makeMockServerPlayerInLevel();
        var compass = new ItemStack(ModItems.COMPASS);
        var journey=Campaign.state(player);
        journey.putString("path","soul");
        journey.putBoolean("soul_claimed",true);
        Campaign.save(player,journey);
        test.assertTrue(new ItemStack(ModItems.TABLET).get(DataComponents.WRITTEN_BOOK_CONTENT).pages().size()==5,"Prophecy pages");
        for (var element : Element.GUARDIANS) {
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
        for (var element : Element.GUARDIANS) {
            if (!Legend.data(test.getLevel()).contains(element.id + "_owner")) {
                test.runAfterDelay(10, () -> awaitGeneration(test,player,compass));
                return;
            }
        }
        verify(test,player,compass);
    }

    private void verify(GameTestHelper test,net.minecraft.server.level.ServerPlayer player,ItemStack compass) {
        var world=test.getLevel();
        for (var element : Element.GUARDIANS) {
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
            test.assertTrue(boss.getHealth()==250,"Initial health");
            var data=Campaign.state(player);
            data.putString("path",element.path().id);
            data.putBoolean(element.path().id+"_claimed",true);
            Campaign.save(player,data);
            player.tickCount=20;
            ModItems.COMPASS.inventoryTick(compass,world,player,null);
            test.assertTrue(compass.get(DataComponents.LODESTONE_TRACKER).target().isPresent(),"Compass target");
            player.setPos(boss.position().add(2,0,0));
            boss.hurtServer(world,player.damageSources().playerAttack(player),9999);
            test.assertTrue(boss.getHealth()>=200 && boss.getHealth()<250,"Hit cap");
            boolean full = element == Element.YMIRION;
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
        for (var house:Legacy.HOUSES)
            test.assertTrue(Legend.fallen(world,house)==4,"All four guardians defeated");
        var journey=Campaign.state(player);
        journey.putString("path","soul");
        Campaign.save(player,journey);
        var wearer=(net.minecraft.server.level.ServerPlayer) test.makeMockServerPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var golem=test.spawn(net.minecraft.world.entity.EntityTypes.IRON_GOLEM,1,1,1);
        Campaign.save(wearer,journey.copy());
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
        test.assertTrue(!Legend.data(world).getBooleanOr("age",false),"Full set alone does not win");
        player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).set(ModItems.KILLS_COMPONENT,1000);
        test.assertTrue(!DarkAge.finish(player),"No win without a weapon");
        player.getInventory().setItem(0,new ItemStack(ModItems.SOULDRINKER));
        player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).set(ModItems.KILLS_COMPONENT,999);
        test.assertTrue(!DarkAge.finish(player),"999 is insufficient");
        player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).set(ModItems.KILLS_COMPONENT,1000);
        test.assertTrue(DarkAge.finish(player),"A complete and armed soul lord wins");
        test.assertTrue(!DarkAge.finish(player),"No duplicate win");
        test.assertTrue(Legend.data(world).getBooleanOr("age",false),"Victory begins the dark age");
        for (var element : Element.GUARDIANS) {
            if (element.path()!=Legacy.SOUL) continue;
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
        for (var house : java.util.List.of(Legacy.BLOOD, Legacy.BONE)) {
            var next=Campaign.state(player);
            next.putString("path",house.id);
            Campaign.save(player,next);
            for (int i=0;i<4;i++) player.setItemSlot(Legacy.SLOTS[i],new ItemStack(house.piece(i)));
            player.getItemBySlot(Legacy.SLOTS[0]).set(ModItems.KILLS_COMPONENT,1000);
            player.getInventory().setItem(0,new ItemStack(house.weapon()));
            test.assertTrue(DarkAge.finish(player),"Solo completion of "+house.id);
        }
        var oldSave=Legend.data(world);
        test.assertTrue(oldSave.getBooleanOr(ThroneFinale.PENDING,false) && !Trials.open(world),
                "Pending assembly blocks the old portal even after three completions");
        // Continue with the pre-assembly save format to cover both historical endings.
        oldSave.remove(ThroneFinale.PENDING);
        Legend.save(world,oldSave);
        test.assertTrue(Trials.open(world),"Three completions unlock the legacy throne");
        test.assertTrue(Legend.data(world).getStringOr("era","").equals("soul"),"Original winner retained");
        var point = test.absolutePos(net.minecraft.core.BlockPos.ZERO).above(12);
        DarkAge.spawnDamned(world,wearer,point,true);
        DarkAge.spawnDamned(world,wearer,point.offset(3,0,0),false);
        var foes=world.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,new AABB(point).inflate(6),
                mob -> mob.entityTags().contains("the_three_legacies.damned"));
        test.assertTrue(foes.size()==2 && foes.getFirst().getType()!=foes.getLast().getType(),"Two cursed variants");
        verifyTrials(test,player);
        test.succeed();
    }

    private void verifyTrials(GameTestHelper test,net.minecraft.server.level.ServerPlayer player) {
        var world=player.level();
        var guide=test.spawn(ModEntities.SCHEINRIESE,1,1,1);
        player.setPos(guide.position());
        player.getInventory().clearContent();
        var initial=new net.minecraft.nbt.CompoundTag();
        initial.putBoolean("dream",true);
        Campaign.save(player,initial);
        JourneyMenu.choose(player);
        test.assertTrue(Campaign.change(player,Legacy.FREE),"Freedom after dream");
        test.assertTrue(!Campaign.change(player,Legacy.SOUL),"No free switch");
        Campaign.guide(player);
        var back=player.position();
        for (var pillar:java.util.List.copyOf(Trials.targets(player))) {
            player.setPos(net.minecraft.world.phys.Vec3.atCenterOf(Legend.site(world,pillar)));
            Trials.action(player,"balance");
        }
        test.assertTrue(Campaign.state(player).getIntOr("pillars",0)==15,"Balance after all guardians fell");
        player.setPos(back);
        var rival=test.makeMockServerPlayerInLevel();
        var dream=new net.minecraft.nbt.CompoundTag();
        dream.putBoolean("dream",true);
        Campaign.save(rival,dream);
        test.assertTrue(Campaign.change(rival,Legacy.SOUL),"Independent choice");
        test.assertTrue(Campaign.path(player)==Legacy.FREE && !Campaign.allowed(player,new ItemStack(ModItems.SOULDRINKER)),
                "Freedom blocks foreign weapon");
        var clock=world.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.WORLD_CLOCK)
                .getOrThrow(net.minecraft.world.clock.WorldClocks.OVERWORLD);
        long time=world.getOverworldClockTime();
        world.clockManager().setTotalTicks(clock,18000);
        var site=player.blockPosition().above(32);
        for (var house:Legacy.HOUSES) {
            var shard=new ItemStack(ModItems.SPLINTER);
            player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND,shard);
            JourneyMenu.confirm(player,house);
            test.assertTrue(!shard.isEmpty() && Campaign.change(player,house) && shard.isEmpty(),"Paid switch");
            test.assertTrue(Campaign.path(rival)==Legacy.SOUL && Campaign.allowed(rival,new ItemStack(ModItems.SOULDRINKER)),
                    "Same path allowed and independent");
            var e=Element.trial(house);
            var tag=Legend.data(world);
            tag.putLong(e.id,site.asLong());
            tag.putString(e.id+"_owner","test");
            Legend.save(world,tag);
            var data=Campaign.state(player);
            data.putInt(house.id+"_count",house.required);
            Campaign.save(player,data);
            var hand=net.minecraft.world.InteractionHand.MAIN_HAND;
            player.setItemInHand(hand,new ItemStack(ModItems.TABLET));
            var click=net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.invoker();
            java.util.function.Function<net.minecraft.core.BlockPos,net.minecraft.world.phys.BlockHitResult> hit =
                    pos -> new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos),
                            net.minecraft.core.Direction.UP,pos,false);
            var ordinary=hit.apply(site.offset(1,0,0));
            test.assertTrue(click.interact(player,world,hand,ordinary)==net.minecraft.world.InteractionResult.PASS
                    && ModItems.TABLET.useOn(new net.minecraft.world.item.context.UseOnContext(player,hand,ordinary))
                    .consumesAction(),"Tablet handles ordinary blocks without a second use");
            if (house!=Legacy.BLOOD) for (var r:Trials.RUNES)
                test.assertTrue(click.interact(player,world,hand,hit.apply(site.offset(r[0],0,r[1]))).consumesAction(),
                        "Rune consumes tablet click before status");
            test.assertTrue(click.interact(player,world,hand,hit.apply(site)).consumesAction(),
                    "Altar consumes tablet click before status");
            Trials.touch(player,site);
            defeatOne(test,player,site,e);
            Trials.touch(player,site);
            test.assertTrue(house.armed(player),"Claim "+house.id);
            player.getInventory().clearContent();
            Trials.touch(player,site);
            test.assertTrue(!house.armed(player),"No second weapon");
        }
        world.clockManager().setTotalTicks(clock,time);
        var tag=Legend.data(world);
        tag.putLong("malakar",site.asLong());
        tag.putString("malakar_owner","test");
        Legend.save(world,tag);
        world.setBlockAndUpdate(site.offset(0,-1,5),Blocks.STONE.defaultBlockState());
        world.setBlockAndUpdate(player.blockPosition().below(),Blocks.STONE.defaultBlockState());
        Trials.action(player,"gate");
        test.assertTrue(Trials.atThrone(player) && Campaign.state(player).contains("return"),"Gate at guide");
        Trials.action(player,"resist");
        Trials.action(player,"rule");
        test.assertTrue(Legend.data(world).getStringOr("ending","").equals("war"),"Choice is permanent");
        for (var e:java.util.List.of(Element.MALAKAR,Element.VALDRIAN,Element.GORATH))
            defeatOne(test,player,site,e);
        test.assertTrue(Legend.data(world).getStringOr("ending","").equals("peace"),"Resistance");
        Legend.save(world,tag);
        Trials.action(player,"rule");
        defeatOne(test,player,site,Element.GORATH);
        test.assertTrue(Legend.data(world).getStringOr("ruler","").equals(player.getUUID().toString()),"Crown");
        Trials.action(player,"return");
        test.assertTrue(!Campaign.state(player).contains("return"),"Return travel");
    }

    private void defeatOne(GameTestHelper test,net.minecraft.server.level.ServerPlayer player,
                           net.minecraft.core.BlockPos site,Element e) {
        var bosses=player.level().getEntitiesOfClass(Sister.class,new AABB(site).inflate(6),
                mob -> mob.element==e && mob.isAlive());
        test.assertTrue(bosses.size()==1,"Single challenge "+e.id);
        bosses.getFirst().setHealth(0);
        bosses.getFirst().die(player.damageSources().playerAttack(player));
    }
}
