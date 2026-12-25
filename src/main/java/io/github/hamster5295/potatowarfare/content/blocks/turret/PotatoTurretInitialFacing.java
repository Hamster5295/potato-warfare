package io.github.hamster5295.potatowarfare.content.blocks.turret;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/** Computes the initial local yaw of a newly placed turret from the placer's facing. */
public final class PotatoTurretInitialFacing {
  private static final Direction[] CANDIDATES = {
    Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST
  };

  private PotatoTurretInitialFacing() {}

  public static float initialYaw(
      final PotatoTurretOrientation orientation, final float playerYRot) {
    final Vec3 horizontalLook = Vec3.directionFromRotation(0.0F, playerYRot);
    final Vec3 up = orientation.localY();
    Vec3 best = null;
    double bestDot = Double.NEGATIVE_INFINITY;
    for (final Direction direction : CANDIDATES) {
      final Vec3 candidate = new Vec3(direction.getStepX(), 0.0, direction.getStepZ());
      if (Math.abs(candidate.dot(up)) > 1.0E-6) {
        continue;
      }
      final double dot = candidate.dot(horizontalLook);
      if (dot > bestDot) {
        best = candidate;
        bestDot = dot;
      }
    }

    if (best == null) {
      return 0.0F;
    }
    final Vec3 local = orientation.worldToLocal(best).normalize();
    return (float) Math.toDegrees(Math.atan2(local.x, local.z));
  }
}
