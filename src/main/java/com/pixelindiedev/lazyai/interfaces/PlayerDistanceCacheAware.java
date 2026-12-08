package com.pixelindiedev.lazyai.interfaces;

import com.pixelindiedev.lazyai.enums.DistanceTypeEnum;

public interface PlayerDistanceCacheAware {
    DistanceTypeEnum lazy_ai$getCachedPlayerDistance(int distanceCacheEpoch);
}
