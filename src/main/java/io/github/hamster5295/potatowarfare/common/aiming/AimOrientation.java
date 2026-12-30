package io.github.hamster5295.potatowarfare.common.aiming;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Local-to-world coordinate frame of a mounting block oriented along a given upper direction. */
public final class AimOrientation {
  private static final Vec3 SOUTH = new Vec3(0.0, 0.0, 1.0);
  private static final Vec3 WORLD_UP = new Vec3(0.0, 1.0, 0.0);
  private static final AimOrientation[] BY_DIRECTION =
      new AimOrientation[Direction.values().length];

  static {
    for (final Direction direction : Direction.values()) {
      BY_DIRECTION[direction.ordinal()] = new AimOrientation(direction);
    }
  }

  private final Direction up;
  private final Vec3 localX;
  private final Vec3 localY;
  private final Vec3 localZ;

  private AimOrientation(final Direction up) {
    this.up = up;
    this.localY = new Vec3(up.getStepX(), up.getStepY(), up.getStepZ());
    final Vec3 reference = Math.abs(this.localY.dot(SOUTH)) > 0.999 ? WORLD_UP : SOUTH;
    this.localZ = reference.subtract(this.localY.scale(reference.dot(this.localY))).normalize();
    this.localX = this.localY.cross(this.localZ).normalize();
  }

  public static AimOrientation of(final Direction up) {
    return BY_DIRECTION[up.ordinal()];
  }

  public static Vec3 aimVector(final float yawDegrees, final float pitchDegrees) {
    final double yaw = Math.toRadians(yawDegrees);
    final double pitch = Math.toRadians(pitchDegrees);
    final double cosPitch = Math.cos(pitch);
    return new Vec3(Math.sin(yaw) * cosPitch, -Math.sin(pitch), Math.cos(yaw) * cosPitch);
  }

  public static float yawOf(final Vec3 localDirection) {
    final double horizontalSq =
        localDirection.x * localDirection.x + localDirection.z * localDirection.z;
    if (horizontalSq < 1.0E-6) {
      return 0.0F;
    }
    return (float) Math.toDegrees(Math.atan2(localDirection.x, localDirection.z));
  }

  public static float pitchOf(final Vec3 localDirection) {
    final double length = localDirection.length();
    if (length < 1.0E-6) {
      return 0.0F;
    }
    return (float) Math.toDegrees(-Math.asin(Mth.clamp(localDirection.y / length, -1.0, 1.0)));
  }

  public static Vec3 rotateBetweenFrames(
      final Vec3 vector,
      final Direction oldUp,
      final Direction oldFront,
      final Direction newUp,
      final Direction newFront) {
    final Vec3 oldUpVector = directionVector(oldUp);
    final Vec3 oldFrontVector = directionVector(oldFront);
    final Vec3 oldSideVector = oldUpVector.cross(oldFrontVector);
    final Vec3 newUpVector = directionVector(newUp);
    final Vec3 newFrontVector = directionVector(newFront);
    final Vec3 newSideVector = newUpVector.cross(newFrontVector);
    return newUpVector
        .scale(vector.dot(oldUpVector))
        .add(newFrontVector.scale(vector.dot(oldFrontVector)))
        .add(newSideVector.scale(vector.dot(oldSideVector)));
  }

  private static Vec3 directionVector(final Direction direction) {
    return new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
  }

  public static Vec3 rotateOffset(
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

  public Direction up() {
    return this.up;
  }

  public Vec3 localX() {
    return this.localX;
  }

  public Vec3 localY() {
    return this.localY;
  }

  public Vec3 localZ() {
    return this.localZ;
  }

  public Vec3 worldToLocal(final Vec3 world) {
    return new Vec3(world.dot(this.localX), world.dot(this.localY), world.dot(this.localZ));
  }

  public Vec3 localToWorld(final Vec3 local) {
    return this.localX
        .scale(local.x)
        .add(this.localY.scale(local.y))
        .add(this.localZ.scale(local.z));
  }

  public float localYaw(final Direction worldDirection) {
    final Vec3 local =
        this.worldToLocal(
            new Vec3(
                worldDirection.getStepX(), worldDirection.getStepY(), worldDirection.getStepZ()));
    if (local.x * local.x + local.z * local.z < 1.0E-6) {
      return 0.0F;
    }
    return (float) Math.toDegrees(Math.atan2(local.x, local.z));
  }
}
