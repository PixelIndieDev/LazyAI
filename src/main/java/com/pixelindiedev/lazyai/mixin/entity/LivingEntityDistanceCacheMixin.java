package com.pixelindiedev.lazyai.mixin.entity;

import com.pixelindiedev.lazyai.LazyAiMod;
import com.pixelindiedev.lazyai.enums.DistanceTypeEnum;
import com.pixelindiedev.lazyai.interfaces.PlayerDistanceCacheAware;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntity.class)
public abstract class LivingEntityDistanceCacheMixin implements PlayerDistanceCacheAware {
    @Unique
    private DistanceTypeEnum cachedPlayerDistance;
    @Unique
    private int cachedPlayerDistanceEpoch;

    @Override
    public DistanceTypeEnum lazy_ai$getCachedPlayerDistance(int distanceCacheEpoch) {
        if (cachedPlayerDistance == null || cachedPlayerDistanceEpoch != distanceCacheEpoch) {
            cachedPlayerDistance = LazyAiMod.getClosestPlayerDistance((LivingEntity) (Object) this);
            cachedPlayerDistanceEpoch = distanceCacheEpoch;
        }
        return cachedPlayerDistance;
    }
}
