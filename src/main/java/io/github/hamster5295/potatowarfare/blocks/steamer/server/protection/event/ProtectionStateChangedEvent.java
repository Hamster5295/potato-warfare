package io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.event;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Posted on the game event bus after a steamer's displayed state (capacity or multiblock
 * membership) changes. Compatibility layers can use this to refresh external displays without
 * polling.
 */
public final class ProtectionStateChangedEvent extends Event {
  private final Level level;
  private final List<BlockPos> positions;

  private ProtectionStateChangedEvent(final Level level, final List<BlockPos> positions) {
    this.level = level;
    this.positions = positions;
  }

  public Level getLevel() {
    return this.level;
  }

  public List<BlockPos> getPositions() {
    return this.positions;
  }

  public static void post(final Level level, final Iterable<BlockPos> positions) {
    if (level == null || level.isClientSide) {
      return;
    }
    final List<BlockPos> copied = new ArrayList<>();
    for (final BlockPos pos : positions) {
      copied.add(pos.immutable());
    }
    if (!copied.isEmpty()) {
      NeoForge.EVENT_BUS.post(new ProtectionStateChangedEvent(level, List.copyOf(copied)));
    }
  }
}
