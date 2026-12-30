package io.github.hamster5295.potatowarfare.content.blocks.scope;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import io.github.hamster5295.potatowarfare.common.aiming.AimOrientation;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Shared mounting, pivot and eyepiece geometry for the Spyglass Scope. */
public final class ScopeGeometry {
  public static final Vec3 BLOCK_CENTER = new Vec3(0.5, 0.5, 0.5);
  public static final Vec3 MOUNT_POINT = new Vec3(0.5, 9.0 / 16.0, 0.5);
  public static final Vec3 MOUNT_OFFSET = MOUNT_POINT.subtract(BLOCK_CENTER);
  public static final double SPYGLASS_MODEL_CENTER_Y = 7.95 / 16.0;
  public static final double EYE_BACK_OFFSET = 5.4 / 16.0;
  public static final double CONTROL_RANGE_SQR = 9.0;

  private ScopeGeometry() {}

  public static Vec3 eyeOffsetFromBlockCenter(
      final AimOrientation orientation, final float yawDegrees, final float pitchDegrees) {
    final Vec3 eyeInMountFrame =
        AimOrientation.rotateOffset(new Vec3(0.0, 0.0, -EYE_BACK_OFFSET), yawDegrees, pitchDegrees);
    return orientation.localToWorld(MOUNT_OFFSET.add(eyeInMountFrame));
  }

  @Nullable
  public static Pose3dc bodyPose(final Level level, final BlockPos pos, final float partialTicks) {
    final SubLevel body = Sable.HELPER.getContaining(level, pos);
    if (body == null) {
      return null;
    }
    if (body instanceof ClientSubLevel clientSubLevel && partialTicks >= 0.0F) {
      return clientSubLevel.renderPose(partialTicks);
    }
    return body.logicalPose();
  }

  public static double distanceSqrTo(
      final Level level, final BlockPos pos, final Vec3 target, final float partialTicks) {
    final Vec3 localCenter = Vec3.atCenterOf(pos);
    final double localDistance = target.distanceToSqr(localCenter);
    final Vec3 worldCenter = worldCenter(level, pos, partialTicks);
    final double worldDistance = target.distanceToSqr(worldCenter);
    return Math.min(localDistance, worldDistance);
  }

  public static Vec3 worldCenter(final Level level, final BlockPos pos, final float partialTicks) {
    final Vec3 local = Vec3.atCenterOf(pos);
    final Pose3dc pose = bodyPose(level, pos, partialTicks);
    return pose != null ? pose.transformPosition(local) : local;
  }

  public static Vec3 eyeWorldPosition(
      final Level level,
      final BlockPos pos,
      final AimOrientation orientation,
      final float yawDegrees,
      final float pitchDegrees,
      final float partialTicks) {
    final Vec3 local =
        Vec3.atCenterOf(pos).add(eyeOffsetFromBlockCenter(orientation, yawDegrees, pitchDegrees));
    final Pose3dc pose = bodyPose(level, pos, partialTicks);
    return pose != null ? pose.transformPosition(local) : local;
  }
}
