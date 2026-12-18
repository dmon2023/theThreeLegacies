package de.dmonski.best_mod.client;

import de.dmonski.best_mod.entity.ModEntities;
import de.dmonski.best_mod.item.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;

public class Best_modClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.LEMON_BOMB, FlyingItemEntityRenderer::new);
        ClientTickEvents.END_CLIENT_TICK.register(Best_modClient::spawnPocketDemonParticles);
    }

    private static void spawnPocketDemonParticles(MinecraftClient client) {
        if (client.player == null || client.world == null || !client.player.getInventory().contains(stack -> stack.isOf(ModItems.DMONSKI))) {
            return;
        }

        double time = client.player.age * 0.22D;
        double radius = 1.05D;
        Vec3d center = client.player.getPos().add(0.0D, 1.35D, 0.0D);
        double x = center.x + Math.cos(time) * radius;
        double y = center.y + Math.sin(time * 1.7D) * 0.25D;
        double z = center.z + Math.sin(time) * radius;

        client.world.addParticle(ParticleTypes.SOUL, x, y, z, 0.0D, 0.02D, 0.0D);
        client.world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.08D, z, 0.0D, 0.0D, 0.0D);

        if (client.player.age % 18 == 0) {
            client.world.addParticle(ParticleTypes.HEART, x, y + 0.25D, z, 0.0D, 0.03D, 0.0D);
        }
    }
}
