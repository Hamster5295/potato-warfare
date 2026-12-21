package org.hamster5295.waxprotection.protection;

import java.util.ArrayList;
import java.util.List;
import org.hamster5295.waxprotection.KilnPointPool;
import org.hamster5295.waxprotection.WaxProtectionRules;
import org.hamster5295.waxprotection.blockentity.HoneycombSteamerBlockEntity;
import org.hamster5295.waxprotection.config.WaxProtectionConfig;

/**
 * A settlement context for one physical body. The steamers and their points are snapshotted when
 * the session is created, so a single explosion uses a stable set of steamers for all of its
 * blocks. A direct hit creates a fresh session so it always sees the current steamers.
 */
public final class ProtectionSession {
  private final List<HoneycombSteamerBlockEntity> steamers;
  private final KilnPointPool pool;

  ProtectionSession(final List<HoneycombSteamerBlockEntity> steamers) {
    this.steamers = new ArrayList<>(steamers);
    final int[] initialPoints = new int[this.steamers.size()];
    for (int i = 0; i < this.steamers.size(); i++) {
      initialPoints[i] = this.steamers.get(i).getCapacity();
    }
    this.pool = new KilnPointPool(initialPoints);
  }

  public boolean hasSteamers() {
    return !this.steamers.isEmpty();
  }

  /** Attempts to block one destructive event with the given severity. */
  public ProtectionResult tryProtect(final float severity) {
    if (!WaxProtectionRules.isPositiveSeverity(severity)) {
      return ProtectionResult.skipped();
    }

    final float normalizedSeverity = Math.min(1.0F, severity);
    final int cost =
        WaxProtectionRules.costForSeverity(
            normalizedSeverity, WaxProtectionConfig.protectionCostPerBlock());
    if (this.steamers.isEmpty()) {
      return new ProtectionResult(ProtectionOutcome.NO_STEAMERS, normalizedSeverity, 0);
    }

    // A cost of zero (free protection) still protects as long as steamers exist.
    if (!this.pool.trySpend(cost)) {
      return new ProtectionResult(ProtectionOutcome.INSUFFICIENT, normalizedSeverity, 0);
    }

    // Every steamer on the body pays once for this protected event.
    for (int i = 0; i < this.steamers.size(); i++) {
      this.steamers.get(i).setCapacity(this.pool.getPoints(i));
    }
    return new ProtectionResult(ProtectionOutcome.PROTECTED, normalizedSeverity, cost);
  }
}
