package de.dmonski.the_three_legacies.entity;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.Vec3;

public final class Sister extends PathfinderMob {
    public final Element element;
    private final ServerBossEvent bar;
    private final Set<UUID> warned = new HashSet<>();
    private BlockPos origin;
    private UUID enemy;
    private UUID summoner;

    void challenge(ServerPlayer p) {
        summoner = p.getUUID();
        enemy = summoner;
    }
    UUID summoner() { return summoner; }
    static final byte CAST = 90;
    private int castTicks;
    private int combatTicks;
    private int missingTicks;
    private boolean enraged;
    private final ElementalMagic magic = new ElementalMagic();

    Sister(EntityType<? extends Sister> type, Level level, Element element) {
        super(type, level);
        this.element = element;
        bar = new ServerBossEvent(UUID.randomUUID(), element.title(), element.bar, BossEvent.BossBarOverlay.NOTCHED_10);
        bar.setVisible(false);
        setPersistenceRequired();
        setNoGravity(element.style() == Element.WIND || element == Element.WATER);
    }

    BlockPos home() {
        if (origin == null) origin = blockPosition();
        return origin;
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(1,new LookAtPlayerGoal(this,Player.class,16));
    }

    @Override protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (summoner != null) out.putString("Summoner",summoner.toString());
        out.putLong("Sanctuary",home().asLong());
        if (enemy != null) out.putString("Challenger",enemy.toString());
    }

    @Override protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        origin = BlockPos.of(in.getLongOr("Sanctuary",blockPosition().asLong()));
        summoner = in.getString("Summoner").map(UUID::fromString).orElse(null);
        enemy = in.getString("Challenger").map(UUID::fromString).orElse(null);
    }

    @Override public boolean canUsePortal(boolean passengers) { return false; }
    @Override public boolean fireImmune() { return element == Element.FIRE; }
    @Override protected int decreaseAirSupply(int air) { return getMaxAirSupply(); }
    @Override public boolean causeFallDamage(double distance,float scale,DamageSource source) { return false; }
    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bar.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bar.removePlayer(p); }

    private void warn(ServerPlayer p) {
        String line = element.guardian() && Legend.fallen(p.level(),element.path()) == 3 ? "last" : element.id;
        p.sendSystemMessage(Component.translatable("legend.speech", element.title(),
                Component.translatable("legend.warn." + line)));
    }

    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer p && enemy == null) warn(p);
        return InteractionResult.SUCCESS;
    }

    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level,source,damage);
        if (!(source.getEntity() instanceof ServerPlayer p) || p.isSpectator() || damage<=0) return false;
        if (element.trial() && (!p.getUUID().equals(summoner) || Campaign.path(p)!=element.path())) return false;
        enemy = p.getUUID();
        missingTicks = 0;
        if (element.style() == Element.WIND && source.is(DamageTypeTags.IS_PROJECTILE) && random.nextFloat()<.3f) {
            setDeltaMovement(random.nextBoolean() ? 1 : -1,.35,0);
            return false;
        }
        return super.hurtServer(level,source,Math.min(50,damage));
    }

    @Override public void die(DamageSource source) {
        if (level() instanceof ServerLevel level && !isRemoved())
            if (element.guardian()) Legend.defeat(level, this, source.getEntity() instanceof ServerPlayer player ? player : null);
            else Trials.defeat(level, this, source);
        bar.removeAllPlayers();
        super.die(source);
    }

    @Override public void handleEntityEvent(byte event) {
        if (event == CAST) castTicks=14;
        else super.handleEntityEvent(event);
    }

    public float castProgress(float partial) {
        return castTicks<=0 ? 0 : (float)Math.sin((castTicks-partial)*Math.PI/14);
    }

    @Override public void tick() {
        if (castTicks>0) castTicks--;
        super.tick();
        if (!(level() instanceof ServerLevel level) || !isAlive()) return;
        if (!element.guardian() && !Trials.valid(level,this)) {
            discard();
            return;
        }
        var center = Vec3.atBottomCenterOf(home());
        if (position().distanceToSqr(center)>32*32) teleportTo(center.x,center.y,center.z);
        if (tickCount%5==0) level.sendParticles(new DustParticleOptions(element.color,1.3f),
                getX(),getY(.6),getZ(),enraged ? 12 : 3,.65,1,.65,.02);
        if (enemy == null) {
            if (tickCount%20==0) {
                for (var p : level.players()) if (distanceToSqr(p)<225 && warned.add(p.getUUID())) warn(p);
                if (distanceToSqr(center)>4) setDeltaMovement(center.subtract(position()).normalize().scale(.35));
            }
            return;
        }
        var p = level.getServer().getPlayerList().getPlayer(enemy);
        if (p==null || p.level()!=level || !p.isAlive() || p.isSpectator() || p.position().distanceToSqr(center)>48*48) {
            if (!element.guardian() && missingTicks%20==0) {
                for (var candidate:level.players()) {
                    if (!candidate.isAlive() || candidate.isSpectator() || candidate.position().distanceToSqr(center)>18*18) continue;
                    if (element.trial() && !candidate.getUUID().equals(summoner)) continue;
                    enemy=candidate.getUUID();
                    break;
                }
            }
            if (++missingTicks>=200) {
                enemy=null;
                combatTicks=0;
                bar.setVisible(false);
                magic.clear();
                teleportTo(center.x,center.y,center.z);
            }
            return;
        }
        missingTicks=0;
        bar.setVisible(true);
        bar.setProgress(getHealth()/getMaxHealth());
        if (!enraged && getHealth()<=250) {
            enraged=true;
            bar.setDarkenScreen(true);
            level.sendParticles(new DustParticleOptions(element.color,2),getX(),getY(.5),getZ(),100,1,1,1,.1);
            for (var viewer : bar.getPlayers()) viewer.sendSystemMessage(Component.translatable("legend.phase",element.title()));
        }
        if (combatTicks%320==0) level.playSound(null,blockPosition(),element.style().music,SoundSource.MUSIC,2,1);
        getLookControl().setLookAt(p,40,40);
        var delta = p.position().subtract(position());
        if (element.style()==Element.WIND || element==Element.WATER) {
            Vec3 offset = element.style()==Element.WIND ? new Vec3(5*Math.cos(combatTicks*.04),4,5*Math.sin(combatTicks*.04)) : Vec3.ZERO;
            setDeltaMovement(delta.add(offset).normalize().scale(element==Element.WATER ? .48 : .32));
        } else if (combatTicks%10==0) getNavigation().moveTo(p,1.05);
        int fallen = element.guardian() ? Legend.fallen(level,element.path()) : element.trial() ? 1 : 3;
        float power = 1 + .2f*fallen;
        if (combatTicks%24==0 && distanceToSqr(p)<10) p.hurtServer(level,damageSources().mobAttack(this),10*power);
        magic.tick(level,this,p,combatTicks++,enraged,power,fallen);
    }
}
