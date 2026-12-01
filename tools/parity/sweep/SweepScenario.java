import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import yesman.epicfight.api.animation.Joint;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.collider.Collider;
import yesman.epicfight.api.collider.MultiCollider;
import yesman.epicfight.api.collider.MultiOBBCollider;
import yesman.epicfight.api.collider.OBBCollider;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

public final class SweepScenario {
    private static final float START = 0.125F;
    private static final float END = 0.375F;

    private static void check(int base, int extras, float speed, int travel, boolean atRoot) {
        int count = Math.max(base, Math.round((base + extras) * speed));
        Joint root = new Joint("Root", 0, new OpenMatrix4f());
        Joint hand = new Joint("Hand", 1, new OpenMatrix4f());
        root.addSubJoints(hand);
        Armature rig = new Armature("fixture", 2, root, Map.of("Root", root, "Hand", hand));
        Level world = new Level();
        Vec3 start = new Vec3(0, 2, -4);
        LivingEntity attacker = new LivingEntity(world, start.add(travel, 0, 0));
        List<Entity> intended = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Vec3 position = start.add(travel * (double)i / (count - 1), 0, 0);
            Entity target = new Entity(position, false);
            intended.add(target);
            world.candidates.add(target);
        }
        world.candidates.add(new Entity(start, true));
        world.candidates.add(new Entity(start.add(0, 4, 0), false));
        world.candidates.add(attacker);
        if (travel != 0) {
            // Inside the swept query, between consecutive narrow-phase samples.
            world.candidates.add(new Entity(start.add(travel / (2.0 * (count - 1)), 0, 0), false));
        }
        var patch = new LivingEntityPatch<LivingEntity>(rig, attacker, start);
        var animation = new AttackAnimation(extras);
        MultiOBBCollider weapon = new MultiOBBCollider(base, 0.0625, 0.0625, 0.0625, 0, 0, 0);
        List<Entity> hits = weapon.updateAndSelectCollideEntity(patch, animation, START, END,
                                                                atRoot ? root : hand, speed);
        if (animation.sampledTimes.size() != count) throw new AssertionError("sample count");
        for (int i = 0; i < count; i++) {
            float expected = atRoot ? END : START + (END - START) * i / (count - 1);
            if (Math.abs(animation.sampledTimes.get(i) - expected) > 0.000001F) {
                throw new AssertionError("pose time at " + i + " for " + animation.sampledTimes);
            }
        }
        if (!intended.containsAll(hits)) throw new AssertionError("unexpected target, spectator or self");
        for (int i = 0; i < count; i++) {
            Entity target = intended.get(i);
            if (hits.contains(target) != world.queryBox.intersects(target.getBoundingBox())) {
                throw new AssertionError("narrow-phase miss at sample " + i);
            }
        }
        String key = base + "/" + extras + "/" + speed + "/" + travel + "/" + atRoot;
        String bits = animation.sampledTimes.stream().map(Float::toHexString).toList().toString();
        System.out.println("SWEEP " + key + " " + hits.size() + "/" + count + " " + bits);
    }

    public static void main(String[] args) throws Exception {
        Path expected = Path.of(args[0]);
        for (Class<?> cls : List.of(Collider.class, OBBCollider.class, MultiCollider.class, MultiOBBCollider.class)) {
            Path actual = Path.of(cls.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (!Files.isSameFile(actual, expected)) throw new AssertionError(cls.getName() + " loaded from " + actual);
        }
        for (int n : new int[]{2, 3, 5})
            for (int extra : new int[]{0, 2})
                for (float speed : new float[]{0.5F, 1, 1.5F, 2})
                    for (int move : new int[]{-12, 0, 12})
                        for (boolean root : new boolean[]{false, true}) check(n, extra, speed, move, root);
    }
}
