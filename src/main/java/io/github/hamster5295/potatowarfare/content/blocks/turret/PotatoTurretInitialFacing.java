package io.github.hamster5295.potatowarfare.content.blocks.turret;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/** Computes the initial default forward direction of a newly placed turret from the placer. */
public final class PotatoTurretInitialFacing {
  private static final Direction[] CANDIDATES = {
    Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST
  };

  private PotatoTurretInitialFacing() {}

  public static Direction initialFront(final Direction up, final float playerYRot) {
    final Vec3 horizontalLook = Vec3.directionFromRotation(0.0F, playerYRot);
    final Vec3 upVector = new Vec3(up.getStepX(), up.getStepY(), up.getStepZ());
    Direction best = Direction.NORTH;
    double bestDot = Double.NEGATIVE_INFINITY;
    for (final Direction direction : CANDIDATES) {
      final Vec3 candidate = new Vec3(direction.getStepX(), 0.0, direction.getStepZ());
      if (Math.abs(candidate.dot(upVector)) > 1.0E-6) {
        continue;
      }
      final double dot = candidate.dot(horizontalLook);
      if (dot > bestDot) {
        best = direction;
        bestDot = dot;
      }
    }
    return best;
  }
}
