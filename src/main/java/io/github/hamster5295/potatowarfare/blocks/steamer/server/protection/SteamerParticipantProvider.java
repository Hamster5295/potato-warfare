package io.github.hamster5295.potatowarfare.blocks.steamer.server.protection;

import io.github.hamster5295.potatowarfare.blocks.steamer.server.SteamerBlockEntity;
import io.github.hamster5295.potatowarfare.core.protection.ProtectionParticipant;
import io.github.hamster5295.potatowarfare.core.protection.ProtectionParticipantProvider;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Makes steamer controllers and standalone steamers participate in protection settlement. */
public final class SteamerParticipantProvider implements ProtectionParticipantProvider {
  @Nullable
  @Override
  public ProtectionParticipant participantFor(
      final ServerLevel level, final BlockEntity blockEntity) {
    if (!(blockEntity instanceof SteamerBlockEntity steamer) || steamer.isRemoved()) {
      return null;
    }
    // A multiblock is one logical steamer: only its controller participates, never its members.
    return steamer.isMember() ? null : steamer;
  }
}
