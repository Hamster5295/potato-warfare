package io.github.hamster5295.potatowarfare.common.aiming;

import net.minecraft.util.Mth;

/** Local yaw and pitch limits relative to a mount's placement front. */
public record AimLimits(
    float frontYaw, int maxElevation, int maxDepression, int maxLeftYaw, int maxRightYaw) {
  public AimLimits {
    frontYaw = Mth.wrapDegrees(frontYaw);
    maxElevation = Mth.clamp(maxElevation, 0, 90);
    maxDepression = Mth.clamp(maxDepression, 0, 90);
    maxLeftYaw = Mth.clamp(maxLeftYaw, 0, 180);
    maxRightYaw = Mth.clamp(maxRightYaw, 0, 180);
  }

  public static AimLimits defaultLimits(final float frontYaw) {
    return new AimLimits(frontYaw, 60, 60, 180, 180);
  }

  public static AimLimits fullRotationLimits(final float frontYaw) {
    return new AimLimits(frontYaw, 90, 90, 180, 180);
  }

  public float clampVertical(final float vertical) {
    return Mth.clamp(vertical, -this.maxElevation, this.maxDepression);
  }

  public float clampHorizontal(final float horizontal) {
    if (this.maxLeftYaw + this.maxRightYaw >= 360) {
      return Mth.wrapDegrees(horizontal);
    }
    final float relative = Mth.wrapDegrees(horizontal - this.frontYaw);
    final float span = this.maxLeftYaw + this.maxRightYaw;
    float t = (relative + this.maxRightYaw) % 360.0F;
    if (t < 0.0F) {
      t += 360.0F;
    }
    if (t <= span) {
      return Mth.wrapDegrees(horizontal);
    }
    final float toPrevious = t - span;
    final float toNext = 360.0F - t;
    final float allowedRelative =
        toPrevious <= toNext ? this.maxLeftYaw : -this.maxRightYaw + 360.0F;
    return Mth.wrapDegrees(this.frontYaw + allowedRelative);
  }
}
