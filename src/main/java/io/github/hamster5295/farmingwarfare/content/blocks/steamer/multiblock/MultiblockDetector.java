package io.github.hamster5295.farmingwarfare.content.blocks.steamer.multiblock;

import io.github.hamster5295.farmingwarfare.common.multiblock.MultiblockGeometry;
import io.github.hamster5295.farmingwarfare.content.blocks.steamer.SteamerBlockEntity;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** Pure multiblock candidate detection; this class never mutates the world. */
final class MultiblockDetector {
  record Cube(BlockPos origin, SteamerTier tier) {}

  private MultiblockDetector() {}

  static Optional<Cube> findFormableCube(final ServerLevel level, final BlockPos placedPos) {
    for (final BlockPos origin :
        MultiblockGeometry.originsContaining(placedPos, SteamerTier.LARGE.edgeLength())) {
      if (canFormLarge(level, origin)) {
        return Optional.of(new Cube(origin, SteamerTier.LARGE));
      }
    }

    for (final BlockPos origin :
        MultiblockGeometry.originsContaining(placedPos, SteamerTier.MEDIUM.edgeLength())) {
      if (canFormMedium(level, origin)) {
        return Optional.of(new Cube(origin, SteamerTier.MEDIUM));
      }
    }
    return Optional.empty();
  }

  private static boolean canFormLarge(final ServerLevel level, final BlockPos origin) {
    final int edge = SteamerTier.LARGE.edgeLength();
    final List<BlockPos> positions = MultiblockGeometry.cubePositions(origin, edge);

    for (final BlockPos pos : positions) {
      if (getSteamer(level, pos) == null) {
        return false;
      }
    }

    for (final BlockPos pos : positions) {
      final SteamerBlockEntity steamer = getSteamer(level, pos);
      if (steamer == null) {
        return false;
      }
      if (steamer.isStandalone()) {
        continue;
      }

      // Existing multiblocks may only be absorbed when they are complete 2x2x2 steamers
      // entirely contained in this 3x3x3 cube. Existing large steamers are never absorbed.
      final SteamerBlockEntity controller = steamer.resolveController();
      if (controller == null || controller.getTier() != SteamerTier.MEDIUM) {
        return false;
      }
      for (final BlockPos memberPos : controller.getMemberPositions()) {
        if (!MultiblockGeometry.isInside(memberPos, origin, edge)) {
          return false;
        }
      }
    }
    return true;
  }

  private static boolean canFormMedium(final ServerLevel level, final BlockPos origin) {
    final int edge = SteamerTier.MEDIUM.edgeLength();
    for (final BlockPos pos : MultiblockGeometry.cubePositions(origin, edge)) {
      final SteamerBlockEntity steamer = getSteamer(level, pos);
      if (steamer == null || !steamer.isStandalone()) {
        return false;
      }
    }
    return true;
  }

  @Nullable
  static SteamerBlockEntity getSteamer(final ServerLevel level, final BlockPos pos) {
    return level.getBlockEntity(pos) instanceof SteamerBlockEntity steamer ? steamer : null;
  }
}
