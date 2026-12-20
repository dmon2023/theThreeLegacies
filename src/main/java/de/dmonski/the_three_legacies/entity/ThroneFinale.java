package de.dmonski.the_three_legacies.entity;

import java.util.*;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.event.player.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundClearDialogPacket;
import net.minecraft.resources.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.*;

public final class ThroneFinale {
    static final String PENDING="throne_pending";
    private static final String HOME="throne_home";
    private static final Map<MinecraftServer,ThroneFinale> rounds=new HashMap<>();
    private final ServerBossEvent bar=new ServerBossEvent(UUID.randomUUID(),Component.empty(),
            BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
    private final MinecraftServer server;
    private final ServerLevel arena;
    private final ThroneHall hall;
    private final UUID leader;
    private final Legacy house;
    private final Set<UUID> members=new HashSet<>(), loyal=new HashSet<>(), out=new HashSet<>();
    private final Claim claim=new Claim();
    private int ticks=-1400;
    private boolean fallen,finished;
    private int celebration;
    private final Map<UUID,net.minecraft.core.BlockPos> start=new HashMap<>();

    ThroneFinale(ServerPlayer first, ServerLevel arena) {
        this.arena=arena;
        this.hall=new ThroneHall(arena);
        server=arena.getServer();
        leader=first.getUUID();
        var saved=Legend.data(server.overworld()).getStringOr("winner_path",Campaign.path(first).id);
        house=Arrays.stream(Legacy.HOUSES).filter(h->h.id.equals(saved)).findFirst().orElse(Campaign.path(first));
    }

    private static Component tr(String id,Object...args) {
        return Component.translatable("path.throne."+id,args);
    }

    private static ThroneFinale round(ServerPlayer p) { return rounds.get(p.level().getServer()); }
    public static boolean inHall(Level world) { return world.dimension()==ThroneHall.KEY; }
    static boolean locked(ServerPlayer p) {
        var r=round(p);
        return r!=null && (r.leader.equals(p.getUUID()) || r.members.contains(p.getUUID()));
    }

    public static void register() {
        ServerLifecycleEvents.SERVER_STOPPED.register(rounds::remove);
        ServerTickEvents.END_SERVER_TICK.register(ThroneFinale::update);
        PlayerBlockBreakEvents.BEFORE.register((world,player,pos,state,block)->!inHall(world));
        UseItemCallback.EVENT.register((player,world,hand)-> {
            if (!(player instanceof ServerPlayer p) || !inHall(world)) return InteractionResult.PASS;
            var r=round(p);
            return r==null || r.ticks<0 || r.celebration>0 || p.getItemInHand(hand).is(net.minecraft.world.item.Items.ENDER_PEARL)
                    ? InteractionResult.FAIL : InteractionResult.PASS;
        });
        UseBlockCallback.EVENT.register((player,world,hand,hit) ->
                world.dimension()==ThroneHall.KEY ? InteractionResult.FAIL : InteractionResult.PASS);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((victim,source,amount)-> {
            if (!(victim instanceof ServerPlayer p) || p.level().dimension()!=ThroneHall.KEY) return true;
            var r=round(p);
            if (r==null || r.ticks<0 || r.celebration>0 || r.out.contains(p.getUUID())) return false;
            if (!(source.getEntity() instanceof ServerPlayer attacker)) return true;
            return r.members.contains(attacker.getUUID()) && !r.out.contains(attacker.getUUID())
                    && (!r.loyal.contains(p.getUUID()) || !r.loyal.contains(attacker.getUUID()));
        });
        ServerLivingEntityEvents.ALLOW_DEATH.register((victim,source,amount)-> {
            if (!(victim instanceof ServerPlayer p) || p.level().dimension()!=ThroneHall.KEY || !locked(p)) return true;
            round(p).eliminate(p);
            return false;
        });
    }

    static boolean alone(ServerPlayer first,List<ServerPlayer> players) {
        return players.stream().noneMatch(p->p!=first && p.gameMode.getGameModeForPlayer()!=GameType.SPECTATOR);
    }

    private static void update(MinecraftServer server) {
        var r=rounds.get(server);
        if (server.getTickCount()%20==0) {
            for (var p:server.getPlayerList().getPlayers()) {
                if ((r==null || !r.members.contains(p.getUUID())) && Campaign.state(p).contains(HOME)) restore(p);
            }
            if (r==null) {
                var tag=Legend.data(server.overworld());
                if (!tag.getBooleanOr(PENDING,false)) return;
                var first=server.getPlayerList().getPlayer(UUID.fromString(tag.getStringOr("winner_uuid","")));
                var arena=server.getLevel(ThroneHall.KEY);
                if (arena==null || first==null || !first.isAlive() || first.isSpectator()) return;
                if (!arena.isPvpAllowed() && !alone(first,server.getPlayerList().getPlayers())) {
                    if (server.getTickCount()%200==0) first.sendSystemMessage(tr("pvp"),true);
                    return;
                }
                r=new ThroneFinale(first,arena);
                rounds.put(server,r);
            }
        }
        if (r==null) return;
        r.tick();
        if (r.finished) {
            r.bar.removeAllPlayers();
            rounds.remove(server);
            for (var p:server.getPlayerList().getPlayers()) if (r.members.contains(p.getUUID())) restore(p);
        }
    }

    private static boolean move(ServerPlayer p,ServerLevel world,double x,double y,double z,float yaw,float pitch) {
        p.stopRiding();
        p.setDeltaMovement(0,0,0);
        p.resetFallDistance();
        return p.teleportTo(world,x,y,z,Set.of(),yaw,pitch,true);
    }

    static void restore(ServerPlayer p) {
        var data=Campaign.state(p);
        if (!data.contains(HOME) || !p.isAlive()) return;
        Powers.wandererBoost(p,false);
        var key=ResourceKey.create(Registries.DIMENSION,Identifier.parse(data.getStringOr(HOME,"minecraft:overworld")));
        var dest=p.level().getServer().getLevel(key);
        if (dest==null || !move(p,dest,data.getDoubleOr("tx",0),data.getDoubleOr("ty",80),
                data.getDoubleOr("tz",0),data.getFloatOr("yaw",0),data.getFloatOr("pitch",0))) return;
        p.setGameMode(GameType.byName(data.getStringOr("throne_mode","survival")));
        p.clearFire();
        for (String k:List.of(HOME,"tx","ty","tz","yaw","pitch","throne_mode")) data.remove(k);
        Campaign.save(p,data);
    }

    void enter(ServerPlayer p,int index) {
        var data=Campaign.state(p);
        if (data.contains(HOME)) return;
        data.putString(HOME,p.level().dimension().identifier().toString());
        data.putString("throne_mode",p.gameMode().getName());
        data.putDouble("tx",p.getX()); data.putDouble("ty",p.getY()); data.putDouble("tz",p.getZ());
        data.putFloat("yaw",p.getYRot()); data.putFloat("pitch",p.getXRot());
        Campaign.save(p,data);
        int x=0,z=0;
        boolean first=p.getUUID().equals(leader);
        if (!first) {
            int lane=index%11;
            int side=((lane+1)/2)*2*(lane%2==0 ? 1 : -1), distance=61-2*(index/11);
            switch(Campaign.path(p)) {
                case SOUL -> { x=distance; z=side; }
                case BLOOD -> { x=-distance; z=side; }
                case BONE -> { z=-distance; x=side; }
                default -> { z=distance; x=side; }
            }
        }
        if (p.isSleeping()) p.stopSleepInBed(true,true);
        if (!move(p,arena,x+.5,first ? ThroneHall.SEAT : 65,z+.5,first ? 0 : (float)Math.toDegrees(Math.atan2(x,-z)),0)) {
            restore(p);
            return;
        }
        members.add(p.getUUID());
        start.put(p.getUUID(),p.blockPosition());
        bar.addPlayer(p);
        p.setGameMode(GameType.ADVENTURE);
        p.clearFire();
        p.setHealth(p.getMaxHealth());
        if (!first) JourneyMenu.throne(p);
    }

    static boolean vote(ServerPlayer p,boolean submit) {
        var r=round(p);
        if (r==null || r.ticks< -200 || r.ticks>=0 || !r.members.contains(p.getUUID()) || r.leader.equals(p.getUUID())) return false;
        if (submit) r.loyal.add(p.getUUID()); else r.loyal.remove(p.getUUID());
        p.sendSystemMessage(tr(submit ? "submit" : "fight"));
        return true;
    }

    private void eliminate(ServerPlayer p) {
        Powers.wandererBoost(p,false);
        out.add(p.getUUID());
        p.setHealth(p.getMaxHealth());
        p.clearFire();
        p.setGameMode(GameType.SPECTATOR);
    }

    private void show(Component text,float progress) {
        bar.setName(text);
        bar.setProgress(Math.clamp(progress,0f,1f));
    }

    private void tick() {
        var players=server.getPlayerList();
        var first=players.getPlayer(leader);
        if (celebration>0) {
            if (--celebration==0) finished=true;
            return;
        }
        if (ticks< -200) {
            if (first==null || first.isSpectator()) { finished=true; return; }
            if (first.isAlive() && ticks%20==0 && alone(first,players.getPlayers())) {
                crown(first);
                return;
            }
            if (ticks%20==0) {
                for (var p:players.getPlayers()) {
                    if (p.isSpectator()) continue;
                    bar.addPlayer(p);
                    if (ticks==-1400) p.level().playSound(null,p.blockPosition(),SoundEvents.RAID_HORN.value(),SoundSource.PLAYERS,1,1);
                }
                show(tr("summon",first.getName(),(-ticks-200)/20),(-ticks-200)/1200f);
            }
            if ((ticks+1400)%7==0 && ticks+1400<=1050) hall.strip((ticks+1400)/7-75,house);
            if (ticks==-300) {
                hall.gates();
                hall.throne(house);
            }
            ticks++;
            return;
        }
        if (ticks==-200) {
            if (first==null || !first.isAlive() || first.isSpectator() ||
                    (!arena.isPvpAllowed() && !alone(first,players.getPlayers()))) {
                finished=true;
                return;
            }
            if (alone(first,players.getPlayers())) { crown(first); return; }
            enter(first,0);
            if (!members.contains(leader)) { finished=true; return; }
            loyal.add(leader);
            var counts=new EnumMap<Legacy,Integer>(Legacy.class);
            for (var p:List.copyOf(players.getPlayers())) if (p!=first && p.isAlive() && !p.isSpectator()) {
                var path=Campaign.path(p);
                enter(p,counts.merge(path==Legacy.UNDECIDED ? Legacy.FREE : path,1,Integer::sum)-1);
            }
        }
        if (ticks<0) {
            for (var id:members) {
                var p=players.getPlayer(id);
                var pos=start.get(id);
                if (p!=null && (p.level()!=arena || !p.blockPosition().equals(pos)))
                    move(p,arena,pos.getX()+.5,pos.getY(),pos.getZ()+.5,p.getYRot(),p.getXRot());
            }
            if (ticks%20==0) show(tr("choice",-ticks/20),-ticks/200f);
            ticks++;
            return;
        }
        if (ticks==0) for (var p:players.getPlayers()) if (members.contains(p.getUUID()) && p!=first) {
            p.connection.send(ClientboundClearDialogPacket.INSTANCE);
            if (!loyal.contains(p.getUUID()) && Campaign.path(p)==Legacy.FREE && p.isAlive() && !p.isSpectator()) {
                Powers.wandererBoost(p,true);
                p.sendSystemMessage(tr("blessing"));
            }
        }
        var alive=new ArrayList<ServerPlayer>();
        int radius=radius(ticks);
        if (ticks>=6000 && ticks%10==0) {
            for (int i=-radius;i<=radius;i+=3) for (int sign:new int[]{-1,1}) {
                var smoke=ParticleTypes.SOUL_FIRE_FLAME;
                int y=66+Math.clamp(15-radius,0,7);
                arena.sendParticles(smoke,.5+i,y,.5+sign*radius,5,.3,1,.3,0);
                arena.sendParticles(smoke,.5+sign*radius,y,.5+i,5,.3,1,.3,0);
            }
        }
        for (var id:members) {
            var p=players.getPlayer(id);
            if (p==null || !p.isAlive()) { out.add(id); continue; }
            if (p.level()!=arena || p.getY()<63 || p.getY()>111) {
                move(p,arena,.5,85,.5,0,45);
                eliminate(p);
            }
            if (out.contains(id)) { if (!p.isSpectator()) eliminate(p); continue; }
            if (p.isSpectator()) { out.add(id); continue; }
            if (Math.max(Math.abs(p.getX()-.5),Math.abs(p.getZ()-.5))>radius) {
                if (ticks%20==0) {
                    p.sendSystemMessage(tr("outside"),true);
                    p.hurtServer(arena,arena.damageSources().magic(),8);
                }
                if (out.contains(id)) continue;
            }
            alive.add(p);
        }
        if (!fallen && out.contains(leader)) {
            fallen=true;
            players.broadcastSystemMessage(tr("fallen"),false);
            for (var p:alive) if (loyal.contains(p.getUUID())) eliminate(p);
            alive.removeIf(p->loyal.contains(p.getUUID()));
        }
        if (alive.isEmpty() || ticks>=12000) {
            players.broadcastSystemMessage(tr("draw"),false);
            finished=true;
            return;
        }
        if (!fallen) {
            int opponents=(int)alive.stream().filter(p->!loyal.contains(p.getUUID())).count();
            if (opponents==0) { crown(first); return; }
            if (ticks%20==0 && opponents>1)
                first.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,25,Math.min(2,(opponents-2)/3),false,false));
        } else {
            var contenders=alive.stream().filter(ThroneFinale::onSeat).toList();
            var candidate=contenders.size()==1 ? contenders.getFirst() : null;
            if (claim.advance(candidate==null ? null : candidate.getUUID())) { crown(candidate); return; }
            if (candidate!=null) show(tr("claim",candidate.getName(),(319-claim.held)/20),claim.held/300f);
        }
        if (claim.held==0 && (ticks%20==0 || fallen)) show(tr(fallen ? "vacant" : "battle",radius),radius/75f);
        ticks++;
    }

    static int radius(int ticks) { return Math.max(4,75-Math.max(0,ticks-6000)/60); }
    private static boolean onSeat(ServerPlayer p) {
        return Math.abs(p.getX()-.5)<=2.5 && Math.abs(p.getZ()-.5)<=2.5
                && p.getY()>=ThroneHall.SEAT && p.getY()<ThroneHall.SEAT+1 && p.onGround();
    }

    static final class Claim {
        private UUID owner;
        private int held;
        boolean advance(UUID candidate) {
            if (!Objects.equals(owner,candidate)) { owner=candidate; held=0; }
            return owner!=null && ++held>=300;
        }
    }

    private void crown(ServerPlayer p) {
        var tag=Legend.data(server.overworld());
        var path=leader.equals(p.getUUID()) ? house : Campaign.path(p);
        if (path==Legacy.UNDECIDED) path=Legacy.FREE;
        tag.remove(PENDING);
        tag.putBoolean("throne_decided",true);
        tag.putString("ending",path==Legacy.FREE ? "peace" : "crowned");
        boolean solo=members.isEmpty();
        tag.putString("succession",solo ? "solo" : fallen ? "claim" : ticks==0 ? "peaceful" : "battle");
        tag.putString("era",path.id);
        tag.putString("ruler",p.getUUID().toString());
        tag.putString("ruler_name",p.getGameProfile().name());
        Legend.save(server.overworld(),tag);
        if (!solo) {
            hall.throne(path);
            for (var player:server.getPlayerList().getPlayers())
                if (members.contains(player.getUUID())) Powers.wandererBoost(player,false);
        }
        if (ticks==0 && !fallen) server.getPlayerList().broadcastSystemMessage(tr("peace",p.getName()),false);
        var message=tr(path==Legacy.FREE ? "freedom" : "crown",p.getName(),path.title());
        server.getPlayerList().broadcastSystemMessage(message,false);
        if (path==Legacy.SOUL) DarkAge.thunder(server.overworld());
        if (solo) {
            p.level().sendParticles(ParticleTypes.TOTEM_OF_UNDYING,p.getX(),p.getY()+1,p.getZ(),90,1,1,1,.2);
            finished=true;
            return;
        }
        show(message,1);
        arena.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,.5,74,.5,200,3,2,3,.2);
        celebration=100;
    }
}
