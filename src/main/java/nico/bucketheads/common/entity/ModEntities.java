package nico.bucketheads.common.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.data.TrackedDataHandler;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import nico.bucketheads.Bucketheads;
import nico.bucketheads.common.entity.bucket_head.BucketHeadEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class ModEntities {
    public static final TrackedDataHandler<Float[]> FLOAT_ARRAY = TrackedDataHandler.of(
            (byteBuf, array) -> {
                byteBuf.writeInt(array.length);
                for (Float f : array) {
                    byteBuf.writeFloat(f);
                }
            },
            (byteBuf) -> {
                Float[] array = new Float[byteBuf.readInt()];
                for (int i = 0; i < array.length; i++) {
                    array[i] = byteBuf.readFloat();
                }

                return array;
            });

    private static Map<EntityType<? extends LivingEntity>, Supplier<DefaultAttributeContainer.Builder>> ATTRIBUTES = new HashMap<>();

    public static final EntityType<BucketHeadEntity> BUCKET_HEAD_TYPE = register("bucket_head", FabricEntityTypeBuilder.create(SpawnGroup.MISC, BucketHeadEntity::new).spawnableFarFromPlayer().dimensions(EntityDimensions.fixed(0.7f, 1.65f)), BucketHeadEntity::createBucketHeadAttributes);

    public static void register() {
        ModEntities.ATTRIBUTES.forEach((entityType, builderSupplier) -> FabricDefaultAttributeRegistry.register(entityType, builderSupplier.get()));

        TrackedDataHandlerRegistry.register(FLOAT_ARRAY);
    }

    private static <T extends LivingEntity> EntityType<T> register(String name, FabricEntityTypeBuilder<T> typeBuilder, Supplier<DefaultAttributeContainer.Builder> attributes) {
        return register(name, typeBuilder.build(), attributes);
    }

    private static <T extends LivingEntity> EntityType<T> register(String name, EntityType<T> type, Supplier<DefaultAttributeContainer.Builder> attributes) {
        var registeredType = Registry.register(Registries.ENTITY_TYPE, Bucketheads.id(name), type);
        ATTRIBUTES.put(registeredType, attributes);
        return registeredType;
    }
}
