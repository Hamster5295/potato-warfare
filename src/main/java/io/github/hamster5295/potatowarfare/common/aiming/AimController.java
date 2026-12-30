package io.github.hamster5295.potatowarfare.common.aiming;

import net.createmod.catnip.math.AngleHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Holds and smooths an aiming mount's local yaw and pitch angles. */
public final class AimController {
  private static final float DEFAULT_HORIZONTAL = 0.0F;

  private AimLimits limits = AimLimits.defaultLimits(0.0F);

  private float oldHorizontal = DEFAULT_HORIZONTAL;
  private float oldVertical;
  private float horizontal = DEFAULT_HORIZONTAL;
  private float vertical;
  private float targetedHorizontal = DEFAULT_HORIZONTAL;
  private float targetedVertical;

  public AimLimits getLimits() {
    return this.limits;
  }

  public void setLimits(final AimLimits limits, final boolean clampCurrent) {
    this.limits = limits;
    this.targetedHorizontal = limits.clampHorizontal(this.targetedHorizontal);
    this.targetedVertical = limits.clampVertical(this.targetedVertical);
    if (clampCurrent) {
      this.horizontal = limits.clampHorizontal(this.horizontal);
      this.vertical = limits.clampVertical(this.vertical);
      this.oldHorizontal = this.horizontal;
      this.oldVertical = this.vertical;
    }
  }

  public void setTargetFromPlayer(final ServerPlayer player, final AimOrientation orientation) {
    this.setTargetFromWorldLook(player.getLookAngle(), orientation);
  }

  public void setTargetFromWorldLook(final Vec3 worldLook, final AimOrientation orientation) {
    final Vec3 localLook = orientation.worldToLocal(worldLook);
    final double horizontalSq = localLook.x * localLook.x + localLook.z * localLook.z;
    float horizontal = this.targetedHorizontal;
    if (horizontalSq > 1.0E-6) {
      horizontal = (float) Math.toDegrees(Math.atan2(localLook.x, localLook.z));
    }
    final float vertical = (float) Math.toDegrees(-Math.asin(Mth.clamp(localLook.y, -1.0, 1.0)));
    this.setTarget(horizontal, vertical);
  }

  public void setTarget(final float horizontal, final float vertical) {
    this.targetedHorizontal = this.limits.clampHorizontal(horizontal);
    this.targetedVertical = this.limits.clampVertical(vertical);
  }

  public void load(final float horizontal, final float vertical) {
    this.horizontal = this.limits.clampHorizontal(horizontal);
    this.vertical = this.limits.clampVertical(vertical);
    this.oldHorizontal = this.horizontal;
    this.oldVertical = this.vertical;
    this.targetedHorizontal = this.horizontal;
    this.targetedVertical = this.vertical;
  }

  public void tick(final boolean controlled) {
    this.oldHorizontal = this.horizontal;
    this.oldVertical = this.vertical;
    final float factor = controlled ? 0.7F : 0.2F;
    this.horizontal =
        this.limits.clampHorizontal(
            AngleHelper.angleLerp(factor, this.horizontal, this.targetedHorizontal));
    this.vertical =
        this.limits.clampVertical(
            AngleHelper.angleLerp(factor, this.vertical, this.targetedVertical));
  }

  public float getHorizontal(final float partialTicks) {
    return AngleHelper.angleLerp(partialTicks, this.oldHorizontal, this.horizontal);
  }

  public float getVertical(final float partialTicks) {
    return Mth.lerp(partialTicks, this.oldVertical, this.vertical);
  }

  public float getTargetedHorizontal() {
    return this.targetedHorizontal;
  }

  public float getTargetedVertical() {
    return this.targetedVertical;
  }

  public Vec3 getAimVector() {
    return AimOrientation.aimVector(this.horizontal, this.vertical);
  }
}
