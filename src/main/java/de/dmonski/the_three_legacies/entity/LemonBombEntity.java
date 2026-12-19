package de.dmonski.the_three_legacies.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import de.dmonski.the_three_legacies.item.Lemonade;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import de.dmonski.the_three_legacies.item.ModItems;

public class LemonBombEntity extends ThrowableItemProjectile {
    public LemonBombEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level world) {
        super(entityType, world);
    }

    public LemonBombEntity(Level world, LivingEntity owner) {
        super(ModEntities.LEMON_BOMB, owner, world, new ItemStack(ModItems.LEMON_BOMB));
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.LEMON_BOMB;
    }

    // -1 in flight, 0..59 warning, 60..259 fallout. Persist across chunk unloads.
    private int phase = -1;

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("LemonPhase", phase);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        phase = input.getIntOr("LemonPhase", -1);
    }

    @Override
    public void tick() {
        if (!level().isClientSide()) { discard(); return; }
        if (phase < 0 && !(level().isClientSide() && isNoGravity() && getItem().is(ModItems.LEMON_NUKE))) {
            super.tick();
            return;
        }
        setDeltaMovement(Vec3.ZERO);
        if (!(level() instanceof ServerLevel world)) return;
        if (phase < 60) {
            if (phase % 10 == 0) world.playSound(null, blockPosition(), SoundEvents.NOTE_BLOCK_PLING.value(),
                    SoundSource.BLOCKS, 5, phase % 20 == 0 ? 1.8f : .85f);
            world.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 5, .2, .3, .2, .03);
        } else {
            if (phase == 60) {
                setInvisible(true);
                world.explode(this, getX(), getY(), getZ(), 20, Level.ExplosionInteraction.TNT);
            }
            if (phase < 100) {
                var yellow = new DustParticleOptions(0xFFDC16, 4);
                double h = (phase - 60) * .8;
                world.sendParticles(yellow, getX(), getY()+h, getZ(), 48, 2, 1, 2, .02);
                if (h >= 22) {
                    double radius = Math.sqrt(25 - Math.pow(h - 27, 2)) * 2.6;
                    for (int i = 0; i < 32; i++) {
                        double a = i * Math.PI / 16;
                        world.sendParticles(yellow, getX()+radius*Math.cos(a), getY()+h,
                                getZ()+radius*Math.sin(a), 6, 1, .6, 1, .01);
                    }
                }
            }
            if (phase % 2 == 0) {
                var bomb = new LemonBombEntity(ModEntities.LEMON_BOMB, world);
                if (getOwner() != null) bomb.setOwner(getOwner());
                double a = random.nextDouble() * 2 * Math.PI;
                double radius = 40 * Math.sqrt(random.nextDouble());
                bomb.setPos(getX()+radius*Math.cos(a), getY()+36, getZ()+radius*Math.sin(a));
                bomb.setDeltaMovement(0, -1, 0);
                world.addFreshEntity(bomb);
            }
        }
        if (++phase >= 260) discard();
    }

    @Override
    protected void onHit(HitResult hitResult) {
        if (getItem().is(ModItems.LEMON_NUKE)) {
            if (!level().isClientSide() && phase < 0) {
                phase = 0;
                setPos(hitResult.getLocation());
                setDeltaMovement(Vec3.ZERO);
                syncVelocity = true;
                setNoGravity(true);
            }
            return;
        }
        super.onHit(hitResult);
        if (!this.level().isClientSide()) {
            // Explosion
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), 3.0f, Level.ExplosionInteraction.TNT);

            this.level().getEntities(this, this.getBoundingBox().inflate(5.0)).forEach(entity -> {
                if (entity instanceof LivingEntity livingEntity && !Lemonade.protectedFromBombs(livingEntity)) {
                    livingEntity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
                    livingEntity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
                    livingEntity.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 100, 0));
                }
            });

            this.discard();
        } else {
            // Partikel-Effekt (gelb)
            for (int i = 0; i < 30; i++) {
                this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY(), this.getZ(),
                    Math.random() - 0.5, Math.random() - 0.5, Math.random() - 0.5);
            }
        }
    }
}
