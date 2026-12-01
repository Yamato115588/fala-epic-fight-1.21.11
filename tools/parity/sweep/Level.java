package net.minecraft.world.level;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

public class Level {
    public final List<Entity> candidates = new ArrayList<>();
    public AABB queryBox;

    public List<Entity> getEntities(Entity except, AABB box, Predicate<? super Entity> predicate) {
        queryBox = box;
        return candidates.stream().filter(e -> e != except && box.intersects(e.getBoundingBox()))
                         .filter(predicate).toList();
    }
}
