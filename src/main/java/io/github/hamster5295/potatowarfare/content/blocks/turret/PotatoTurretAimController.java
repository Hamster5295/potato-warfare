package io.github.hamster5295.potatowarfare.content.blocks.turret;

import net.createmod.catnip.math.AngleHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Holds and smooths the Potato Turret's yaw and pitch angles. */
final class PotatoTurretAimController {
  private static final float DEFAULT_HORIZONTAL = 180.0F;
  private static final float MIN_VERTICAL = -60.0F;
  private static final float MAX_VERTICAL = 60.0F;

  private float oldHorizontal = DEFAULT_HORIZONTAL;
  private float oldVertical;
  private float horizontal = DEFAULT_HORIZONTAL;
  private float vertical;
  private float targetedHorizontal = DEFAULT_HORIZONTAL;
  private float targetedVertical;

  void setTargetFromPlayer(final ServerPlayer player, final PotatoTurretOrientation orientation) {
    final Vec3 localLook = orientation.worldToLocal(player.getLookAngle());
    final double horizontalSq = localLook.x * localLook.x + localLook.z * localLook.z;
    if (horizontalSq > 1.0E-6) {
      this.targetedHorizontal = (float) Math.toDegrees(Math.atan2(-localLook.x, -localLook.z));
    }
    final float vertical = (float) Math.toDegrees(-Math.asin(Mth.clamp(localLook.y, -1.0, 1.0)));
    this.targetedVertical = Mth.clamp(vertical, MIN_VERTICAL, MAX_VERTICAL);
  }

  void setTarget(final float horizontal, final float vertical) {
    this.targetedHorizontal = horizontal;
    this.targetedVertical = Mth.clamp(vertical, MIN_VERTICAL, MAX_VERTICAL);
  }

  void load(final float horizontal, final float vertical) {
    this.horizontal = horizontal;
    this.vertical = Mth.clamp(vertical, MIN_VERTICAL, MAX_VERTICAL);
    this.oldHorizontal = this.horizontal;
    this.oldVertical = this.vertical;
    this.targetedHorizontal = this.horizontal;
    this.targetedVertical = this.vertical;
  }

  void tick(final boolean controlled) {
    this.oldHorizontal = this.horizontal;
    this.oldVertical = this.vertical;
    final float factor = controlled ? 0.7F : 0.2F;
    this.horizontal = AngleHelper.angleLerp(factor, this.horizontal, this.targetedHorizontal);
    this.vertical = AngleHelper.angleLerp(factor, this.vertical, this.targetedVertical);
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
    final double horizontalRad = Math.toRadians(this.horizontal);
    final double verticalRad = Math.toRadians(this.vertical);
    final double cosVertical = Math.cos(verticalRad);
    return new Vec3(
        -Math.sin(horizontalRad) * cosVertical,
        -Math.sin(verticalRad),
        -Math.cos(horizontalRad) * cosVertical);
  }
}
