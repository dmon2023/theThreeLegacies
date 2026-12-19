package de.dmonski.the_three_legacies.entity;

import java.util.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.*;

public final class Legend {
    private static final Identifier KEY = Identifier.fromNamespaceAndPath("the_three_legacies", "sisters");

    static int serial(ServerLevel level,Element e) {
        return level.getServer().getCommandStorage().get(KEY).getIntOr(e.id+"_serial",0);
    }

    static CompoundTag data(ServerLevel level) {
        return level.getServer().getCommandStorage().get(KEY).copy();
    }

    static void save(ServerLevel level, CompoundTag tag) {
        level.getServer().getCommandStorage().set(KEY, tag);
    }

    public static boolean dead(ServerLevel level, Element e) {
        return data(level).getBooleanOr(e.id + "_dead", false);
    }

    static int fallen(ServerLevel level, Legacy path) {
        var tag = data(level);
        int count = 0;
        for (var e : Element.GUARDIANS) if (e.path()==path && tag.getBooleanOr(e.id+"_dead",false)) count++;
        return count;
    }

    public static BlockPos site(ServerLevel level, Element e) {
        var tag = data(level);
        return tag.contains(e.id) ? BlockPos.of(tag.getLongOr(e.id, 0L)) : null;
    }

    public static void register() {
        for (var e : Element.values()) e.registerAttributes();
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (!(entity instanceof Sister sister)) return;
            var e = sister.element;
            if (!e.guardian()) return;
            var tag = data(level);
            String owner = e.id + "_owner";
            String uuid = entity.getUUID().toString();
            if (tag.getBooleanOr(e.id+"_dead",false) || !uuid.equals(tag.getStringOr(owner, uuid))) {
                entity.discard();
                return;
            }
            tag.putString(owner, uuid);
            tag.putLong(e.id, sister.home().asLong());
            save(level, tag);
        });

        ServerChunkEvents.CHUNK_LOAD.register((level, chunk, generated) -> {
            if (!generated || level.dimension() != Level.OVERWORLD) return;
            var tag = data(level);
            for (var e : Element.SITES) {
                if (!tag.contains(e.id) || tag.contains(e.id + "_owner")) continue;
                if (chunk.getPos().contains(BlockPos.of(tag.getLongOr(e.id, 0L)))) {
                    tag.putBoolean(e.id + "_fresh", true);
                    save(level, tag);
                }
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            var level = server.overworld();
            if (server.getTickCount() % 10 != 0) return;
            for (var e : Element.SITES) plan(level, e);
            DarkAge.tick(level);
        });
    }

    // Only the generation callback grants permission to build. A loaded old chunk
    // can never become an arena, even if it matches the seed and biome.
    static void prepareThrone(ServerLevel world) { plan(world,Element.MALAKAR); }

    private static void plan(ServerLevel level, Element e) {
        var tag = data(level);
        if (tag.contains(e.id + "_owner") || tag.getBooleanOr(e.id+"_dead",false)) return;
        var pos = tag.contains(e.id) ? BlockPos.of(tag.getLongOr(e.id,0L)) : null;
        if (pos == null) {
            search(level,e,tag);
            return;
        }
        if (!level.hasChunkAt(pos)) return;
        if (!tag.getBooleanOr(e.id + "_fresh", false)) {
            tag.remove(e.id);
            save(level,tag);
            return;
        }
        // Full chunks can become available before their entities have loaded.
        if (e.guardian() && !level.areEntitiesLoaded(ChunkPos.pack(pos))) return;
        if (e == Element.FIRE && !Sanctuary.dryVolcanoSite(level, pos)) {
            tag.remove(e.id);
            tag.remove(e.id + "_fresh");
            save(level,tag);
            return;
        }
        BlockPos center = Sanctuary.build(level, e, pos);
        if (!e.guardian()) {
            tag.putLong(e.id,center.asLong());
            tag.putString(e.id+"_owner","altar");
            tag.remove(e.id+"_fresh");
            save(level,tag);
            return;
        }
        var boss = e.type.create(level, EntitySpawnReason.STRUCTURE);
        if (boss == null) return;
        boss.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(center));
        if (level.addFreshEntity(boss)) {
            var updated = data(level);
            updated.remove(e.id + "_fresh");
            save(level, updated);
        }
    }

    private static final Map<ServerLevel, Set<Element>> PENDING = new WeakHashMap<>();

    private static void search(ServerLevel level, Element e, CompoundTag tag) {
        var pending = PENDING.computeIfAbsent(level, key -> EnumSet.noneOf(Element.class));
        if (pending.contains(e)) return;
        var spawn = level.getRespawnData().pos();
        var biomes = level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes();
        boolean oceanWorld = biomes.stream().anyMatch(b -> b.is(BiomeTags.IS_DEEP_OCEAN));
        int attempt = tag.getIntOr(e.id + "_attempt", 0);
        // Probe biome noise and the region index without generating remote chunks.
        for (int i = 0; i < 32; i++) {
            var rng = new Random(level.getSeed() ^ (e.ordinal()+1L)*0x9E3779B97F4A7C15L ^ attempt*7919L);
            double angle = (e.ordinal() + .1 + rng.nextDouble()*.8) * Math.PI / 2;
            double radius = (e.trial() ? 500 + rng.nextInt(750) : 1500 + rng.nextInt(2500)) + Math.min(12000, attempt / 4);
            var cp = ChunkPos.containing(spawn.offset((int)(radius*Math.cos(angle)),0,(int)(radius*Math.sin(angle))));
            var p = cp.getMiddleBlockPosition(switch(e) {
                case FIRE -> 80;
                case WATER -> 35;
                case WIND -> 245;
                case EARTH -> -32;
                case LUMINA,SERAPHIEL,MALAKAR -> 210;
                case MORDAIN,THORGRIM,KHARUM -> 16;
                default -> 75;
            });
            tag.putInt(e.id + "_attempt", ++attempt);
            if (!level.getWorldBorder().isWithinBounds(p) || level.hasChunkAt(p)) continue;
            var biome = level.getUncachedBiome(p.getX(), 60, p.getZ());
            if (e == Element.WATER && oceanWorld && !biome.is(BiomeTags.IS_DEEP_OCEAN)) continue;
            if (e == Element.FIRE && (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER))) continue;
            pending.add(e);
            level.getChunkSource().chunkMap.read(cp).whenCompleteAsync((chunk, error) -> {
                pending.remove(e);
                if (error != null || chunk.isPresent() || level.hasChunkAt(p)) return;
                var current = data(level);
                if (current.contains(e.id)) return;
                for (var other:Element.SITES) {
                    if (current.contains(other.id) && cp.contains(BlockPos.of(current.getLongOr(other.id,0L)))) return;
                }
                current.putLong(e.id, p.asLong());
                save(level,current);
            }, level.getServer());
            break;
        }
        save(level,tag);
    }

    static void defeat(ServerLevel level, Sister sister, ServerPlayer winner) {
        var tag = data(level);
        var e = sister.element;
        if (tag.getBooleanOr(e.id+"_dead",false) || !sister.getUUID().toString().equals(tag.getStringOr(e.id + "_owner",""))) return;
        tag.putBoolean(e.id + "_dead", true);
        save(level,tag);
        var reward = Campaign.relic(level,e);
        // Creative inventory insertion can silently consume an item when full.
        int slot = winner == null ? -1 : winner.getInventory().getFreeSlot();
        if (slot >= 0) {
            winner.getInventory().setItem(slot, reward);
            winner.sendSystemMessage(Component.translatable("legend.reward", reward.getHoverName()));
        } else {
            var pos = winner == null ? sister.position() : winner.position();
            var drop = new ItemEntity(level, pos.x, pos.y + .5, pos.z, reward, 0, 0, 0);
            drop.setUnlimitedLifetime();
            drop.setPermanentlyInvulnerable(true);
            drop.setGlowingTag(true);
            drop.setNoGravity(true);
            drop.setNoPickUpDelay();
            level.addFreshEntity(drop);
            if (winner != null) winner.sendSystemMessage(Component.translatable("legend.reward_full",
                    reward.getHoverName(), winner.getBlockX(), winner.getBlockY(), winner.getBlockZ()));
        }
        level.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("legend.fallen",
                e.title(), Component.translatable("legend.verse." + e.id)), false);
    }
}
