package io.github.hamster5295.potatowarfare.blocks.steamer.server.protection;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** Application-level listener notified when the settlement service protects a block. */
@FunctionalInterface
public interface ProtectionListener {
  ProtectionListener NOOP = (level, pos, severity, cost) -> {};

  void onBlockProtected(ServerLevel level, BlockPos pos, float severity, int cost);
}
