package io.github.hamster5295.potatowarfare.content.blocks.turret;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Positions a turret limit white box on the side selected by UP and the placement front yaw. */
final class PotatoTurretLimitValueBoxTransform extends ValueBoxTransform {
  private final PotatoTurretLimitSlot slot;

  PotatoTurretLimitValueBoxTransform(final PotatoTurretLimitSlot slot) {
    this.slot = slot;
  }

  @Override
  public Vec3 getLocalOffset(
      final LevelAccessor level, final BlockPos pos, final BlockState state) {
    final Direction side = this.getSide(level, pos, state);
    Vec3 location = VecHelper.voxelSpace(8, 3.0F, 15.5);
    location = VecHelper.rotateCentered(location, AngleHelper.horizontalAngle(side), Axis.Y);
    location = VecHelper.rotateCentered(location, AngleHelper.verticalAngle(side), Axis.X);
    return location;
  }

  @Override
  public void rotate(
      final LevelAccessor level, final BlockPos pos, final BlockState state, final PoseStack ms) {
    final Direction side = this.getSide(level, pos, state);
    final float yRot = AngleHelper.horizontalAngle(side) + 180.0F;
    final float xRot = side == Direction.UP ? 90.0F : side == Direction.DOWN ? 270.0F : 0.0F;
    TransformStack.of(ms).rotateYDegrees(yRot).rotateXDegrees(xRot);
  }

  private Direction getSide(final LevelAccessor level, final BlockPos pos, final BlockState state) {
    float frontYaw = 0.0F;
    if (level.getBlockEntity(pos) instanceof PotatoTurretBlockEntity turret) {
      frontYaw = turret.getFrontYaw();
    }
    final Vec3 localDirection =
        PotatoTurretGeometry.aimVector(frontYaw + this.slot.relativeYaw(), 0.0F);
    final Vec3 blockDirection =
        PotatoTurretOrientation.of(PotatoTurretBlock.getUp(state)).localToWorld(localDirection);
    return Direction.getNearest(blockDirection.x, blockDirection.y, blockDirection.z);
  }
}
