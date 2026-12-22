package org.hamster5295.waxprotection.core.protection;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.hamster5295.waxprotection.core.rules.ProtectionCostRules;

/**
 * A settlement context for one physical body. The participants and their points are snapshotted
 * when the session is created, so a single explosion uses a stable set of participants for all of
 * its blocks. A direct hit creates a fresh session so it always sees the current participants.
 */
public final class ProtectionSession {
  private final ServerLevel level;
  private final List<ProtectionParticipant> participants;
  private final KilnPointPool pool;
  private final int fullCost;

  ProtectionSession(
      final ServerLevel level, final List<ProtectionParticipant> participants, final int fullCost) {
    this.level = level;
    this.participants = new ArrayList<>(participants);
    this.fullCost = fullCost;
    final int[] initialPoints = new int[this.participants.size()];
    for (int i = 0; i < this.participants.size(); i++) {
      initialPoints[i] = this.participants.get(i).getCapacity();
    }
    this.pool = new KilnPointPool(initialPoints);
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
    BlockProtectedEvent.post(this.level, pos, normalizedSeverity, cost);
    return new ProtectionResult(ProtectionOutcome.PROTECTED, normalizedSeverity, cost);
  }
}
