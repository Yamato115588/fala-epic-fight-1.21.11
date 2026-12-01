package yesman.epicfight.api.animation.types;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import yesman.epicfight.api.animation.Pose;
import yesman.epicfight.api.animation.property.AnimationProperty;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

public class AttackAnimation extends DynamicAnimation {
    private final int extras;
    public final List<Float> sampledTimes = new ArrayList<>();

    public AttackAnimation(int extras) { this.extras = extras; }

    public Optional<Integer> getProperty(AnimationProperty<?> key) {
        if (key != AnimationProperty.AttackAnimationProperty.EXTRA_COLLIDERS) throw new AssertionError(key);
        return extras == 0 ? Optional.empty() : Optional.of(extras);
    }

    public Pose getPoseByTime(LivingEntityPatch<?> patch, float time, float partial) {
        sampledTimes.add(time);
        return new Pose();
    }

    public void modifyPose(DynamicAnimation animation, Pose pose, LivingEntityPatch<?> patch, float time, float partial) {
        sampledTimes.add(time);
    }
}
