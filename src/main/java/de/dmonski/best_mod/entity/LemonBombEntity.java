package de.dmonski.best_mod.entity;

import de.dmonski.best_mod.item.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public class LemonBombEntity extends ThrownItemEntity {
    public LemonBombEntity(EntityType<? extends ThrownItemEntity> entityType, World world) {
        super(entityType, world);
    }

    public LemonBombEntity(World world, LivingEntity owner) {
        super(ModEntities.LEMON_BOMB, owner, world);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.LEMON_BOMB;
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient) {
            // Explosion
            this.getWorld().createExplosion(this, this.getX(), this.getY(), this.getZ(), 3.0f, World.ExplosionSourceType.TNT);
            
            // "Lustiger" Effekt: Alle in der Nähe werden gelb (Glowing) und bekommen Blindheit (Zitronensaft im Auge)
            this.getWorld().getOtherEntities(this, this.getBoundingBox().expand(5.0)).forEach(entity -> {
                if (entity instanceof LivingEntity livingEntity) {
                    livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 100, 0));
                    livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 200, 0));
                    livingEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 100, 0));
                }
            });

            this.discard();
        } else {
            // Partikel-Effekt (gelb)
            for (int i = 0; i < 30; i++) {
                this.getWorld().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY(), this.getZ(), 
                    Math.random() - 0.5, Math.random() - 0.5, Math.random() - 0.5);
            }
        }
    }
}
