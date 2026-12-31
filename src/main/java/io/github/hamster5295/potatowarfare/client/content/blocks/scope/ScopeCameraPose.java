package io.github.hamster5295.potatowarfare.client.content.blocks.scope;

import dev.ryanhcode.sable.companion.math.Pose3dc;
import io.github.hamster5295.potatowarfare.common.aiming.AimDirectionMath;
import io.github.hamster5295.potatowarfare.common.aiming.AimOrientation;
import io.github.hamster5295.potatowarfare.content.blocks.scope.ScopeBlockEntity;
import io.github.hamster5295.potatowarfare.content.blocks.scope.ScopeGeometry;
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
            level, activePos, orientation, horizontal, vertical, partialTicks);
    final Vec3 worldDirection =
        AimDirectionMath.localAimToWorldDirection(renderPose, orientation, horizontal, vertical);
    return new ScopeCameraPose(
        eye,
        AimDirectionMath.toPlayerYaw(worldDirection),
        AimDirectionMath.toPlayerPitch(worldDirection),
        worldDirection);
  }
}
