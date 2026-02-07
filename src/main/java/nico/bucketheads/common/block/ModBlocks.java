package nico.bucketheads.common.block;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import nico.bucketheads.Bucketheads;
import nico.bucketheads.common.block.skull.BucketHeadSkullBlock;
import nico.bucketheads.common.item.ModItems;

import java.util.function.Function;

public class ModBlocks {
    public static final Block BUCKET_HEAD_SKULL = register("bucket_head_skull", AbstractBlock.Settings.copy(Blocks.OAK_PLANKS), BucketHeadSkullBlock::new, new Item.Settings());

    public static void register() {

    }

    private static <T extends Block> T register(String name, AbstractBlock.Settings settings, Function<AbstractBlock.Settings, T> factory) {
        return Registry.register(Registries.BLOCK, Bucketheads.id(name), factory.apply(settings));
    }

    private static <T extends Block> T register(String name, AbstractBlock.Settings blockSettings, Function<AbstractBlock.Settings, T> factory, Item.Settings itemSettings) {
        var block = register(name, blockSettings, factory);
        ModItems.register(name, itemSettings, ($) -> new BlockItem(block, $));
        return block;
    }

    private static <T extends BlockEntity> BlockEntityType<T> registerType(String name, FabricBlockEntityTypeBuilder.Factory<T> factory, Block[] blocks) {
        return Registry.register(Registries.BLOCK_ENTITY_TYPE, Bucketheads.id(name), FabricBlockEntityTypeBuilder.create(factory, blocks).build());
    }
}
