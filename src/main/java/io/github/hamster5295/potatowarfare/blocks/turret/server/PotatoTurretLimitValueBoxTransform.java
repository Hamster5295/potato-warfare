package io.github.hamster5295.potatowarfare.blocks.turret.server;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import io.github.hamster5295.potatowarfare.aiming.AimOrientation;
import io.github.hamster5295.potatowarfare.blocks.turret.PotatoTurretGeometry;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Positions a turret limit white box at the turret-local bottom edge of its assigned face. */
final class PotatoTurretLimitValueBoxTransform extends ValueBoxTransform {
  private static final double FACE_INSET = 1.0 / 32.0;
  private static final double BOX_HALF_HEIGHT = 3.0 / 16.0;

  private final PotatoTurretLimitSlot slot;

  PotatoTurretLimitValueBoxTransform(final PotatoTurretLimitSlot slot) {
    this.slot = slot;
  }

  @Override
  public Vec3 getLocalOffset(
      final LevelAccessor level, final BlockPos pos, final BlockState state) {
    final Direction side = this.getSide(level, pos, state);
    final Direction up = PotatoTurretBlock.getUp(state);
    final Vec3 normal = new Vec3(side.getStepX(), side.getStepY(), side.getStepZ());
    final Vec3 turretDown = new Vec3(-up.getStepX(), -up.getStepY(), -up.getStepZ());
    return new Vec3(0.5, 0.5, 0.5)
        .add(normal.scale(0.5 - FACE_INSET))
        .add(turretDown.scale(0.5 - BOX_HALF_HEIGHT));
  }

  @Override
  public void rotate(
      final LevelAccessor level, final BlockPos pos, final BlockState state, final PoseStack ms) {
    final Direction side = this.getSide(level, pos, state);
    final float yRot = AngleHelper.horizontalAngle(side) + 180.0F;
    final float xRot = side == Direction.UP ? 90.0F : side == Direction.DOWN ? 270.0F : 0.0F;
    final Quaternionf standardRotation =
        new Quaternionf()
            .rotationY((float) Math.toRadians(yRot))
            .mul(new Quaternionf().rotationX((float) Math.toRadians(xRot)));

    final Vector3f canonicalUp = new Vector3f(0.0F, 1.0F, 0.0F).rotate(standardRotation);
    final Direction up = PotatoTurretBlock.getUp(state);
    final Vector3f normal = new Vector3f(side.getStepX(), side.getStepY(), side.getStepZ());
    final Vector3f targetUp = new Vector3f(up.getStepX(), up.getStepY(), up.getStepZ());
    final Vector3f cross = new Vector3f(canonicalUp).cross(targetUp);
    final double roll = Math.atan2(normal.dot(cross), canonicalUp.dot(targetUp));
    final Quaternionf totalRotation =
        new Quaternionf().fromAxisAngleRad(normal, (float) roll).mul(standardRotation);
    ms.mulPose(totalRotation);
  }

  private Direction getSide(final LevelAccessor level, final BlockPos pos, final BlockState state) {
    float frontYaw = 0.0F;
    if (level.getBlockEntity(pos) instanceof PotatoTurretBlockEntity turret) {
      frontYaw = turret.getFrontYaw();
    }
    final Vec3 localDirection =
        PotatoTurretGeometry.aimVector(frontYaw + this.slot.relativeYaw(), 0.0F);
    final Vec3 blockDirection =
        AimOrientation.of(PotatoTurretBlock.getUp(state)).localToWorld(localDirection);
    return Direction.getNearest(blockDirection.x, blockDirection.y, blockDirection.z);
  }
}
