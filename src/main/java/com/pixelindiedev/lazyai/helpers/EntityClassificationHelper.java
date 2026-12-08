package com.pixelindiedev.lazyai.helpers;

import com.pixelindiedev.lazyai.enums.EntityCategoryEnum;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypeIds;

public final class EntityClassificationHelper {
    public static EntityCategoryEnum getEntityCategory(ResourceKey<EntityType<?>> type) {
        if (EntityClassificationHelper.canBePet(type)) return EntityCategoryEnum.PET;
        else if (EntityClassificationHelper.isEntityFarmAnimal(type)) return EntityCategoryEnum.FARM;
        else if (EntityClassificationHelper.isAmbientAnimal(type)) return EntityCategoryEnum.AMBIENT;
        else return EntityCategoryEnum.OTHER;
    }

    private static boolean isEntityFarmAnimal(ResourceKey<EntityType<?>> type) {
        return (type == EntityTypeIds.PIG || type == EntityTypeIds.SHEEP || type == EntityTypeIds.COW || type == EntityTypeIds.CHICKEN);
    }

    private static boolean isAmbientAnimal(ResourceKey<EntityType<?>> type) {
        return (isWaterAmbientAnimal(type) || type == EntityTypeIds.BAT || type == EntityTypeIds.PARROT || type == EntityTypeIds.BEE);
    }

    private static boolean isWaterAmbientAnimal(ResourceKey<EntityType<?>> type) {
        return (type == EntityTypeIds.AXOLOTL || type == EntityTypeIds.COD || type == EntityTypeIds.GLOW_SQUID || type == EntityTypeIds.SQUID || type == EntityTypeIds.SALMON || type == EntityTypeIds.TADPOLE || type == EntityTypeIds.TROPICAL_FISH);
    }

    private static boolean canBePet(ResourceKey<EntityType<?>> type) {
        return (type == EntityTypeIds.CAT || type == EntityTypeIds.WOLF);
    }

    private EntityClassificationHelper() {
        // prevent being initialized (error on "new ...")
    }
}
