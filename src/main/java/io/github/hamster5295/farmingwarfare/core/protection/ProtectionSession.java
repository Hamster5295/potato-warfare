package io.github.hamster5295.farmingwarfare.core.protection;

import io.github.hamster5295.farmingwarfare.api.ProtectionOutcome;
import io.github.hamster5295.farmingwarfare.api.ProtectionResult;
import io.github.hamster5295.farmingwarfare.core.rules.ProtectionCostRules;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;

/**
 * A settlement context for one physical body. The participants and their points are snapshotted
 * when the session is created, so a single explosion uses a stable set of participants for all of
 * its blocks. A direct hit creates a fresh session so it always sees the current participants.
 *
 * <p>This class has no knowledge of levels, events or compatibility mods. Successful protections
 * are reported through the injected {@link ProtectionEventSink}.
 */
public final class ProtectionSession {
  private final List<ProtectionParticipant> participants;
  private final ProtectionPointPool pool;
  private final int fullCost;
  private final ProtectionEventSink eventSink;

  ProtectionSession(
      final List<ProtectionParticipant> participants,
      final int fullCost,
      final ProtectionEventSink eventSink) {
    this.participants = new ArrayList<>(participants);
    this.fullCost = fullCost;
    this.eventSink = Objects.requireNonNull(eventSink, "eventSink");
    final int[] initialPoints = new int[this.participants.size()];
    for (int i = 0; i < this.participants.size(); i++) {
      initialPoints[i] = this.participants.get(i).getCapacity();
    }
    this.pool = new ProtectionPointPool(initialPoints);
  }

  public boolean hasSteamers() {
    return !this.participants.isEmpty();
  }

  /** Attempts to block one destructive event with the given severity. */
  public ProtectionResult tryProtect(final BlockPos pos, final float severity) {
    if (!ProtectionCostRules.isPositiveSeverity(severity)) {
      return ProtectionResult.skipped();
    }

    final float normalizedSeverity = ProtectionCostRules.normalizedSeverity(severity);
    final int cost = ProtectionCostRules.costForSeverity(normalizedSeverity, this.fullCost);
    if (this.participants.isEmpty()) {
      return new ProtectionResult(ProtectionOutcome.NO_STEAMERS, normalizedSeverity, 0);
    }

    // A cost of zero (free protection) still protects as long as steamers exist.
    if (!this.pool.trySpend(cost)) {
      return new ProtectionResult(ProtectionOutcome.INSUFFICIENT, normalizedSeverity, 0);
    }

    // Every steamer on the body pays once for this protected event.
    for (int i = 0; i < this.participants.size(); i++) {
      this.participants.get(i).setCapacity(this.pool.getPoints(i));
    }
    this.eventSink.onBlockProtected(pos, normalizedSeverity, cost);
    return new ProtectionResult(ProtectionOutcome.PROTECTED, normalizedSeverity, cost);
  }
}
