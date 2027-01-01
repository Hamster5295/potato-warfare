package io.github.hamster5295.potatowarfare.aiming;

import dev.ryanhcode.sable.companion.math.Pose3dc;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Coordinate conversions between world look directions and a mount's local aim angles. */
public final class AimDirectionMath {
  private AimDirectionMath() {}

  public record LocalAim(float horizontal, float vertical) {}

  public static LocalAim worldDirectionToLocal(
      @Nullable final Pose3dc bodyPose,
      final AimOrientation orientation,
      final AimLimits limits,
      final Vec3 worldDirection,
      final float fallbackHorizontal) {
    final Vec3 bodyLocalLook =
        bodyPose != null ? bodyPose.transformNormalInverse(worldDirection) : worldDirection;
    final Vec3 localLook = orientation.worldToLocal(bodyLocalLook);
    final double horizontalSq = localLook.x * localLook.x + localLook.z * localLook.z;
    float horizontal = fallbackHorizontal;
    if (horizontalSq > 1.0E-6) {
      horizontal = (float) Math.toDegrees(Math.atan2(localLook.x, localLook.z));
    }
    final float vertical = (float) Math.toDegrees(-Math.asin(Mth.clamp(localLook.y, -1.0, 1.0)));
    return new LocalAim(limits.clampHorizontal(horizontal), limits.clampVertical(vertical));
  }

  public static Vec3 localAimToWorldDirection(
      @Nullable final Pose3dc bodyPose,
      final AimOrientation orientation,
      final float horizontal,
      final float vertical) {
    Vec3 world = orientation.localToWorld(AimOrientation.aimVector(horizontal, vertical));
    if (bodyPose != null) {
      world = bodyPose.transformNormal(world);
    }
    return world.normalize();
  }

  public static float toPlayerYaw(final Vec3 worldDirection) {
    return Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-worldDirection.x, worldDirection.z)));
  }

  public static float toPlayerPitch(final Vec3 worldDirection) {
    return (float) Math.toDegrees(-Math.asin(Mth.clamp(worldDirection.y, -1.0, 1.0)));
  }

  public static Vec3 playerLook(final float yawDegrees, final float pitchDegrees) {
    final LookDirection.Vector look = LookDirection.fromYawPitch(yawDegrees, pitchDegrees);
    return new Vec3(look.x(), look.y(), look.z());
  }
}
