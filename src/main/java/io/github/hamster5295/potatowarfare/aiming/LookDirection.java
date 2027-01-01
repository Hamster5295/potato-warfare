package io.github.hamster5295.potatowarfare.aiming;

/** Pure look-direction math independent of Minecraft and Sable runtime classes. */
public final class LookDirection {
  private LookDirection() {}

  public record Vector(double x, double y, double z) {}

  /** Builds a local look vector using Minecraft's player yaw/pitch conventions. */
  public static Vector fromYawPitch(final float yawDegrees, final float pitchDegrees) {
    final double yaw = Math.toRadians(yawDegrees);
    final double pitch = Math.toRadians(pitchDegrees);
    final double cosPitch = Math.cos(pitch);
    return new Vector(-Math.sin(yaw) * cosPitch, -Math.sin(pitch), Math.cos(yaw) * cosPitch);
  }

  /** Rotates a vector by a normalized quaternion, matching Sable's pose orientation. */
  public static Vector rotate(
      final Vector direction, final double qx, final double qy, final double qz, final double qw) {
    final double lengthSq = qx * qx + qy * qy + qz * qz + qw * qw;
    if (lengthSq < 1.0E-12) {
      return direction;
    }
    final double invNorm = 1.0 / Math.sqrt(lengthSq);
    final double x = qx * invNorm;
    final double y = qy * invNorm;
    final double z = qz * invNorm;
    final double w = qw * invNorm;

    // t = 2 * cross(q.xyz, direction); result = direction + w * t + cross(q.xyz, t)
    final double tx = 2.0 * (y * direction.z() - z * direction.y());
    final double ty = 2.0 * (z * direction.x() - x * direction.z());
    final double tz = 2.0 * (x * direction.y() - y * direction.x());
    return new Vector(
        direction.x() + w * tx + (y * tz - z * ty),
        direction.y() + w * ty + (z * tx - x * tz),
        direction.z() + w * tz + (x * ty - y * tx));
  }
}
