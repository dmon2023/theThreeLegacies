package de.dmonski.the_three_legacies.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import de.dmonski.the_three_legacies.entity.ModEntities;
import de.dmonski.the_three_legacies.item.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import de.dmonski.the_three_legacies.entity.LemonBombEntity;

public class TheThreeLegaciesClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.LEMON_BOMB.builtInRegistryHolder().key().identifier(),
                (EntityRendererProvider<LemonBombEntity>) ThrownItemRenderer::new);
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.SCHEINRIESE.builtInRegistryHolder().key().identifier(),
                (EntityRendererProvider<de.dmonski.the_three_legacies.entity.Scheinriese>) ScheinrieseRenderer::new);
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.STONE_GOLEM.builtInRegistryHolder().key().identifier(),
                (EntityRendererProvider<net.minecraft.world.entity.animal.golem.IronGolem>) context ->
                        new net.minecraft.client.renderer.entity.IronGolemRenderer(context) {
                            @Override public net.minecraft.resources.Identifier getTextureLocation(
                                    net.minecraft.client.renderer.entity.state.IronGolemRenderState state) {
                                return net.minecraft.resources.Identifier.fromNamespaceAndPath("the_three_legacies","textures/entity/stone_golem.png");
                            }
                        });
        for (var element : de.dmonski.the_three_legacies.entity.Element.values()) {
            Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, element.type.builtInRegistryHolder().key().identifier(),
                    (EntityRendererProvider<de.dmonski.the_three_legacies.entity.Sister>) context -> new SisterRenderer(context, element));
        }
        ClientTickEvents.END_CLIENT_TICK.register(TheThreeLegaciesClient::spawnPocketDemonParticles);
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

        if (de.dmonski.the_three_legacies.item.DamnedArmor.full(client.player)) {
            var violet = new net.minecraft.core.particles.DustParticleOptions(0xAA42FF, 1.2f);
            client.level.addParticle(violet, x, y, z, 0, 0.02, 0);
            client.level.addParticle(violet, x, y + 0.12, z, 0, 0.02, 0);
            return;
        }
        client.level.addParticle(ParticleTypes.SOUL, x, y, z, 0.0D, 0.02D, 0.0D);
        client.level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.08D, z, 0.0D, 0.0D, 0.0D);

        if (client.player.tickCount % 18 == 0) {
            client.level.addParticle(ParticleTypes.HEART, x, y + 0.25D, z, 0.0D, 0.03D, 0.0D);
        }
    }
}


