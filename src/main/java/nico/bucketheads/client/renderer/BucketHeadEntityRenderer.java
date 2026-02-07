package nico.bucketheads.client.renderer;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import nico.bucketheads.Bucketheads;
import nico.bucketheads.common.entity.bucket_head.BucketHeadEntity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class BucketHeadEntityRenderer extends GeoEntityRenderer<BucketHeadEntity> {
    public BucketHeadEntityRenderer(EntityRendererFactory.Context renderManager) {
        super(renderManager, new Model());

        this.addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void render(MatrixStack poseStack, BucketHeadEntity animatable, BakedGeoModel bakedModel, RenderLayer renderType, VertexConsumerProvider bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
                Float[] color = animatable.getDataTracker().get(BucketHeadEntity.COLOR);

                Identifier texture = Bucketheads.id("textures/block/color_overlay.png");

                RenderLayer layer = RenderLayer.getEntityTranslucent(texture);

                VertexConsumer vc = bufferSource.getBuffer(layer);

                getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, layer, vc, partialTick, packedLight, packedOverlay, color[0], color[1], color[2], 1);
            }
        });
    }

    public static class Model extends GeoModel<BucketHeadEntity> {

        @Override
        public Identifier getModelResource(BucketHeadEntity bucketHeadEntity) {
            return Bucketheads.id("geo/entity/bucket_head.geo.json");
        }

        @Override
        public Identifier getTextureResource(BucketHeadEntity bucketHeadEntity) {
            return Bucketheads.id("textures/block/bucket_head.png");
        }

        @Override
        public Identifier getAnimationResource(BucketHeadEntity bucketHeadEntity) {
            return Bucketheads.id("animations/bucket_head.animation.json");
        }
    }
}
