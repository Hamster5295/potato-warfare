package io.github.hamster5295.potatowarfare.content.blocks.scope;

import dev.ryanhcode.sable.companion.math.Pose3dc;
import io.github.hamster5295.potatowarfare.common.aiming.AimOrientation;
import io.github.hamster5295.potatowarfare.integration.sable.SableBodyPose;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Shared mounting, pivot and eyepiece geometry for the Spyglass Scope. */
public final class ScopeGeometry {
  public static final Vec3 BLOCK_CENTER = new Vec3(0.5, 0.5, 0.5);
  public static final Vec3 MOUNT_POINT = new Vec3(0.5, 10.0 / 16.0, 0.5);
  public static final Vec3 MOUNT_OFFSET = MOUNT_POINT.subtract(BLOCK_CENTER);
  public static final double SPYGLASS_MODEL_MIN_Y = 2.4 / 16.0;
  public static final double SPYGLASS_MODEL_MAX_Y = 13.5 / 16.0;
  public static final double SPYGLASS_MODEL_CENTER_Y =
      (SPYGLASS_MODEL_MIN_Y + SPYGLASS_MODEL_MAX_Y) * 0.5;

  /**
   * Distance from the mount pivot to the wide objective lens at the front of the spyglass model.
   */
  public static final double OBJECTIVE_LENS_OFFSET = SPYGLASS_MODEL_CENTER_Y - SPYGLASS_MODEL_MIN_Y;

  public static final double CONTROL_RANGE_SQR = 9.0;

  private ScopeGeometry() {}

  public static Vec3 eyeOffsetFromBlockCenter(
      final AimOrientation orientation, final float yawDegrees, final float pitchDegrees) {
    final Vec3 eyeInMountFrame =
        AimOrientation.rotateOffset(
            new Vec3(0.0, 0.0, OBJECTIVE_LENS_OFFSET), yawDegrees, pitchDegrees);
    return orientation.localToWorld(MOUNT_OFFSET.add(eyeInMountFrame));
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
    final Pose3dc pose = SableBodyPose.bodyPose(level, pos, partialTicks);
    return pose != null ? pose.transformPosition(local) : local;
  }
}
