package io.github.hamster5295.potatowarfare.content.blocks.turret;

import net.createmod.catnip.math.AngleHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Holds and smooths the Potato Turret's yaw and pitch angles. */
final class PotatoTurretAimController {
  private static final float DEFAULT_HORIZONTAL = 0.0F;

  private PotatoTurretAimLimits limits = new PotatoTurretAimLimits(0.0F, 60, 60, 180, 180);

  private float oldHorizontal = DEFAULT_HORIZONTAL;
  private float oldVertical;
  private float horizontal = DEFAULT_HORIZONTAL;
  private float vertical;
  private float targetedHorizontal = DEFAULT_HORIZONTAL;
  private float targetedVertical;

  void setLimits(final PotatoTurretAimLimits limits, final boolean clampCurrent) {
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

  void setTargetFromPlayer(final ServerPlayer player, final PotatoTurretOrientation orientation) {
    final Vec3 localLook = orientation.worldToLocal(player.getLookAngle());
    final double horizontalSq = localLook.x * localLook.x + localLook.z * localLook.z;
    float horizontal = this.targetedHorizontal;
    if (horizontalSq > 1.0E-6) {
      horizontal = (float) Math.toDegrees(Math.atan2(localLook.x, localLook.z));
    }
    final float vertical = (float) Math.toDegrees(-Math.asin(Mth.clamp(localLook.y, -1.0, 1.0)));
    this.setTarget(horizontal, vertical);
  }

  void setTarget(final float horizontal, final float vertical) {
    this.targetedHorizontal = this.limits.clampHorizontal(horizontal);
    this.targetedVertical = this.limits.clampVertical(vertical);
  }

  void load(final float horizontal, final float vertical) {
    this.horizontal = this.limits.clampHorizontal(horizontal);
    this.vertical = this.limits.clampVertical(vertical);
    this.oldHorizontal = this.horizontal;
    this.oldVertical = this.vertical;
    this.targetedHorizontal = this.horizontal;
    this.targetedVertical = this.vertical;
  }

  void tick(final boolean controlled) {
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

  float getHorizontal(final float partialTicks) {
    return AngleHelper.angleLerp(partialTicks, this.oldHorizontal, this.horizontal);
  }

  float getVertical(final float partialTicks) {
    return Mth.lerp(partialTicks, this.oldVertical, this.vertical);
  }

  float getTargetedHorizontal() {
    return this.targetedHorizontal;
  }

  float getTargetedVertical() {
    return this.targetedVertical;
  }

  Vec3 getAimVector() {
    return PotatoTurretGeometry.aimVector(this.horizontal, this.vertical);
  }
}
