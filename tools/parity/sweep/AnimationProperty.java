package yesman.epicfight.api.animation.property;

public class AnimationProperty<T> {
    public static final class AttackAnimationProperty<T> extends AnimationProperty<T> {
        public static final AttackAnimationProperty<Integer> EXTRA_COLLIDERS = new AttackAnimationProperty<>();
    }
}
