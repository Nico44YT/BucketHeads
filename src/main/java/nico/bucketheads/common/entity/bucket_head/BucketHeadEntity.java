package nico.bucketheads.common.entity.bucket_head;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.WanderAroundPointOfInterestGoal;
import net.minecraft.entity.ai.goal.WanderNearTargetGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EntityView;
import net.minecraft.world.World;
import nico.bucketheads.common.entity.ModEntities;
import nico.bucketheads.common.entity.goal.MeleeSweepAttackGoal;
import nico.bucketheads.util.color.ColorHelper;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Optional;
import java.util.UUID;

public class BucketHeadEntity extends PathAwareEntity implements Tameable, Angerable, GeoEntity {
    private static final Float[] DEFAULT_COLOR = new Float[]{
            219 / 255f,
            166 / 255f,
            145 / 255f
    };

    private static final String OWNER_KEY = "Owner";
    private static final TrackedData<Optional<UUID>> OWNER_UUID = DataTracker.registerData(BucketHeadEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);

    private static final TrackedData<Integer> ANGER_TIMER = DataTracker.registerData(BucketHeadEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Optional<UUID>> ANGRY_AT = DataTracker.registerData(BucketHeadEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);

    public static final TrackedData<Float[]> COLOR = DataTracker.registerData(BucketHeadEntity.class, ModEntities.FLOAT_ARRAY);

    public static final TrackedData<Integer> ACTIVATION_TICKS = DataTracker.registerData(BucketHeadEntity.class, TrackedDataHandlerRegistry.INTEGER);
    public static final TrackedData<Boolean> IS_ACTIVE = DataTracker.registerData(BucketHeadEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    public static final TrackedData<Boolean> IS_DORMANT = DataTracker.registerData(BucketHeadEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    public static final TrackedData<BlockPos> DORMANT_POS = DataTracker.registerData(BucketHeadEntity.class, TrackedDataHandlerRegistry.BLOCK_POS);
    public static final TrackedData<Integer> DORMANT_DIR = DataTracker.registerData(BucketHeadEntity.class, TrackedDataHandlerRegistry.INTEGER);

    public int activationTicks = 0;

    public BucketHeadEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createBucketHeadAttributes() {
        return createLivingAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 50)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.3)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
                .add(EntityAttributes.GENERIC_ARMOR, 2)
                .add(EntityAttributes.GENERIC_ARMOR_TOUGHNESS, 0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0)
                .add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 7.5);
    }

    @Override
    public @Nullable UUID getOwnerUuid() {
        return getDataTracker().get(OWNER_UUID).orElseGet(() -> null);
    }

    public void setOwner(UUID uuid) {
        getDataTracker().set(OWNER_UUID, Optional.of(uuid));
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack handStack = player.getStackInHand(hand);

        if (handStack.getItem() instanceof DyeItem item) {
            getWorld().playSoundFromEntity(null, this, SoundEvents.ITEM_DYE_USE, SoundCategory.PLAYERS, 1.0F, 1.0F);

            var dyeColors = ColorHelper.toObjArray(item.getColor().getColorComponents());
            var currentColors = getDataTracker().get(COLOR);

            if(currentColors == DEFAULT_COLOR) currentColors = dyeColors;

            getDataTracker().set(COLOR, ColorHelper.blendColors(currentColors, dyeColors));
            handStack.decrement(1);
            return ActionResult.SUCCESS;
        }

        if (handStack.getItem() == Items.WATER_BUCKET) {
            getDataTracker().set(COLOR, DEFAULT_COLOR);

            getWorld().playSoundFromEntity(null, this, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.NEUTRAL, 1, 1);

            return ActionResult.SUCCESS;
        }

        return super.interactMob(player, hand);
    }

    @Override
    public void tick() {
        super.tick();
        this.dataTracker.set(ACTIVATION_TICKS, this.activationTicks);

        LivingEntity target = getTarget();

        // Clear invalid target
        if (target != null && !target.isAlive()) {
            setTarget(null);
            target = null;
            getDataTracker().set(IS_ACTIVE, false);
            activationTicks = 0;
        }

        if(isAtDormantPos() && !isDormant() && !getDataTracker().get(IS_ACTIVE) && activationTicks == 0) {
            this.refreshPositionAndAngles(
                    getDataTracker().get(DORMANT_POS),
                    getDormantDir().asRotation(), 0
            );

            this.getDataTracker().set(IS_DORMANT, true);
        }

        // Handle waking up while dormant
        if (isDormant()) {
            if (target != null
                    && squaredDistanceTo(target) <= 100.0
                    && !getDataTracker().get(IS_ACTIVE)) {

                activationTicks++;

                if (activationTicks >= 60) {
                    getDataTracker().set(IS_ACTIVE, true);
                    getDataTracker().set(IS_DORMANT, false);
                    activationTicks = 0;
                }
            } else {
                activationTicks = 0;
            }

            // Fully freeze entity while dormant
            setVelocity(Vec3d.ZERO);
            velocityDirty = true;

            float yaw = getDormantDir().asRotation();
            setYaw(yaw);
            setBodyYaw(yaw);
            setHeadYaw(yaw);
            setPitch(0);

            navigation.stop();
            return; // IMPORTANT: do not run active logic while dormant
        }

        // Return to dormant position when idle and active
        if (target == null
                && getNavigation().isIdle()
                && !isAtDormantPos()) {
            updateDormantPos();
        }
    }


    @Override
    protected void initGoals() {
        super.initGoals();

        this.goalSelector.add(1, new MeleeSweepAttackGoal(this, 1.0, true));
        this.goalSelector.add(2, new WanderNearTargetGoal(this, 0.9, 32.0F));
        this.goalSelector.add(2, new WanderAroundPointOfInterestGoal(this, 0.6, false));

        this.targetSelector.add(2, new RevengeGoal(this, LivingEntity.class));
        this.targetSelector.add(3, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, true, false, this::shouldAngerAt));
        this.targetSelector.add(3, new ActiveTargetGoal<>(this, MobEntity.class, 5, false, false, entity -> entity instanceof Monster));
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(OWNER_UUID, Optional.empty());

        this.dataTracker.startTracking(ANGER_TIMER, 0);
        this.dataTracker.startTracking(ANGRY_AT, Optional.empty());

        this.dataTracker.startTracking(COLOR, DEFAULT_COLOR);

        this.dataTracker.startTracking(ACTIVATION_TICKS, 0);
        this.dataTracker.startTracking(IS_ACTIVE, false);
        this.dataTracker.startTracking(IS_DORMANT, true);
        this.dataTracker.startTracking(DORMANT_POS, BlockPos.ORIGIN);
        this.dataTracker.startTracking(DORMANT_DIR, Direction.NORTH.getHorizontal());
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putUuid(OWNER_KEY, getOwnerUuid());

        nbt.putInt(ANGER_TIME_KEY, getAngerTime());
        maybeGetAngryAt().ifPresent(target -> nbt.putUuid(ANGRY_AT_KEY, target));

        nbt.putIntArray("Color", ColorHelper.floatsToInt(ColorHelper.toPrimitive(getDataTracker().get(COLOR))));

        nbt.putBoolean("IsActive", getDataTracker().get(IS_ACTIVE));
        nbt.putBoolean("IsDormant", isDormant());
        nbt.putLong("DormantPos", getDormantPos().asLong());
        nbt.putInt("DormantDir", getDormantDir().getHorizontal());
        nbt.putInt("ActivationTicks", activationTicks);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        setOwner(nbt.getUuid(OWNER_KEY));

        setAngerTime(nbt.getInt(ANGER_TIME_KEY));
        if (nbt.contains(ANGRY_AT_KEY)) setAngryAt(nbt.getUuid(ANGRY_AT_KEY));

        getDataTracker().set(COLOR, ColorHelper.toObjArray(ColorHelper.intsToFloats(nbt.getIntArray("Color"))));

        getDataTracker().set(IS_ACTIVE, nbt.getBoolean("IsActive"));
        getDataTracker().set(IS_DORMANT, nbt.getBoolean("IsDormant"));
        getDataTracker().set(DORMANT_POS, BlockPos.fromLong(nbt.getLong("DormantPos")));
        getDataTracker().set(DORMANT_DIR, nbt.getInt("DormantDir"));
        this.dataTracker.set(ACTIVATION_TICKS, this.activationTicks = nbt.getInt("ActivationTicks"));
    }

    public void setDormant(BlockPos blockPos, Direction opposite) {
        getDataTracker().set(DORMANT_POS, blockPos);
        getDataTracker().set(DORMANT_DIR, opposite.getHorizontal());
    }

    public Direction getDormantDir() {
        return Direction.fromHorizontal(getDataTracker().get(DORMANT_DIR));
    }

    public BlockPos getDormantPos() {
        return getDataTracker().get(DORMANT_POS);
    }

    public void setDormant(boolean dormant) {
        getDataTracker().set(IS_DORMANT, dormant);
    }

    public boolean isDormant() {
        return getDataTracker().get(IS_DORMANT);
    }

    private void updateDormantPos() {
        BlockPos pos = getDormantPos();
        this.getNavigation().startMovingTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.7);
    }

    private boolean isAtDormantPos() {
        BlockPos restPos = getDormantPos();
        return restPos.isWithinDistance(this.getBlockPos(), 1.6f);
    }

    @Override
    public boolean canTarget(EntityType<?> type) {
        return type.create(getWorld()) instanceof Monster || type.create(getWorld()) instanceof HostileEntity;
    }

    @Override
    public EntityView method_48926() {
        return getWorld();
    }

    // * Angerable * //
    @Override
    public int getAngerTime() {
        return getDataTracker().get(ANGER_TIMER);
    }

    @Override
    public void setAngerTime(int angerTime) {
        getDataTracker().set(ANGER_TIMER, angerTime);
    }

    @Override
    public @Nullable UUID getAngryAt() {
        return maybeGetAngryAt().orElseGet(() -> null);
    }

    public Optional<UUID> maybeGetAngryAt() {
        return dataTracker.get(ANGRY_AT);
    }

    @Override
    public void setAngryAt(@Nullable UUID angryAt) {
        dataTracker.set(ANGRY_AT, Optional.ofNullable(angryAt));
    }

    @Override
    public void chooseRandomAngerTime() {

    }

    public boolean shouldAttack(LivingEntity living) {
        return living instanceof Monster;
    }

    //region // * GeckoLib * //
    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation ACTIVATE_ANIM = RawAnimation.begin().thenPlay("activate");
    private static final RawAnimation STATUE_ANIM = RawAnimation.begin().thenPlayAndHold("statue");
    private static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("attack");
    private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenPlay("walk");

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return geoCache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "attack_controller", 2, this::attackController));
    }

    boolean activationReset = false;
    private PlayState attackController(AnimationState<BucketHeadEntity> state) {
        var controller = state.getController();

        if (isDormant()) {
            if (this.getDataTracker().get(ACTIVATION_TICKS) > 0) {
                if(!activationReset) {
                    controller.forceAnimationReset();
                    activationReset = true;
                }
                controller.setAnimation(ACTIVATE_ANIM);
                activationReset = false;
                return PlayState.CONTINUE;
            }

            controller.setAnimation(STATUE_ANIM);
            return PlayState.CONTINUE;
        }

        if (this.handSwinging) {
            controller.setAnimation(ATTACK_ANIM);
            controller.setAnimationSpeed(1.5f);

            if (controller.hasAnimationFinished()) {
                controller.forceAnimationReset();
                this.handSwinging = false;

            }
            return PlayState.CONTINUE;
        }

        if (state.isMoving()) state.setAnimation(WALK_ANIM);
        else state.setAnimation(IDLE_ANIM);

        return PlayState.CONTINUE;
    }
    //endregion
}
