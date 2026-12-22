package org.hamster5295.waxprotection.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.hamster5295.waxprotection.CreateAeronauticsWaxProtection;
import org.hamster5295.waxprotection.block.HoneycombSteamerBlock;

/** Shared block-state synchronization for steamer structures. */
public final class SteamerStructureSync {
  private SteamerStructureSync() {}

  public static void setLit(
      final Level level, final Iterable<BlockPos> positions, final boolean lit) {
    for (final BlockPos pos : positions) {
      setLit(level, pos, lit);
    }
  }

  public static void setLit(final Level level, final BlockPos pos, final boolean lit) {
    final BlockState state = level.getBlockState(pos);
    if (state.getBlock() instanceof HoneycombSteamerBlock
        && state.getValue(HoneycombSteamerBlock.LIT) != lit) {
      level.setBlock(pos, state.setValue(HoneycombSteamerBlock.LIT, lit), 3);
    }
  }

  public static void updateComparators(final Level level, final Iterable<BlockPos> positions) {
    for (final BlockPos pos : positions) {
      updateComparator(level, pos);
    }
  }

  public static void updateComparator(final Level level, final BlockPos pos) {
    if (level.getBlockState(pos).getBlock() instanceof HoneycombSteamerBlock) {
      level.updateNeighbourForOutputSignal(
          pos, CreateAeronauticsWaxProtection.HONEYCOMB_STEAMER.get());
    }
  }

  public static void syncToClient(final Level level, final Iterable<BlockPos> positions) {
    for (final BlockPos pos : positions) {
      syncToClient(level, pos);
    }
  }

  public static void syncToClient(final Level level, final BlockPos pos) {
    if (!level.isClientSide) {
      final BlockState state = level.getBlockState(pos);
      if (state.getBlock() instanceof HoneycombSteamerBlock) {
        level.sendBlockUpdated(pos, state, state, 3);
      }
    }
  }

  public static void setFacing(final Level level, final BlockPos pos, final Direction facing) {
    final BlockState state = level.getBlockState(pos);
    if (state.getBlock() instanceof HoneycombSteamerBlock
        && state.getValue(HoneycombSteamerBlock.FACING) != facing) {
      level.setBlock(pos, state.setValue(HoneycombSteamerBlock.FACING, facing), 3);
    }
  }
}
