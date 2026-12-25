package io.github.hamster5295.potatowarfare.content.blocks.turret;

import net.minecraft.util.Mth;

/** Configurable local yaw and pitch limits relative to the turret's placement front. */
record PotatoTurretAimLimits(
    float frontYaw, int maxElevation, int maxDepression, int maxLeftYaw, int maxRightYaw) {
  PotatoTurretAimLimits {
    frontYaw = Mth.wrapDegrees(frontYaw);
    maxElevation = Mth.clamp(maxElevation, 0, 60);
    maxDepression = Mth.clamp(maxDepression, 0, 60);
    maxLeftYaw = Mth.clamp(maxLeftYaw, 0, 180);
    maxRightYaw = Mth.clamp(maxRightYaw, 0, 180);
  }

  float clampVertical(final float vertical) {
    return Mth.clamp(vertical, -this.maxElevation, this.maxDepression);
  }

  float clampHorizontal(final float horizontal) {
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
