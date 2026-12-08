package com.pixelindiedev.lazyai.interfaces;

import net.minecraft.core.BlockPos;

public interface VillagerCacheAccessor {
    void lazy_ai$invalidateBlockCache(BlockPos pos);
}
