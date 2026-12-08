package com.pixelindiedev.lazyai.helpers;

// LazyAI
// Copyright (c) 2025 PixelIndieDev
//
// Licensed under the GNU GENERAL PUBLIC LICENSE
// See the LICENSE file in the project root for full license information.

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ChestCacheManager {
    private static final Reference2ObjectOpenHashMap<Object, Long2ObjectOpenHashMap<List<BlockPos>>> worldCaches = new Reference2ObjectOpenHashMap<>();

    public static List<BlockPos> getCachedStorage(ServerLevel world, BlockPos center, int horizontalRange, int verticalRange) {
        final Object worldKey = world.dimension();
        Long2ObjectOpenHashMap<List<BlockPos>> worldCache;

        //get worldcache
        synchronized (worldCaches) {
            worldCache = worldCaches.get(worldKey);
            if (worldCache == null) {
                worldCache = new Long2ObjectOpenHashMap<>(256);
                worldCaches.put(worldKey, worldCache);
            }
        }

        final List<BlockPos> result = new ArrayList<>();

        final int minX = center.getX() - horizontalRange;
        final int maxX = center.getX() + horizontalRange;
        final int minY = center.getY() - verticalRange;
        final int maxY = center.getY() + verticalRange;
        final int minZ = center.getZ() - horizontalRange;
        final int maxZ = center.getZ() + horizontalRange;

        final int minChunkX = minX >> 4;
        final int maxChunkX = maxX >> 4;
        final int minChunkZ = minZ >> 4;
        final int maxChunkZ = maxZ >> 4;

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                final long chunkKey = packChunkPos(cx, cz);

                //get chests in chunks
                List<BlockPos> chunkChests;
                synchronized (worldCache) {
                    chunkChests = worldCache.get(chunkKey);
                    if (chunkChests == null) {
                        final LevelChunk chunk = world.getChunkSource().getChunkNow(cx, cz);
                        if (chunk == null) continue;
                        chunkChests = scanChunkForChests(chunk);
                        worldCache.put(chunkKey, chunkChests);
                    }
                }

                //get chests in range of entity
                for (BlockPos pos : chunkChests) {
                    final int px = pos.getX();
                    if (px < minX || px > maxX) continue;
                    final int py = pos.getY();
                    if (py < minY || py > maxY) continue;
                    final int pz = pos.getZ();
                    if (pz < minZ || pz > maxZ) continue;
                    result.add(pos);
                }
            }
        }
        return result;
    }

    public static void addChestWorld(ServerLevel world, BlockPos pos) {
        final Object worldKey = world.dimension();
        final Long2ObjectOpenHashMap<List<BlockPos>> worldCache;

        synchronized (worldCaches) {
            worldCache = worldCaches.get(worldKey);
        }

        if (worldCache != null) {
            final int chunkX = pos.getX() >> 4;
            final int chunkZ = pos.getZ() >> 4;
            final long chunkKey = packChunkPos(chunkX, chunkZ);

            synchronized (worldCache) {
                final List<BlockPos> chunkChests = worldCache.get(chunkKey);
                if (chunkChests != null && !chunkChests.contains(pos)) {
                    chunkChests.add(pos.immutable());
                }
            }
        }
    }

    public static void removeChest(ServerLevel world, BlockPos pos) {
        final Object worldKey = world.dimension();
        final Long2ObjectOpenHashMap<List<BlockPos>> worldCache;

        synchronized (worldCaches) {
            worldCache = worldCaches.get(worldKey);
        }

        if (worldCache != null) {
            final int chunkX = pos.getX() >> 4;
            final int chunkZ = pos.getZ() >> 4;
            final long chunkKey = packChunkPos(chunkX, chunkZ);

            synchronized (worldCache) {
                final List<BlockPos> chunkChests = worldCache.get(chunkKey);
                if (chunkChests != null) chunkChests.remove(pos);
            }
        }
    }

    public static void invalidateChunk(ServerLevel world, int chunkX, int chunkZ) {
        final Object worldKey = world.dimension();
        final Long2ObjectOpenHashMap<List<BlockPos>> worldCache;

        synchronized (worldCaches) {
            worldCache = worldCaches.get(worldKey);
        }

        if (worldCache != null) {
            final long chunkKey = packChunkPos(chunkX, chunkZ);
            synchronized (worldCache) {
                worldCache.remove(chunkKey);
            }
        }
    }

    public static void clearWorld(ServerLevel world) {
        final Object worldKey = world.dimension();
        synchronized (worldCaches) {
            worldCaches.remove(worldKey);
        }
    }

    private static List<BlockPos> scanChunkForChests(LevelChunk chunk) {
        final List<BlockPos> chests = new ArrayList<>(8);
        for (Map.Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
            if (entry.getValue() instanceof ChestBlockEntity) chests.add(entry.getKey().immutable());
        }
        return chests;
    }

    private static long packChunkPos(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }

    private ChestCacheManager() {
        // prevent being initialized (error on "new ...")
    }
}
