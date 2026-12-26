package io.github.hamster5295.potatowarfare.content.blocks.turret;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/** Local-to-world coordinate frame of a Potato Turret oriented along a given upper direction. */
public final class PotatoTurretOrientation {
  private static final Vec3 SOUTH = new Vec3(0.0, 0.0, 1.0);
  private static final Vec3 WORLD_UP = new Vec3(0.0, 1.0, 0.0);
  private static final PotatoTurretOrientation[] BY_DIRECTION =
      new PotatoTurretOrientation[Direction.values().length];

  static {
    for (final Direction direction : Direction.values()) {
      BY_DIRECTION[direction.ordinal()] = new PotatoTurretOrientation(direction);
    }
  }

  private final Direction up;
  private final Vec3 localX;
  private final Vec3 localY;
  private final Vec3 localZ;

  private PotatoTurretOrientation(final Direction up) {
    this.up = up;
    this.localY = new Vec3(up.getStepX(), up.getStepY(), up.getStepZ());
    final Vec3 reference = Math.abs(this.localY.dot(SOUTH)) > 0.999 ? WORLD_UP : SOUTH;
    this.localZ = reference.subtract(this.localY.scale(reference.dot(this.localY))).normalize();
    this.localX = this.localY.cross(this.localZ).normalize();
  }

  public static PotatoTurretOrientation of(final Direction up) {
    return BY_DIRECTION[up.ordinal()];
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
