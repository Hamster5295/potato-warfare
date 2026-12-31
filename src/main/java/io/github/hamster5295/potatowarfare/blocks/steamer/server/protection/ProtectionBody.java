package io.github.hamster5295.potatowarfare.blocks.steamer.server.protection;

import net.minecraft.core.BlockPos;
import org.joml.Vector3dc;

/**
 * Opaque handle for a physical body, supplied by a compatibility layer. The core protection logic
 * only needs to know which body a block belongs to and where its block centres are in world space.
 */
public interface ProtectionBody {
  Vector3dc blockCenterToWorld(BlockPos pos);
}
