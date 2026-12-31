package io.github.hamster5295.potatowarfare.blocks.scope;

import dev.ryanhcode.sable.companion.math.Pose3dc;
import io.github.hamster5295.potatowarfare.aiming.AimOrientation;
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

  /** Distance from the mount pivot to the eyepiece at the back of the spyglass model. */
  public static final double EYEPIECE_LENS_OFFSET = SPYGLASS_MODEL_MAX_Y - SPYGLASS_MODEL_CENTER_Y;

  public static final double CONTROL_RANGE_SQR = 9.0;

  private ScopeGeometry() {}

  public static Vec3 eyeOffsetFromBlockCenter(
      final AimOrientation orientation, final float yawDegrees, final float pitchDegrees) {
    return eyeOffsetFromBlockCenter(orientation, yawDegrees, pitchDegrees, ScopeAnchor.OBJECTIVE);
  }

  public static Vec3 eyeOffsetFromBlockCenter(
      final AimOrientation orientation,
      final float yawDegrees,
      final float pitchDegrees,
      final ScopeAnchor anchor) {
    final double offset =
        anchor == ScopeAnchor.EYEPIECE ? -EYEPIECE_LENS_OFFSET : OBJECTIVE_LENS_OFFSET;
    final Vec3 eyeInMountFrame =
        AimOrientation.rotateOffset(new Vec3(0.0, 0.0, offset), yawDegrees, pitchDegrees);
    return orientation.localToWorld(MOUNT_OFFSET.add(eyeInMountFrame));
  }

  public static Vec3 eyeWorldPosition(
      final Level level,
      final BlockPos pos,
      final AimOrientation orientation,
      final float yawDegrees,
      final float pitchDegrees,
      final float partialTicks) {
    return eyeWorldPosition(
        level, pos, orientation, yawDegrees, pitchDegrees, partialTicks, ScopeAnchor.OBJECTIVE);
  }

  public static Vec3 eyeWorldPosition(
      final Level level,
      final BlockPos pos,
      final AimOrientation orientation,
      final float yawDegrees,
      final float pitchDegrees,
      final float partialTicks,
      final ScopeAnchor anchor) {
    final Vec3 local =
        Vec3.atCenterOf(pos)
            .add(eyeOffsetFromBlockCenter(orientation, yawDegrees, pitchDegrees, anchor));
    final Pose3dc pose = SableBodyPose.bodyPose(level, pos, partialTicks);
    return pose != null ? pose.transformPosition(local) : local;
  }
}
