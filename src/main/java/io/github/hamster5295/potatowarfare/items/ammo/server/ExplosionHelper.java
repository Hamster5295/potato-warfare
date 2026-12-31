package io.github.hamster5295.potatowarfare.items.ammo.server;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Shared explosion helper used by ammo hit actions and explosive food items. */
public final class ExplosionHelper {
  private ExplosionHelper() {}

  public static void explode(
      final ServerLevel level,
      @Nullable final Entity source,
      final Vec3 center,
      final float radius,
      final boolean fire) {
    level.explode(
        source, center.x, center.y, center.z, radius, fire, Level.ExplosionInteraction.TNT);
  }
}
