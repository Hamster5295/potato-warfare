package io.github.hamster5295.farmingwarfare.content.blocks.steamer.multiblock;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * Chooses the block-state facing for each multiblock member so that only the designated exterior
 * faces show the front texture. Non-front members face an adjacent member, hiding their front face.
 */
public final class MultiblockFrontLayout {
  private static final Direction[] HIDDEN_FACING_ORDER = {
    Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST
  };

  private MultiblockFrontLayout() {}

  public static Direction facingFor(
      final BlockPos origin, final SteamerTier tier, final BlockPos pos) {
    final int dx = pos.getX() - origin.getX();
    final int dy = pos.getY() - origin.getY();
    final int dz = pos.getZ() - origin.getZ();
    final int edge = tier.edgeLength();

    final Direction front = frontFacing(tier, dx, dy, dz);
    if (front != null) {
      return front;
    }
    return hiddenFacing(dx, dz, edge);
  }

  @Nullable
  private static Direction frontFacing(
      final SteamerTier tier, final int dx, final int dy, final int dz) {
    if (tier == SteamerTier.MEDIUM) {
      if (dy != 0) {
        return null;
      }
      // Bottom-right block when viewing each of the four sides from outside.
      if (dx == 0 && dz == 0) {
        return Direction.NORTH;
      }
      if (dx == 0 && dz == 1) {
        return Direction.WEST;
      }
      if (dx == 1 && dz == 0) {
        return Direction.EAST;
      }
      if (dx == 1 && dz == 1) {
        return Direction.SOUTH;
      }
      return null;
    }

    if (tier == SteamerTier.LARGE) {
      if (dy != 1) {
        return null;
      }
      // Centre block of each of the four sides.
      if (dx == 1 && dz == 0) {
        return Direction.NORTH;
      }
      if (dx == 1 && dz == 2) {
        return Direction.SOUTH;
      }
      if (dx == 2 && dz == 1) {
        return Direction.EAST;
      }
      if (dx == 0 && dz == 1) {
        return Direction.WEST;
      }
    }
    return null;
  }

  private static Direction hiddenFacing(final int dx, final int dz, final int edge) {
    for (final Direction direction : HIDDEN_FACING_ORDER) {
      final int neighborX = dx + direction.getStepX();
      final int neighborZ = dz + direction.getStepZ();
      if (neighborX >= 0 && neighborX < edge && neighborZ >= 0 && neighborZ < edge) {
        return direction;
      }
    }
    return Direction.NORTH;
  }
}
