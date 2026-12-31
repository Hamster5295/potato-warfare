package io.github.hamster5295.potatowarfare.blocks.scope.client;

import dev.ryanhcode.sable.companion.math.Pose3dc;
import io.github.hamster5295.potatowarfare.aiming.AimDirectionMath;
import io.github.hamster5295.potatowarfare.aiming.AimOrientation;
import io.github.hamster5295.potatowarfare.blocks.scope.ScopeAnchor;
import io.github.hamster5295.potatowarfare.blocks.scope.ScopeGeometry;
import io.github.hamster5295.potatowarfare.blocks.scope.server.ScopeBlockEntity;
import io.github.hamster5295.potatowarfare.integration.sable.SableBodyPose;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** World-space camera pose computed from a Spyglass Scope's optical aim. */
public record ScopeCameraPose(Vec3 eyePosition, float yaw, float pitch, Vec3 lookVector) {
  @Nullable
  static ScopeCameraPose compute(
      final ClientLevel level, final BlockPos activePos, final float partialTicks) {
    return compute(level, activePos, partialTicks, ScopeAnchor.OBJECTIVE);
  }

  @Nullable
  static ScopeCameraPose compute(
      final ClientLevel level,
      final BlockPos activePos,
      final float partialTicks,
      final ScopeAnchor anchor) {
    final ScopeBlockEntity scope = ScopeCameraController.scopeAt(level, activePos);
    if (scope == null) {
      return null;
    }
    final AimOrientation orientation = scope.getOrientation();
    final float horizontal = scope.getRenderHorizontal(partialTicks);
    final float vertical = scope.getRenderVertical(partialTicks);
    final Pose3dc renderPose = SableBodyPose.bodyPose(level, activePos, partialTicks);
    final Vec3 eye =
        ScopeGeometry.eyeWorldPosition(
            level, activePos, orientation, horizontal, vertical, partialTicks, anchor);
    final Vec3 worldDirection =
        AimDirectionMath.localAimToWorldDirection(renderPose, orientation, horizontal, vertical);
    return new ScopeCameraPose(
        eye,
        AimDirectionMath.toPlayerYaw(worldDirection),
        AimDirectionMath.toPlayerPitch(worldDirection),
        worldDirection);
  }
}
