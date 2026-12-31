package io.github.hamster5295.potatowarfare.blocks.steamer.server.multiblock;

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

  public record TopPoint(double x, double y, double z) {}

  public record DropPoint(double x, double y, double z) {}

  /** Top-surface centre of the bounding box of the given structure blocks. */
  public static TopPoint topSurfaceCenter(final List<BlockPos> positions) {
    if (positions.isEmpty()) {
      throw new IllegalArgumentException("positions must not be empty");
    }
    int minX = Integer.MAX_VALUE;
    int minZ = Integer.MAX_VALUE;
    int maxX = Integer.MIN_VALUE;
    int maxY = Integer.MIN_VALUE;
    int maxZ = Integer.MIN_VALUE;
    for (final BlockPos pos : positions) {
      minX = Math.min(minX, pos.getX());
      minZ = Math.min(minZ, pos.getZ());
      maxX = Math.max(maxX, pos.getX());
      maxY = Math.max(maxY, pos.getY());
      maxZ = Math.max(maxZ, pos.getZ());
    }
    return new TopPoint((minX + maxX + 1) / 2.0, maxY + 1.0, (minZ + maxZ + 1) / 2.0);
  }

  /** Top-centre drop point above the bounding box of the given structure blocks. */
  public static DropPoint topCenter(final List<BlockPos> positions) {
    final TopPoint top = topSurfaceCenter(positions);
    return new DropPoint(top.x(), top.y() + 0.5, top.z());
  }
}
