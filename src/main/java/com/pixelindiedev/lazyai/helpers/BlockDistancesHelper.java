package com.pixelindiedev.lazyai.helpers;

import com.pixelindiedev.lazyai.LazyAiMod;
import com.pixelindiedev.lazyai.config.ModConfigDefaults;

import static com.pixelindiedev.lazyai.LazyAiMod.chunksToSquaredBlocks;

public final class BlockDistancesHelper {
    //    Distance in squared blocks
    //    distance is based on simulation distance
    public static int blockDistanceClose = ModConfigDefaults.DEFAULT_BLOCK_DISTANCE_CLOSE;
    public static int blockDistanceFar = ModConfigDefaults.DEFAULT_BLOCK_DISTANCE_FAR;
    private static int simulationDistance = 0; // value is in chunks

    public static void setSimulationDistance(int newDistance) {
        if (simulationDistance != newDistance) {
            simulationDistance = newDistance;
            LazyAiMod.updateDistanceValues();
        }
    }

    public static void setBlockDistances(int closeScaling, int farScaling) {
        blockDistanceClose = chunksToSquaredBlocks(simulationDistance, closeScaling);
        blockDistanceFar = chunksToSquaredBlocks(simulationDistance, farScaling);
    }

    private BlockDistancesHelper() {
        // prevent being initialized (error on "new ...")
    }
}
