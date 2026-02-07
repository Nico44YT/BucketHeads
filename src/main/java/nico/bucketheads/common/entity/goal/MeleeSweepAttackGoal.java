package nico.bucketheads.common.entity.goal;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import nico.bucketheads.common.entity.bucket_head.BucketHeadEntity;

public class MeleeSweepAttackGoal extends MeleeAttackGoal {

    public MeleeSweepAttackGoal(PathAwareEntity mob, double speed, boolean pauseWhenMobIdle) {
        super(mob, speed, pauseWhenMobIdle);
    }

    @Override
    protected void attack(LivingEntity target, double squaredDistance) {
        if (this.updateCountdownTicks > 0) {
            return;
        }

        this.resetCooldown();

        if (5.5 < squaredDistance) return;

        // Hit main target
        boolean successful = mob.tryAttack(target);
        if (!successful) return;
        mob.swingHand(Hand.MAIN_HAND);


        // Sweep
        Box box = mob.getBoundingBox().expand(1, 0.5, 1);

        mob.getWorld().getOtherEntities(mob, box, e -> e instanceof LivingEntity)
                .forEach(e -> {
                    LivingEntity living = (LivingEntity) e;

                    if (living != target
                            && mob instanceof BucketHeadEntity angerable
                            && angerable.shouldAttack(living)) {

                        mob.tryAttack(living);
                    }
                });
    }


}
