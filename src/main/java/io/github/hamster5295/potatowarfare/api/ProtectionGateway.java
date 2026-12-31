package io.github.hamster5295.potatowarfare.api;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/** API-facing protection contract implemented by the steamer protection service. */
public interface ProtectionGateway {
  boolean isOnPhysicalBody(Level level, BlockPos pos);

  ProtectionResult tryProtect(ServerLevel level, BlockPos pos, float severity);
}
