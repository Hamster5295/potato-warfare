package io.github.hamster5295.potatowarfare.integration.sable;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Resolves Sable sub-level poses and world-space block positions on physical bodies. */
public final class SableBodyPose {
  private SableBodyPose() {}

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

  public static Vec3 worldCenter(final Level level, final BlockPos pos, final float partialTicks) {
    final Vec3 local = Vec3.atCenterOf(pos);
    final Pose3dc pose = bodyPose(level, pos, partialTicks);
    return pose != null ? pose.transformPosition(local) : local;
  }

  public static double distanceSqrTo(
      final Level level, final BlockPos pos, final Vec3 target, final float partialTicks) {
    final Vec3 localCenter = Vec3.atCenterOf(pos);
    final double localDistance = target.distanceToSqr(localCenter);
    final Vec3 worldCenter = worldCenter(level, pos, partialTicks);
    final double worldDistance = target.distanceToSqr(worldCenter);
    return Math.min(localDistance, worldDistance);
  }
}
