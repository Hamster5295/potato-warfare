package io.github.hamster5295.potatowarfare.blocks.steamer.server.protection;

import net.minecraft.core.BlockPos;

/** Receives successful protection events from a settlement session. */
@FunctionalInterface
public interface ProtectionEventSink {
  void onBlockProtected(BlockPos pos, float severity, int cost);
}
