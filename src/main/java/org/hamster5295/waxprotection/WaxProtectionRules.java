package org.hamster5295.waxprotection;

/**
 * Numeric rules shared by the steamer, the GUI and the protection service. Capacity limits,
 * smelting time, honeycomb points and protection cost come from {@code WaxProtectionConfig}; these
 * helpers only apply the arithmetic.
 */
public final class WaxProtectionRules {
  private WaxProtectionRules() {}

  /** One honeycomb adds points, but the stored capacity never exceeds the current limit. */
  public static int addCapacity(final int current, final int amount, final int maxCapacity) {
    final int max = Math.max(0, maxCapacity);
    final int clampedCurrent = Math.max(0, Math.min(max, current));
    return (int) Math.min(max, (long) clampedCurrent + Math.max(0, amount));
  }

  /** Comparator output is linear in the stored capacity: 0 at empty, 15 at full. */
  public static int comparatorSignal(final int capacity, final int maxCapacity) {
    if (maxCapacity <= 0) {
      return 0;
    }
    final int clamped = Math.max(0, Math.min(maxCapacity, capacity));
    return (int) ((long) clamped * 15L / maxCapacity);
  }

  /**
   * Whether the severity represents actual destruction. Only zero, negative and NaN are skipped.
   */
  public static boolean isPositiveSeverity(final float severity) {
    return severity > 0.0F;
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

    final float clamped = Math.min(1.0F, severity);
    // Use the shortest decimal form of the float to avoid 0.1f * 20 becoming 2.0000001.
    final double scaled = Double.parseDouble(Float.toString(clamped)) * (double) fullCost;
    return Math.max(1, (int) Math.ceil(scaled - 1.0E-9));
  }
}
