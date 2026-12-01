import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import yesman.epicfight.api.collider.Collider;
import yesman.epicfight.api.collider.OBBCollider;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.api.utils.math.Vec4f;

/** Compares production weapon box transforms, broad-phase bounds and narrow-phase decisions. */
public final class ColliderScenario {
    private static final double DELTA = 1.0 / 1024.0;
    private static final double[] EXTENTS = {0.25, 0.5, 1.0};
    private static final double BODY = 0.25;

    private static final class Weapon extends OBBCollider {
        Weapon(double x, double y, double z, double cx, double cy, double cz) {
            super(x, y, z, cx, cy, cz);
        }

        void recordPose(String key) throws Exception {
            var digest = MessageDigest.getInstance("SHA-256");
            var bytes = ByteBuffer.allocate(3 * Double.BYTES);
            recordVector(digest, bytes, worldCenter);
            for (Vec3 v : rotatedVertices) recordVector(digest, bytes, v);
            for (Vec3 n : rotatedNormals) recordVector(digest, bytes, n);
            AABB box = getHitboxAABB();
            recordVector(digest, bytes, new Vec3(box.minX, box.minY, box.minZ));
            recordVector(digest, bytes, new Vec3(box.maxX, box.maxY, box.maxZ));
            System.out.println("POSE " + key + " " + HexFormat.of().formatHex(digest.digest()));
        }
    }

    private static void recordVector(MessageDigest digest, ByteBuffer bytes, Vec3 vector) {
        if (!(Double.isFinite(vector.x) && Double.isFinite(vector.y) && Double.isFinite(vector.z))) {
            throw new AssertionError("non-finite transformed collider");
        }
        bytes.clear();
        bytes.putDouble(vector.x).putDouble(vector.y).putDouble(vector.z);
        digest.update(bytes.array());
    }

    private static OBBCollider bodyAt(double x, double y, double z) {
        return new OBBCollider(new AABB(x - BODY, y - BODY, z - BODY, x + BODY, y + BODY, z + BODY));
    }

    private static void boundaries() throws Exception {
        // Binary-exact positions distinguish a face touching from the smallest tested overlap.
        for (float scale : new float[]{0.5F, 1.0F, 2.0F}) {
            for (float origin : new float[]{-8.0F, 0.0F, 16.0F}) {
                var weapon = new Weapon(EXTENTS[0], EXTENTS[1], EXTENTS[2], 0, 0, 0);
                weapon.transform(new OpenMatrix4f().translate(-origin, origin, -origin).scale(scale, scale, scale));
                String pose = "boundary/" + scale + "/" + origin;
                weapon.recordPose(pose);
                for (int axis = 0; axis < 3; axis++) {
                    for (int sign : new int[]{-1, 1}) {
                        for (double offset : new double[]{-DELTA, 0, DELTA}) {
                            double[] center = {origin, origin, origin};
                            center[axis] += sign * (EXTENTS[axis] * scale + BODY + offset);
                            boolean hit = weapon.isCollide(bodyAt(center[0], center[1], center[2]));
                            String key = pose + "/" + axis + "/" + sign + "/" + offset;
                            if (hit != (offset < 0)) throw new AssertionError("boundary " + key + " hit=" + hit);
                            System.out.println("CASE " + key + " " + hit);
                        }
                    }
                }
            }
        }
    }

    private record Shape(String name, double x, double y, double z, double centerZ) { }

    private static void sweep() throws Exception {
        // Single boxes use the official SWORD and SPEAR preset dimensions.
        for (Shape shape : new Shape[]{new Shape("sword", 0.4, 0.4, 0.7, -0.35),
                                      new Shape("spear", 0.6, 0.6, 1.0, -1.0)}) {
            for (int yaw : new int[]{-90, -35, 0, 45, 90}) {
                for (int pitch : new int[]{-25, 0, 30}) {
                    for (float sx : new float[]{-1F, 1F}) {
                        var weapon = new Weapon(shape.x, shape.y, shape.z, 0, 0, shape.centerZ);
                        var matrix = new OpenMatrix4f().translate(-4, 1, 3);
                        matrix.rotate((float)Math.toRadians(yaw), Vec3f.Y_AXIS);
                        matrix.rotate((float)Math.toRadians(pitch), Vec3f.X_AXIS);
                        weapon.transform(matrix.scale(sx, 1.25F, 0.75F));
                        String pose = shape.name + "/" + yaw + "/" + pitch + "/" + sx;
                        weapon.recordPose(pose);
                        for (int x = -3; x <= 3; x++) {
                            for (int z = -4; z <= 4; z++) {
                                boolean hit = weapon.isCollide(bodyAt(4 + x * 0.375, 1.25, -3 + z * 0.375));
                                System.out.println("CASE " + pose + "/" + x + "/" + z + " " + hit);
                            }
                        }
                    }
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        Path expected = Path.of(args[0]);
        for (Class<?> cls : new Class<?>[]{Collider.class, OBBCollider.class, OpenMatrix4f.class,
                                           MathUtils.class, Vec3f.class, Vec4f.class}) {
            Path loaded = Path.of(cls.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (!Files.isSameFile(loaded, expected)) throw new AssertionError(cls.getName() + " loaded from " + loaded);
        }
        boundaries();
        sweep();
    }
}
