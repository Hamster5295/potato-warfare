package org.hamster5295.waxprotection.multiblock;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;

public final class MultiblockGeometry {
  private static final Comparator<BlockPos> ORIGIN_ORDER =
      Comparator.<BlockPos>comparingInt(BlockPos::getX)
          .thenComparingInt(BlockPos::getY)
          .thenComparingInt(BlockPos::getZ);

  private MultiblockGeometry() {}

  /**
   * All cube origins whose cube of the given edge length contains {@code pos}, sorted by minimum
   * corner (X, then Y, then Z) so formation always picks a deterministic cube.
   */
  public static List<BlockPos> originsContaining(final BlockPos pos, final int edgeLength) {
    final List<BlockPos> origins = new ArrayList<>(edgeLength * edgeLength * edgeLength);
    for (int dx = 0; dx < edgeLength; dx++) {
      for (int dy = 0; dy < edgeLength; dy++) {
        for (int dz = 0; dz < edgeLength; dz++) {
          origins.add(pos.offset(-dx, -dy, -dz));
        }
      }
    }
    origins.sort(ORIGIN_ORDER);
    return origins;
  }

  public static List<BlockPos> cubePositions(final BlockPos origin, final int edgeLength) {
    final List<BlockPos> positions = new ArrayList<>(edgeLength * edgeLength * edgeLength);
    for (int dx = 0; dx < edgeLength; dx++) {
      for (int dy = 0; dy < edgeLength; dy++) {
        for (int dz = 0; dz < edgeLength; dz++) {
          positions.add(origin.offset(dx, dy, dz));
        }
      }
    }
    return positions;
  }

  public static boolean isInside(final BlockPos pos, final BlockPos origin, final int edgeLength) {
    return pos.getX() >= origin.getX()
        && pos.getX() < origin.getX() + edgeLength
        && pos.getY() >= origin.getY()
        && pos.getY() < origin.getY() + edgeLength
        && pos.getZ() >= origin.getZ()
        && pos.getZ() < origin.getZ() + edgeLength;
  }
}
