package de.dmonski.the_three_legacies.entity;

import de.dmonski.the_three_legacies.item.ModItems;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;

public final class Trials {
    private static final List<Element> LORDS=List.of(Element.MALAKAR,Element.VALDRIAN,Element.GORATH);
    private static final List<Element> PILLARS=List.of(Element.FIRE,Element.AURELIUS,Element.THORGRIM,Element.CHRONOS);
    static final int[][] RUNES={{4,0},{0,4},{-4,0},{0,-4}};

    public static boolean open(ServerLevel world) {
        var tag=Legend.data(world);
        if (tag.contains(ThroneFinale.PENDING) || tag.contains("throne_decided")) return false;
        for (var house:Legacy.HOUSES) if (!tag.getBooleanOr("finish_"+house.id,false)) return false;
        return true;
    }

    public static List<Element> targets(ServerPlayer p) {
        var path=Campaign.path(p);
        var data=Campaign.state(p);
        var list=new ArrayList<Element>();
        if (path==Legacy.UNDECIDED) return list;
        if (path==Legacy.FREE) {
            if (data.getBooleanOr("balance",false))
                for (int i=0;i<4;i++) if ((data.getIntOr("pillars",0)&(1<<i))==0) list.add(PILLARS.get(i));
        } else {
            if (!data.getBooleanOr(path.id+"_claimed",false)) list.add(Element.trial(path));
            for (var e:Element.GUARDIANS)
                if (e.path()==path && !Legend.dead(p.level(),e)) list.add(e);
        }
        if (list.isEmpty() && open(p.level())) list.add(Element.MALAKAR);
        return list;
    }

    public static Element target(ServerPlayer p,int slot) {
        var list=targets(p);
        if (slot>0 && slot<=list.size()) return list.get(slot-1);
        if (list.isEmpty()) return null;
        if (list.getFirst().trial()) return list.getFirst();
        return list.stream().min(Comparator.comparingDouble(e -> {
            var pos=Legend.site(p.level(),e);
            return pos==null ? Double.MAX_VALUE : pos.distSqr(p.blockPosition());
        })).orElse(null);
    }

    static boolean touch(ServerPlayer p,BlockPos pos) {
        var path=Campaign.path(p);
        if (path.required==0 || p.level().dimension()!=Level.OVERWORLD) return false;
        var trial=Element.trial(path);
        var site=Legend.site(p.level(),trial);
        if (site==null || !Legend.data(p.level()).contains(trial.id+"_owner")) return false;
        // The altar or a rune may have been destroyed during a previous fight.
        if (pos.getY()==site.getY()-1 && p.level().isEmptyBlock(pos.above())) pos=pos.above();
        boolean center=site.equals(pos);
        int rune=-1;
        for (int i=0;i<RUNES.length;i++) if (site.offset(RUNES[i][0],0,RUNES[i][1]).equals(pos)) rune=i;
        if (!center && rune<0) return false;
        var data=Campaign.state(p);
        String id=path.id;
        if (data.getBooleanOr(id+"_claimed",false)) { Campaign.say(p,"mission_done"); return true; }
        if (data.getBooleanOr(id+"_won",false) && center) {
            int free=p.getInventory().getFreeSlot();
            if (free<0) { Campaign.say(p,"space"); return true; }
            p.getInventory().setItem(free,new ItemStack(path.weapon()));
            data.putBoolean(id+"_claimed",true);
            Campaign.save(p,data);
            Campaign.say(p,"mission_done");
            return true;
        }
        if (data.getIntOr(id+"_count",0)<path.required) {
            Campaign.say(p,"hunt."+id,data.getIntOr(id+"_count",0),path.required);
            return true;
        }
        if (path!=Legacy.BLOOD && rune>=0) {
            int mask=data.getIntOr(id+"_runes",0)|(1<<rune);
            data.putInt(id+"_runes",mask);
            Campaign.save(p,data);
            p.level().sendParticles(ParticleTypes.SOUL_FIRE_FLAME,pos.getX()+.5,pos.getY()+1.1,pos.getZ()+.5,35,.3,.3,.3,.03);
            if (p.level().isEmptyBlock(pos.above())) p.level().setBlockAndUpdate(pos.above(),(path==Legacy.SOUL ? Blocks.SOUL_FIRE : Blocks.SEA_LANTERN).defaultBlockState());
            Campaign.say(p,"runes",Integer.bitCount(mask));
            return true;
        }
        boolean fullMoon=WandererVisits.night(p.level().getOverworldClockTime())
                && p.level().environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE,pos)==MoonPhase.FULL_MOON;
        if (!center || (path==Legacy.BLOOD ? !fullMoon : data.getIntOr(id+"_runes",0)!=15)) {
            Campaign.say(p,"ritual."+id);
            return true;
        }
        challenge(p,trial,site);
        return true;
    }

    private static String key(Element e,UUID owner) {
        return e.trial() ? "duel_"+e.id+"_"+owner : "throne_enemy";
    }

    static boolean valid(ServerLevel world,Sister boss) {
        return boss.getUUID().toString().equals(Legend.data(world).getStringOr(key(boss.element,boss.summoner()),""));
    }

    private static boolean challenge(ServerPlayer p,Element e,BlockPos center) {
        var level=p.level();
        String key=key(e,p.getUUID());
        var data=Legend.data(level);
        String stored=data.getStringOr(key,"");
        if (!stored.isEmpty() && level.getEntityInAnyDimension(UUID.fromString(stored)) instanceof Sister live && live.isAlive()) {
            Campaign.say(p,"active",live.getBlockX(),live.getBlockY(),live.getBlockZ());
            return false;
        }
        var boss=e.type.create(level,EntitySpawnReason.TRIGGERED);
        if (boss==null) return false;
        boss.setPos(Vec3.atBottomCenterOf(center.offset(2,0,2)));
        boss.challenge(p);
        if (!level.addFreshEntity(boss)) return false;
        data.putString(key,boss.getUUID().toString());
        Legend.save(level,data);
        Campaign.say(p,"challenge",e.title());
        return true;
    }

    static void defeat(ServerLevel level,Sister boss,DamageSource source) {
        if (!valid(level,boss)) return;
        var tag=Legend.data(level);
        var e=boss.element;
        tag.remove(key(e,boss.summoner()));
        Legend.save(level,tag);
        if (!(source.getEntity() instanceof ServerPlayer p)) return;
        if (e.trial()) {
            if (!p.getUUID().equals(boss.summoner()) || Campaign.path(p)!=e.path()) return;
            var data=Campaign.state(p);
            data.putBoolean(e.path().id+"_won",true);
            Campaign.save(p,data);
            Campaign.say(p,"claim");
            return;
        }
        String choice=tag.getStringOr("ending","");
        if (choice.equals("duel")) {
            tag.putString("ending","crowned");
            tag.putString("ruler",p.getUUID().toString());
            tag.putString("ruler_name",p.getGameProfile().name());
        } else if (choice.equals("war")) {
            int wave=tag.getIntOr("wave",0)+1;
            tag.putInt("wave",wave);
            if (wave==3) tag.putString("ending","peace");
        } else return;
        Legend.save(level,tag);
        var players=level.getServer().getPlayerList();
        players.broadcastSystemMessage(Component.translatable(tag.contains("ruler") ? "path.ruler" : "path.ending."+tag.getStringOr("ending",""),p.getName()),false);
        if (tag.getStringOr("ending","").equals("war")) {
            challenge(p,LORDS.get(tag.getIntOr("wave",0)),Legend.site(level,Element.MALAKAR));
        } else {
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,boss.getX(),boss.getY(),boss.getZ(),200,3,3,3,.18);
            for (var ally:level.players()) if (ally.distanceToSqr(boss)<48*48) {
                var personal=Campaign.state(ally);
                personal.putString("finale",tag.getStringOr("ending",""));
                Campaign.save(ally,personal);
            }
        }
    }

    static boolean atThrone(ServerPlayer p) {
        var site=Legend.site(p.level(),Element.MALAKAR);
        return site!=null && p.level().dimension()==Level.OVERWORLD && site.distSqr(p.blockPosition())<18*18
                && Legend.data(p.level()).contains("malakar_owner");
    }

    static void action(ServerPlayer p,String action) {
        var finale=Legend.data(p.level());
        if (!action.equals("balance") && (finale.contains(ThroneFinale.PENDING) || finale.contains("throne_decided"))) return;
        if (!p.isAlive() || p.isSpectator() || p.level().dimension()!=Level.OVERWORLD) {
            Campaign.say(p,"overworld"); return;
        }
        var world=p.level();
        var data=Campaign.state(p);
        if (action.equals("balance")) {
            if (Campaign.path(p)!=Legacy.FREE || !data.getBooleanOr("balance",false)) return;
            int bits=data.getIntOr("pillars",0);
            for (int i=0;i<PILLARS.size();i++) {
                var e=PILLARS.get(i);
                var site=Legend.site(world,e);
                if (site!=null && site.distSqr(p.blockPosition())<=16*16 && Legend.data(world).contains(e.id+"_owner"))
                    bits|=1<<i;
            }
            data.putInt("pillars",bits);
            Campaign.save(p,data);
            Campaign.say(p,bits==15 ? "balanced":"balance_task",Integer.bitCount(bits));
            return;
        }
        if (action.equals("return") && data.contains("return")) {
            var back=BlockPos.of(data.getLongOr("return",0L));
            if (travel(p,back)) {
                data.remove("return");
                Campaign.save(p,data);
            }
            return;
        }
        if (!open(world) || Campaign.path(p)==Legacy.UNDECIDED) return;
        var site=Legend.site(world,Element.MALAKAR);
        if (site==null) { Campaign.say(p,"search"); return; }
        if (action.equals("gate") && !atThrone(p)) {
            if (!Campaign.nearGuide(p)) { Campaign.say(p,"portal"); return; }
            world.getChunk(site);
            Legend.prepareThrone(world);
            if (!Legend.data(world).contains("malakar_owner")) { Campaign.say(p,"search"); return; }
            if (!data.contains("return")) data.putLong("return",p.blockPosition().asLong());
            if (travel(p,Legend.site(world,Element.MALAKAR).offset(0,0,5))) Campaign.save(p,data);
            return;
        }
        if (!atThrone(p) || !(action.equals("rule") || action.equals("resist"))) return;
        var tag=Legend.data(world);
        String wanted=action.equals("rule") ? "duel" : "war";
        String chosen=tag.getStringOr("ending",wanted);
        if (!chosen.equals(wanted)) { Campaign.say(p,"ending."+chosen); return; }
        if (!tag.contains("ending")) {
            tag.putString("ending",wanted);
            Legend.save(world,tag);
        }
        var enemy=wanted.equals("duel") ? Element.GORATH : LORDS.get(tag.getIntOr("wave",0));
        challenge(p,enemy,site);
    }

    private static boolean travel(ServerPlayer p,BlockPos target) {
        var level=p.level();
        level.getChunk(target);
        for (int y:new int[]{0,1,-1,2,-2,3,-3,4,-4,5,-5,6,-6}) for (int x=-2;x<=2;x++) for (int z=-2;z<=2;z++) {
            var at=target.offset(x,y,z);
            if (!WandererVisits.safe(level,at) || !level.getWorldBorder().isWithinBounds(at)) continue;
            level.sendParticles(ParticleTypes.PORTAL,p.getX(),p.getY(1),p.getZ(),100,.5,1,.5,.5);
            p.teleportTo(at.getX()+.5,at.getY(),at.getZ()+.5);
            return true;
        }
        Campaign.say(p,"blocked");
        return false;
    }
}
