package de.dmonski.best_mod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import de.dmonski.best_mod.entity.ModEntities;
import de.dmonski.best_mod.item.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import de.dmonski.best_mod.entity.LemonBombEntity;

public class Best_modClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.LEMON_BOMB.builtInRegistryHolder().key().identifier(),
                (EntityRendererProvider<LemonBombEntity>) ThrownItemRenderer::new);
        ClientTickEvents.END_CLIENT_TICK.register(Best_modClient::spawnPocketDemonParticles);
    }

    private static void spawnPocketDemonParticles(Minecraft client) {
        if (client.player == null || client.level == null || !client.player.getInventory().contains(stack -> stack.is(ModItems.DMONSKI))) {
            return;
        }

        double time = client.player.tickCount * 0.22D;
        double radius = 1.05D;
        Vec3 center = client.player.position().add(0.0D, 1.35D, 0.0D);
        double x = center.x + Math.cos(time) * radius;
        double y = center.y + Math.sin(time * 1.7D) * 0.25D;
        double z = center.z + Math.sin(time) * radius;

        client.level.addParticle(ParticleTypes.SOUL, x, y, z, 0.0D, 0.02D, 0.0D);
        client.level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.08D, z, 0.0D, 0.0D, 0.0D);

        if (client.player.tickCount % 18 == 0) {
            client.level.addParticle(ParticleTypes.HEART, x, y + 0.25D, z, 0.0D, 0.03D, 0.0D);
        }
    }
}
