package de.dmonski.best_mod.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import de.dmonski.best_mod.item.ModItems;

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

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (!this.level().isClientSide()) {
            // Explosion
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), 3.0f, Level.ExplosionInteraction.TNT);

            // "Lustiger" Effekt: Alle in der Nähe werden gelb (Glowing) und bekommen Blindheit (Zitronensaft im Auge)
            this.level().getEntities(this, this.getBoundingBox().inflate(5.0)).forEach(entity -> {
                if (entity instanceof LivingEntity livingEntity) {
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
