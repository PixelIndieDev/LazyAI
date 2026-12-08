package com.pixelindiedev.lazyai.classes;

import static com.pixelindiedev.lazyai.LazyAiMod.DYNAMIC_MODE_MIN_TICK_CYCLES;

public final class TickCycleTracker {
    private int counter = 0;

    public static <T> T applyTickCycleTrackerStuff(T currentValue, T computedValue, TickCycleTracker tracker) {
        if (computedValue.equals(currentValue)) {
            tracker.counter = 0;
            return currentValue;
        }
        tracker.counter++;
        if (tracker.counter >= DYNAMIC_MODE_MIN_TICK_CYCLES) {
            tracker.counter = 0;
            return computedValue;
        }
        return currentValue;
    }
}
