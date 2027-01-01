package io.github.hamster5295.potatowarfare.aiming;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Shared placement and orientation helpers for blocks mounted with UP and FRONT properties. */
public final class AimMountBlockHelper {
  private AimMountBlockHelper() {}

  public static BlockState initialState(
      final BlockState defaultState,
      final BlockPlaceContext context,
      final EnumProperty<Direction> upProperty,
      final EnumProperty<Direction> frontProperty) {
    final Direction up = context.getClickedFace();
    // Sable converts this to sub-level-local yaw when placing on a physical body.
    final float playerYRot = context.getRotation();
    final Direction front = AimInitialFacing.initialFront(up, playerYRot);
    return defaultState.setValue(upProperty, up).setValue(frontProperty, front);
  }

  public static BlockState rotate(
      final BlockState state,
      final Rotation rotation,
      final EnumProperty<Direction> upProperty,
      final EnumProperty<Direction> frontProperty) {
    return state
        .setValue(upProperty, rotation.rotate(state.getValue(upProperty)))
        .setValue(frontProperty, rotation.rotate(state.getValue(frontProperty)));
  }

  public static BlockState mirror(
      final BlockState state,
      final Mirror mirror,
      final EnumProperty<Direction> upProperty,
      final EnumProperty<Direction> frontProperty) {
    return state
        .setValue(upProperty, mirror.mirror(state.getValue(upProperty)))
        .setValue(frontProperty, mirror.mirror(state.getValue(frontProperty)));
  }

  public static BlockState rotateAroundFace(
      final BlockState state,
      final Direction targetedFace,
      final EnumProperty<Direction> upProperty,
      final EnumProperty<Direction> frontProperty) {
    final Direction up = state.getValue(upProperty);
    final Direction front = state.getValue(frontProperty);
    return state
        .setValue(upProperty, up.getClockWise(targetedFace.getAxis()))
        .setValue(frontProperty, front.getClockWise(targetedFace.getAxis()));
  }

  public static VoxelShape orientedBox(
      final Direction up,
      final double x1,
      final double y1,
      final double z1,
      final double x2,
      final double y2,
      final double z2) {
    final AimOrientation orientation = AimOrientation.of(up);
    double minX = Double.POSITIVE_INFINITY;
    double minY = Double.POSITIVE_INFINITY;
    double minZ = Double.POSITIVE_INFINITY;
    double maxX = Double.NEGATIVE_INFINITY;
    double maxY = Double.NEGATIVE_INFINITY;
    double maxZ = Double.NEGATIVE_INFINITY;
    for (final double x : new double[] {x1, x2}) {
      for (final double y : new double[] {y1, y2}) {
        for (final double z : new double[] {z1, z2}) {
          final Vec3 corner = new Vec3(x / 16.0 - 0.5, y / 16.0 - 0.5, z / 16.0 - 0.5);
          final Vec3 world = orientation.localToWorld(corner).add(0.5, 0.5, 0.5);
          minX = Math.min(minX, world.x);
          minY = Math.min(minY, world.y);
          minZ = Math.min(minZ, world.z);
          maxX = Math.max(maxX, world.x);
          maxY = Math.max(maxY, world.y);
          maxZ = Math.max(maxZ, world.z);
        }
      }
    }
    return Shapes.box(minX, minY, minZ, maxX, maxY, maxZ);
  }
}
