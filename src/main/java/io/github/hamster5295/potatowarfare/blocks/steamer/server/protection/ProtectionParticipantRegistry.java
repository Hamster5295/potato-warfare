package io.github.hamster5295.potatowarfare.blocks.steamer.server.protection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Collects protection participants from all registered content providers. */
public final class ProtectionParticipantRegistry {
  private final List<ProtectionParticipantProvider> providers = new ArrayList<>();

  public void register(final ProtectionParticipantProvider provider) {
    this.providers.add(Objects.requireNonNull(provider, "provider"));
  }

  public List<ProtectionParticipant> resolve(
      final ServerLevel level, final Iterable<? extends BlockEntity> blockEntities) {
    final List<ProtectionParticipant> result = new ArrayList<>();
    final Set<ProtectionParticipant> seen = Collections.newSetFromMap(new IdentityHashMap<>());
    for (final BlockEntity blockEntity : blockEntities) {
      for (final ProtectionParticipantProvider provider : this.providers) {
        final ProtectionParticipant participant = provider.participantFor(level, blockEntity);
        if (participant != null && seen.add(participant)) {
          result.add(participant);
        }
      }
    }
    return result;
  }
}
