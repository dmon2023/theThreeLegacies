package de.dmonski.the_three_legacies.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class Scheinriese extends WanderingTrader {
    private long visitEnd = -1;
    private int fading;

    public Scheinriese(EntityType<? extends WanderingTrader> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    private static final int AURA_RADIUS = 8;

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        return true;
    }

    @Override public boolean fireImmune() { return true; }

    // Regeneration II heals every 25 ticks. Refresh on that same cadence.
    private static final int AURA_INTERVAL = 25;

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server) || !isAlive()) return;
        boolean expired = visitEnd >= 0 ? server.getLevelData().getGameTime() >= visitEnd
                : server.dimension() != Level.OVERWORLD || !WandererVisits.night(server.getOverworldClockTime());
        if (expired || fading > 0) {
            depart(server);
            return;
        }
        if (tickCount % AURA_INTERVAL != 0) return;

        for (Player player : server.players()) {
            if (!player.isAlive() || player.isSpectator() || distanceToSqr(player) > AURA_RADIUS * AURA_RADIUS) continue;

            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 2 * AURA_INTERVAL, 1, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 2 * AURA_INTERVAL, 1, true, false, true));
            // Saturation is instant, so apply it for a single tick per pulse.
            player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 1, 1, true, false, false));
        }
    }

    void visitUntil(long time) { visitEnd = time; }

    @Override public boolean canUsePortal(boolean passengers) { return false; }

    // Desert encounters are local to loaded chunks. Lantern visits keep their absolute deadline.
    @Override public boolean shouldBeSaved() { return visitEnd >= 0 && fading == 0 && super.shouldBeSaved(); }

    @Override protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putLong("VisitEnd",visitEnd);
    }

    @Override protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        visitEnd = in.getLongOr("VisitEnd",-1);
    }

    private void depart(ServerLevel server) {
        if (fading == 0) {
            setNoAi(true);
            for (var player : server.players()) {
                if (distanceToSqr(player) <= 100*100)
                    player.sendSystemMessage(Component.translatable(visitEnd < 0 ? "wanderer.dawn" : "wanderer.farewell"));
            }
        }
        if (fading % 2 == 0) {
            server.sendParticles(WandererVisits.GOLD,getX(),getY(fading/40.0),getZ(),8,.35,.3,.35,.035);
        }
        if (++fading >= 40) {
            server.sendParticles(WandererVisits.GOLD,getX(),getY(.5),getZ(),55,.5,.75,.5,.07);
            discard();
        }
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 12));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.5));
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (fading == 0 && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            WandererVisits.gift(serverPlayer);
            Campaign.guide(serverPlayer);
        }
        return InteractionResult.SUCCESS;
    }
    @Override public int getAmbientSoundInterval() { return 600; }
    @Override protected SoundEvent getAmbientSound() { return ModEntities.TUR_TUR; }
}
