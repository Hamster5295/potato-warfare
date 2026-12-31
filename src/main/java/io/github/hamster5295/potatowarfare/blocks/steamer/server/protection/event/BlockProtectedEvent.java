package io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Fired on the game event bus after a block was successfully protected by the settlement service.
 */
public final class BlockProtectedEvent extends Event {
  private final ServerLevel level;
  private final BlockPos pos;
  private final float severity;
  private final int cost;

  private BlockProtectedEvent(
      final ServerLevel level, final BlockPos pos, final float severity, final int cost) {
    this.level = level;
    this.pos = pos;
    this.severity = severity;
    this.cost = cost;
  }

  public ServerLevel getLevel() {
    return this.level;
  }

  public BlockPos getPos() {
    return this.pos;
  }

  public float getSeverity() {
    return this.severity;
  }

  public int getCost() {
    return this.cost;
  }

  public static void post(
      final ServerLevel level, final BlockPos pos, final float severity, final int cost) {
    NeoForge.EVENT_BUS.post(new BlockProtectedEvent(level, pos.immutable(), severity, cost));
  }
}
