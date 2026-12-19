package de.dmonski.best_mod.entity;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class Scheinriese extends WanderingTrader {
    private static final Identifier OWNER = Identifier.fromNamespaceAndPath("best_mod", "scheinriese");

    public Scheinriese(EntityType<? extends WanderingTrader> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    private static final int AURA_RADIUS = 8;
    // Regeneration II heals every 25 ticks. Refresh on that same cadence.
    private static final int AURA_INTERVAL = 25;

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server) || !isAlive() || tickCount % AURA_INTERVAL != 0) return;

        for (Player player : server.players()) {
            if (!player.isAlive() || player.isSpectator() || distanceToSqr(player) > AURA_RADIUS * AURA_RADIUS) continue;

            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 2 * AURA_INTERVAL, 1, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 2 * AURA_INTERVAL, 1, true, false, true));
            // Saturation is instant, so apply it for a single tick per pulse.
            player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 1, 1, true, false, false));
        }
    }

    static boolean exists(ServerLevel level) {
        return level.getServer().getCommandStorage().get(OWNER).contains("uuid");
    }

    static void registerUniqueness() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (!(entity instanceof Scheinriese)) return;
            var storage = level.getServer().getCommandStorage();
            String uuid = entity.getUUID().toString();
            if (!exists(level)) {
                var tag = new CompoundTag();
                tag.putString("uuid", uuid);
                storage.set(OWNER, tag);
            } else if (!uuid.equals(storage.get(OWNER).getStringOr("uuid", ""))) {
                entity.discard();
            }
        });
    }

    @Override
    public void remove(RemovalReason reason) {
        // Unloading a chunk or changing dimensions keeps the reservation.
        if (reason.shouldDestroy() && level() instanceof ServerLevel level) {
            var storage = level.getServer().getCommandStorage();
            if (getUUID().toString().equals(storage.get(OWNER).getStringOr("uuid", ""))) {
                storage.set(OWNER, new CompoundTag());
            }
        }
        super.remove(reason);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 12));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.5));
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
            de.dmonski.best_mod.item.DamnedCompass.guide(serverPlayer);
        return InteractionResult.SUCCESS;
    }
    @Override public int getAmbientSoundInterval() { return 600; }
    @Override protected SoundEvent getAmbientSound() { return ModEntities.TUR_TUR; }
}
