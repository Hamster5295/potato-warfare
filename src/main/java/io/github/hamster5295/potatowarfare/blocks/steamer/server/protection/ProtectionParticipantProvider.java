package io.github.hamster5295.potatowarfare.blocks.steamer.server.protection;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Content-owned extension point that turns a block entity on a physical body into a protection
 * participant. Each block/item feature registers its own provider, keeping the Sable adapter
 * independent of concrete content classes.
 */
public interface ProtectionParticipantProvider {
  @Nullable
  ProtectionParticipant participantFor(ServerLevel level, BlockEntity blockEntity);
}
