package io.github.hamster5295.farmingwarfare.content.blocks.steamer.multiblock;

import io.github.hamster5295.farmingwarfare.common.inventory.InventoryDrops;
import io.github.hamster5295.farmingwarfare.common.multiblock.MultiblockGeometry;
import io.github.hamster5295.farmingwarfare.content.blocks.steamer.SteamerBlockEntity;
import io.github.hamster5295.farmingwarfare.event.ProtectionStateChangedEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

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
    final SteamerBlockEntity placed = MultiblockDetector.getSteamer(level, placedPos);
    if (placed == null || !placed.isStandalone()) {
      return;
    }

    final Optional<MultiblockDetector.Cube> candidate =
        MultiblockDetector.findFormableCube(level, placedPos);
    if (candidate.isPresent()) {
      form(level, candidate.get().origin(), candidate.get().tier());
    }
  }

  private static void form(final ServerLevel level, final BlockPos origin, final SteamerTier tier) {
    final int edge = tier.edgeLength();
    final List<BlockPos> positions = MultiblockGeometry.cubePositions(origin, edge);
    final List<SteamerBlockEntity> steamers = new ArrayList<>(positions.size());
    for (final BlockPos pos : positions) {
      final SteamerBlockEntity steamer = MultiblockDetector.getSteamer(level, pos);
      if (steamer == null) {
        return;
      }
      steamers.add(steamer);
    }

    // Formation never inherits points or items: all existing items are dropped above the
    // new structure and every member starts with an empty inventory and zero capacity.
    final MultiblockGeometry.DropPoint dropPoint = MultiblockGeometry.topCenter(positions);
    for (final SteamerBlockEntity steamer : steamers) {
      InventoryDrops.dropInventory(
          level, steamer.getOwnInventory(), dropPoint.x(), dropPoint.y(), dropPoint.z(), true);
    }

    final SteamerBlockEntity controller = steamers.getFirst();
    for (int i = 0; i < positions.size(); i++) {
      final BlockPos pos = positions.get(i);
      final SteamerBlockEntity steamer = steamers.get(i);
      if (pos.equals(origin)) {
        steamer.becomeController(tier, positions);
      } else {
        steamer.becomeMember(tier, origin);
      }
      SteamerStructureSync.setLit(level, pos, false);
      SteamerStructureSync.setFacing(
          level, pos, MultiblockFrontLayout.facingFor(origin, tier, pos));
      SteamerStructureSync.updateComparator(level, pos);
      SteamerStructureSync.syncToClient(level, pos);
    }
    controller.setChanged();
    ProtectionStateChangedEvent.post(level, positions);
  }

  /**
   * Called before a steamer block is actually removed. If it belongs to a multiblock, the
   * multiblock is dissolved and every remaining member becomes a standalone small steamer with zero
   * points.
   */
  public static void onSteamerRemoved(
      final ServerLevel level, final BlockPos pos, final SteamerBlockEntity steamer) {
    if (steamer.isMember()) {
      final SteamerBlockEntity controller = steamer.resolveController();
      if (controller != null) {
        dropControllerInventoryAtTop(level, controller);
        dissolve(level, controller, pos);
      } else {
        steamer.resetToStandalone();
      }
    } else if (steamer.isController()) {
      dropControllerInventoryAtTop(level, steamer);
      dissolve(level, steamer, pos);
    } else {
      ProtectionStateChangedEvent.post(level, List.of(pos));
    }
  }

  private static void dropControllerInventoryAtTop(
      final ServerLevel level, final SteamerBlockEntity controller) {
    final List<BlockPos> positions = new ArrayList<>(controller.getMemberPositions());
    if (!positions.contains(controller.getBlockPos())) {
      positions.add(controller.getBlockPos());
    }
    final MultiblockGeometry.DropPoint dropPoint = MultiblockGeometry.topCenter(positions);
    InventoryDrops.dropInventory(
        level, controller.getOwnInventory(), dropPoint.x(), dropPoint.y(), dropPoint.z(), true);
  }

  private static void dissolve(
      final ServerLevel level, final SteamerBlockEntity controller, final BlockPos brokenPos) {
    final List<BlockPos> positions = new ArrayList<>(controller.getMemberPositions());
    if (!positions.contains(controller.getBlockPos())) {
      positions.add(controller.getBlockPos());
    }

    for (final BlockPos pos : positions) {
      if (pos.equals(brokenPos)) {
        continue;
      }
      final SteamerBlockEntity steamer = MultiblockDetector.getSteamer(level, pos);
      if (steamer == null) {
        continue;
      }
      steamer.resetToStandalone();
      SteamerStructureSync.setLit(level, pos, false);
      SteamerStructureSync.updateComparator(level, pos);
      SteamerStructureSync.syncToClient(level, pos);
    }
    ProtectionStateChangedEvent.post(level, positions);
  }
}
