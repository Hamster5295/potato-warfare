package io.github.hamster5295.potatowarfare.content.blocks.turret;

import io.github.hamster5295.potatowarfare.common.aiming.AimOrientation;
import net.minecraft.world.phys.Vec3;

/** Shared mounting, pivot and muzzle geometry for the Potato Turret model. */
public final class PotatoTurretGeometry {
  public static final Vec3 BLOCK_CENTER = new Vec3(0.5, 0.5, 0.5);
  public static final Vec3 MOUNT_POINT = new Vec3(0.5, 1.25, 0.5);
  public static final Vec3 CANNON_PIVOT = new Vec3(0.5, 0.25, 0.5);
  public static final Vec3 CANNON_MUZZLE = new Vec3(0.5, 0.5, 1.75);

  private PotatoTurretGeometry() {}

  public static Vec3 mountOffsetFromCenter() {
    return MOUNT_POINT.subtract(BLOCK_CENTER);
  }

  public static Vec3 aimVector(final float yawDegrees, final float pitchDegrees) {
    return AimOrientation.aimVector(yawDegrees, pitchDegrees);
  }

  public static Vec3 muzzleOffset(final float yawDegrees, final float pitchDegrees) {
    return rotateCannonOffset(CANNON_MUZZLE.subtract(CANNON_PIVOT), yawDegrees, pitchDegrees);
  }

  public static Vec3 rotateCannonOffset(
      final Vec3 offset, final float yawDegrees, final float pitchDegrees) {
    return AimOrientation.rotateOffset(offset, yawDegrees, pitchDegrees);
  }
}
