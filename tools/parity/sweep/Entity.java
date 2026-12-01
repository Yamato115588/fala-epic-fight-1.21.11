package net.minecraft.world.entity;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Test-only boundary between the real colliders and Minecraft entities. */
public class Entity {
    private final Vec3 center;
    private final boolean spectator;

    public Entity(Vec3 center, boolean spectator) {
        this.center = center;
        this.spectator = spectator;
    }

    public double getX() { return center.x; }
    public double getY() { return center.y; }
    public double getZ() { return center.z; }
    public boolean isSpectator() { return spectator; }
    public boolean is(Entity other) { return this == other; }

    public AABB getBoundingBox() {
        return new AABB(center, center).inflate(0.0625);
    }
}
