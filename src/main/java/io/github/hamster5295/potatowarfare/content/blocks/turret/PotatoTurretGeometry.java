package io.github.hamster5295.potatowarfare.content.blocks.turret;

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
    final double yaw = Math.toRadians(yawDegrees);
    final double pitch = Math.toRadians(pitchDegrees);
    final double cosPitch = Math.cos(pitch);
    return new Vec3(Math.sin(yaw) * cosPitch, -Math.sin(pitch), Math.cos(yaw) * cosPitch);
  }

  public static Vec3 muzzleOffset(final float yawDegrees, final float pitchDegrees) {
    return rotateCannonOffset(CANNON_MUZZLE.subtract(CANNON_PIVOT), yawDegrees, pitchDegrees);
  }

  public static Vec3 rotateCannonOffset(
      final Vec3 offset, final float yawDegrees, final float pitchDegrees) {
    final double yaw = Math.toRadians(yawDegrees);
    final double pitch = Math.toRadians(pitchDegrees);
    final double cosPitch = Math.cos(pitch);
    final double sinPitch = Math.sin(pitch);
    final double cosYaw = Math.cos(yaw);
    final double sinYaw = Math.sin(yaw);

    final double pitchedY = offset.y * cosPitch - offset.z * sinPitch;
    final double pitchedZ = offset.y * sinPitch + offset.z * cosPitch;
    final double yawedX = offset.x * cosYaw + pitchedZ * sinYaw;
    final double yawedZ = -offset.x * sinYaw + pitchedZ * cosYaw;
    return new Vec3(yawedX, pitchedY, yawedZ);
  }
}
