package nico.bucketheads;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import nico.bucketheads.common.block.ModBlocks;
import nico.bucketheads.common.entity.ModEntities;
import nico.bucketheads.common.item.ModItems;

public class Bucketheads implements ModInitializer {

    public static final String MOD_ID = "bucket_heads";

    @Override
    public void onInitialize() {
        ModItems.register();
        ModBlocks.register();
        ModEntities.register();
    }

    public static Identifier id(String name) {
        return Identifier.of(MOD_ID, name);
    }
}
