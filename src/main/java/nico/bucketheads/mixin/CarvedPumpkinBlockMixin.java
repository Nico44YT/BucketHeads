package nico.bucketheads.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CarvedPumpkinBlock;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPatternBuilder;
import net.minecraft.block.pattern.CachedBlockPosition;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.predicate.block.BlockStatePredicate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import nico.bucketheads.common.entity.ModEntities;
import nico.bucketheads.common.entity.bucket_head.BucketHeadEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(CarvedPumpkinBlock.class)
public abstract class CarvedPumpkinBlockMixin {

    @Shadow
    @Final
    private static Predicate<BlockState> IS_GOLEM_HEAD_PREDICATE;

    @Shadow
    private static void spawnEntity(World world, BlockPattern.Result patternResult, Entity entity, BlockPos pos) {
    }

    @Unique
    @Nullable
    private BlockPattern bucketHeadDispenserPattern;
    @Unique
    @Nullable
    private BlockPattern bucketHeadPattern;

    @Inject(method = "canDispense", at = @At("RETURN"), cancellable = true)
    public void bucket_heads$canDispense(WorldView world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(cir.getReturnValue() || bucket_heads$getBucketHeadDispenserPattern().searchAround(world, pos) != null);
    }

    @Unique PlayerEntity bucket_heads$placer;
    @Unique ItemPlacementContext bucket_heads$context;

    @Inject(method = "getPlacementState", at = @At("HEAD"))
    public void bucket_heads$getPlacementState(ItemPlacementContext ctx, CallbackInfoReturnable<BlockState> cir) {
        bucket_heads$placer = ctx.getPlayer();
        bucket_heads$context = ctx;
    }

    @Inject(method = "trySpawnEntity", at = @At("TAIL"))
    public void bucket_heads$trySpawnEntity(World world, BlockPos pos, CallbackInfo ci) {
        BlockPattern.Result result = this.bucket_heads$getBucketHeadPattern().searchAround(world, pos);
        if (result != null) {
            BucketHeadEntity bucketHeadEntity = ModEntities.BUCKET_HEAD_TYPE.create(world);
            if (bucketHeadEntity != null && bucket_heads$placer != null) {
                bucketHeadEntity.setOwner(bucket_heads$placer.getUuid());
                bucketHeadEntity.setDormant(result.translate(0, 2, 0).getBlockPos(), bucket_heads$context.getHorizontalPlayerFacing().getOpposite());
                spawnEntity(world, result, bucketHeadEntity, result.translate(0, 2, 0).getBlockPos());
                bucket_heads$placer = null;
            }
        }
    }

    @Unique
    private BlockPattern bucket_heads$getBucketHeadDispenserPattern() {
        if (this.bucketHeadDispenserPattern == null) {
            this.bucketHeadDispenserPattern = BlockPatternBuilder.start().aisle(" ", "I", "#")
                    .where('I', CachedBlockPosition.matchesBlockState(BlockStatePredicate.forBlock(Blocks.IRON_BLOCK)))
                    .where('#', CachedBlockPosition.matchesBlockState(BlockStatePredicate.forBlock(Blocks.BARREL)))
                    .build();
        }

        return this.bucketHeadDispenserPattern;
    }

    @Unique
    private BlockPattern bucket_heads$getBucketHeadPattern() {
        if (this.bucketHeadPattern == null) {
            this.bucketHeadPattern = BlockPatternBuilder.start().aisle("^", "I", "#")
                    .where('^', CachedBlockPosition.matchesBlockState(IS_GOLEM_HEAD_PREDICATE))
                    .where('I', CachedBlockPosition.matchesBlockState(BlockStatePredicate.forBlock(Blocks.IRON_BLOCK)))
                    .where('#', CachedBlockPosition.matchesBlockState(BlockStatePredicate.forBlock(Blocks.BARREL)))
                    .build();
        }

        return this.bucketHeadPattern;
    }
}
