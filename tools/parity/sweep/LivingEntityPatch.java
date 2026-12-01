package yesman.epicfight.world.capabilities.entitypatch;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.api.utils.math.OpenMatrix4f;

public class LivingEntityPatch<T extends LivingEntity> {
    private final Armature armature;
    private final LivingEntity entity;
    private final Vec3 start;

    public LivingEntityPatch(Armature armature, LivingEntity entity, Vec3 start) {
        this.armature = armature;
        this.entity = entity;
        this.start = start;
    }

    public Entity getOriginal() { return entity; }
    public Armature getArmature() { return armature; }
    public double getXOld() { return start.x; }
    public double getYOld() { return start.y; }
    public double getZOld() { return start.z; }
    public OpenMatrix4f getModelMatrix(float partial) { return new OpenMatrix4f(); }
}
