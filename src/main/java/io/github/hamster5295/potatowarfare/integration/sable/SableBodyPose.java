package io.github.hamster5295.potatowarfare.integration.sable;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import io.github.hamster5295.potatowarfare.aiming.LookDirection;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaterniondc;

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

  /**
   * Resolves an entity's raw local yaw/pitch into a world-space look direction. Sable stores a
   * seated player's rotation relative to its sub-level, while the client-only view transform is not
   * applied on the server.
   */
  public static Vec3 entityLookWorld(final Entity entity) {
    final LookDirection.Vector local =
        LookDirection.fromYawPitch(entity.getYRot(), entity.getXRot());
    final Entity vehicle = entity.getVehicle();
    if (vehicle == null) {
      return new Vec3(local.x(), local.y(), local.z());
    }
    final SubLevel vehicleSubLevel = Sable.HELPER.getContaining(vehicle);
    if (vehicleSubLevel == null) {
      return new Vec3(local.x(), local.y(), local.z());
    }
    final Quaterniondc orientation = vehicleSubLevel.logicalPose().orientation();
    final LookDirection.Vector world =
        LookDirection.rotate(
            local, orientation.x(), orientation.y(), orientation.z(), orientation.w());
    return new Vec3(world.x(), world.y(), world.z());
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
