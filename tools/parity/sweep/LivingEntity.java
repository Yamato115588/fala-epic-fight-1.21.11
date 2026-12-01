package net.minecraft.world.entity;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class LivingEntity extends Entity {
    private final Level level;

    public LivingEntity(Level level, Vec3 position) {
        super(position, false);
        this.level = level;
    }

    public Level level() { return level; }
}
