package nico.bucketheads.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.RenderLayer;
import nico.bucketheads.client.renderer.BucketHeadEntityRenderer;
import nico.bucketheads.common.block.ModBlocks;
import nico.bucketheads.common.entity.ModEntities;

public class BucketheadsClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.BUCKET_HEAD_SKULL, RenderLayer.getCutout());

        EntityRendererRegistry.register(ModEntities.BUCKET_HEAD_TYPE, BucketHeadEntityRenderer::new);
    }
}
