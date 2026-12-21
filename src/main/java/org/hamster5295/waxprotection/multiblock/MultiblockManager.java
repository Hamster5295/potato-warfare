package org.hamster5295.waxprotection.multiblock;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.hamster5295.waxprotection.CreateAeronauticsWaxProtection;
import org.hamster5295.waxprotection.block.HoneycombSteamerBlock;
import org.hamster5295.waxprotection.blockentity.HoneycombSteamerBlockEntity;

/**
 * Forms and dissolves 2x2x2 medium and 3x3x3 large steamer multiblocks.
 *
 * <p>Formation only happens when a steamer block is placed. Dissolving a structure never
 * automatically forms new structures from the remaining blocks.
 */
public final class MultiblockManager {
  private MultiblockManager() {}

  /**
   * Attempts to form a large (preferred) or medium multiblock containing the newly placed block.
   */
  public static void tryForm(final ServerLevel level, final BlockPos placedPos) {
    final BlockEntity blockEntity = level.getBlockEntity(placedPos);
    if (!(blockEntity instanceof HoneycombSteamerBlockEntity steamer) || !steamer.isStandalone()) {
      return;
    }

    for (final BlockPos origin :
        MultiblockGeometry.originsContaining(placedPos, SteamerTier.LARGE.edgeLength())) {
      if (canFormLarge(level, origin)) {
        form(level, origin, SteamerTier.LARGE);
        return;
      }
    }

    for (final BlockPos origin :
        MultiblockGeometry.originsContaining(placedPos, SteamerTier.MEDIUM.edgeLength())) {
      if (canFormMedium(level, origin)) {
        form(level, origin, SteamerTier.MEDIUM);
        return;
      }
    }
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
      final HoneycombSteamerBlockEntity steamer = getSteamer(level, pos);
      if (steamer == null) {
        return false;
      }
      if (steamer.isStandalone()) {
        continue;
      }

      // Existing multiblocks may only be absorbed when they are complete 2x2x2 steamers
      // entirely contained in this 3x3x3 cube. Existing large steamers are never absorbed.
      final HoneycombSteamerBlockEntity controller = steamer.resolveController();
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
      final HoneycombSteamerBlockEntity steamer = getSteamer(level, pos);
      if (steamer == null || !steamer.isStandalone()) {
        return false;
      }
    }
    return true;
  }

  private static void form(final ServerLevel level, final BlockPos origin, final SteamerTier tier) {
    final int edge = tier.edgeLength();
    final List<BlockPos> positions = MultiblockGeometry.cubePositions(origin, edge);
    final List<HoneycombSteamerBlockEntity> steamers = new ArrayList<>(positions.size());
    for (final BlockPos pos : positions) {
      final HoneycombSteamerBlockEntity steamer = getSteamer(level, pos);
      if (steamer == null) {
        return;
      }
      steamers.add(steamer);
    }

    // Formation never inherits points or items: all existing items are dropped above the
    // new structure and every member starts with an empty inventory and zero capacity.
    final double dropX = origin.getX() + edge / 2.0;
    final double dropY = origin.getY() + edge + 0.5;
    final double dropZ = origin.getZ() + edge / 2.0;
    for (final HoneycombSteamerBlockEntity steamer : steamers) {
      dropAndClearOwnInventory(level, steamer, dropX, dropY, dropZ);
    }

    final HoneycombSteamerBlockEntity controller = steamers.getFirst();
    for (int i = 0; i < positions.size(); i++) {
      final BlockPos pos = positions.get(i);
      final HoneycombSteamerBlockEntity steamer = steamers.get(i);
      if (pos.equals(origin)) {
        steamer.becomeController(tier, positions);
      } else {
        steamer.becomeMember(tier, origin);
      }
      setLit(level, pos, false);
      level.updateNeighbourForOutputSignal(
          pos, CreateAeronauticsWaxProtection.HONEYCOMB_STEAMER.get());
    }
    controller.setChanged();
  }

  private static void dropAndClearOwnInventory(
      final ServerLevel level,
      final HoneycombSteamerBlockEntity steamer,
      final double x,
      final double y,
      final double z) {
    for (int slot = 0; slot < steamer.getOwnInventory().getSlots(); slot++) {
      final ItemStack stack = steamer.getOwnInventory().getStackInSlot(slot);
      if (!stack.isEmpty()) {
        Containers.dropItemStack(level, x, y, z, stack.copy());
        steamer.getOwnInventory().setStackInSlot(slot, ItemStack.EMPTY);
      }
    }
  }

  /**
   * Called before a steamer block is actually removed. If it belongs to a multiblock, the
   * multiblock is dissolved and every remaining member becomes a standalone small steamer with zero
   * points.
   */
  public static void onSteamerRemoved(
      final ServerLevel level, final BlockPos pos, final HoneycombSteamerBlockEntity steamer) {
    if (steamer.isMember()) {
      final HoneycombSteamerBlockEntity controller = steamer.resolveController();
      if (controller != null) {
        dissolve(level, controller, pos);
      } else {
        steamer.resetToStandalone();
      }
    } else if (steamer.isController()) {
      dissolve(level, steamer, pos);
    }
  }

  private static void dissolve(
      final ServerLevel level,
      final HoneycombSteamerBlockEntity controller,
      final BlockPos brokenPos) {
    final List<BlockPos> positions = new ArrayList<>(controller.getMemberPositions());
    if (!positions.contains(controller.getBlockPos())) {
      positions.add(controller.getBlockPos());
    }

    for (final BlockPos pos : positions) {
      if (pos.equals(brokenPos)) {
        continue;
      }
      final HoneycombSteamerBlockEntity steamer = getSteamer(level, pos);
      if (steamer == null) {
        continue;
      }
      steamer.resetToStandalone();
      setLit(level, pos, false);
      level.updateNeighbourForOutputSignal(
          pos, CreateAeronauticsWaxProtection.HONEYCOMB_STEAMER.get());
    }
  }

  private static void setLit(final ServerLevel level, final BlockPos pos, final boolean lit) {
    final BlockState state = level.getBlockState(pos);
    if (state.getBlock() instanceof HoneycombSteamerBlock
        && state.getValue(HoneycombSteamerBlock.LIT) != lit) {
      level.setBlock(pos, state.setValue(HoneycombSteamerBlock.LIT, lit), 3);
    }
  }

  @Nullable
  private static HoneycombSteamerBlockEntity getSteamer(
      final ServerLevel level, final BlockPos pos) {
    return level.getBlockEntity(pos) instanceof HoneycombSteamerBlockEntity steamer
        ? steamer
        : null;
  }
}
