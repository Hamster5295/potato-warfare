package io.github.hamster5295.potatowarfare.blocks.steamer.server.protection;

/** Pure arithmetic converting a destruction severity into a protection cost. */
public final class ProtectionCostRules {
  private ProtectionCostRules() {}

  /**
   * Whether the severity represents actual destruction. Only zero, negative and NaN are skipped.
   */
  public static boolean isPositiveSeverity(final float severity) {
    return severity > 0.0F;
  }

  /** Clamps a positive severity to the supported {@code (0, 1]} range. */
  public static float normalizedSeverity(final float severity) {
    return Math.min(1.0F, Math.max(0.0F, severity));
  }

  /**
   * Converts a destruction severity to the number of points every steamer pays.
   *
   * <p>{@code severity} is the fraction of a block that would be destroyed by one event: {@code 0}
   * means no damage and returns {@code 0}; {@code 1.0} means complete destruction and costs {@code
   * fullCost}. Intermediate values scale linearly and round up, so any non-zero damage with a
   * non-zero cost charges at least one point. A {@code fullCost} of zero means protection is free,
   * not disabled.
   */
  public static int costForSeverity(final float severity, final int fullCost) {
    if (!isPositiveSeverity(severity) || fullCost <= 0) {
      return 0;
    }

    final float normalized = normalizedSeverity(severity);
    // Use the shortest decimal form of the float to avoid 0.1f * 20 becoming 2.0000001.
    final double scaled = Double.parseDouble(Float.toString(normalized)) * (double) fullCost;
    return Math.max(1, (int) Math.ceil(scaled - 1.0E-9));
  }
}
