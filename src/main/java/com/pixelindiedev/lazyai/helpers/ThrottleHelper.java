package com.pixelindiedev.lazyai.helpers;

import com.pixelindiedev.lazyai.enums.CriticalTPSModeEnum;
import com.pixelindiedev.lazyai.enums.EntityCategoryEnum;
import com.pixelindiedev.lazyai.records.ThrottleResultRecord;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;

import static com.pixelindiedev.lazyai.LazyAiMod.criticalTPSMode;

public final class ThrottleHelper {
    public static ThrottleResultRecord shouldThrottlePushing(EntityCategoryEnum cachedCategory, LivingEntity mob, int waitingForCramming) {
        boolean isWaiting = false;

        final int ordinalToCheck = switch (cachedCategory) {
            case PET -> {
                if (mob instanceof TamableAnimal tameable)
                    yield (tameable.isTame() && tameable.isOrderedToSit()) ? CriticalTPSModeEnum.LOW.ordinal() : CriticalTPSModeEnum.NORMAL.ordinal();
                yield CriticalTPSModeEnum.LOW.ordinal();
            }
            case FARM -> {
                isWaiting = true;
                waitingForCramming++;
                yield CriticalTPSModeEnum.LOW.ordinal();
            }
            case AMBIENT -> CriticalTPSModeEnum.LOW.ordinal();
            default -> CriticalTPSModeEnum.SEVERE.ordinal();
        };

        int currentTpsMode = criticalTPSMode.ordinal();
        if (currentTpsMode > ordinalToCheck) {
            if (!isWaiting || waitingForCramming < (currentTpsMode * 40)) {
                return new ThrottleResultRecord(true, waitingForCramming);
            }
            waitingForCramming = 0;
        }
        return new ThrottleResultRecord(false, waitingForCramming);
    }

    private ThrottleHelper() {
        // prevent being initialized (error on "new ...")
    }
}
