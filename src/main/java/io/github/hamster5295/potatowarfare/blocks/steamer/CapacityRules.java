package io.github.hamster5295.potatowarfare.blocks.steamer;

/** Pure arithmetic for steamer capacity and comparator output. */
public final class CapacityRules {
  private CapacityRules() {}

  public static int clampCapacity(final int capacity, final int maxCapacity) {
    final int max = Math.max(0, maxCapacity);
    return Math.max(0, Math.min(max, capacity));
  }

  /** One honeycomb adds points, but the stored capacity never exceeds the current limit. */
  public static int addCapacity(final int current, final int amount, final int maxCapacity) {
    final int max = Math.max(0, maxCapacity);
    final int clampedCurrent = clampCapacity(current, max);
    return (int) Math.min(max, (long) clampedCurrent + Math.max(0, amount));
  }

  /** Comparator output is linear in the stored capacity: 0 at empty, 15 at full. */
  public static int comparatorSignal(final int capacity, final int maxCapacity) {
    if (maxCapacity <= 0) {
      return 0;
    }
    final int clamped = clampCapacity(capacity, maxCapacity);
    return (int) ((long) clamped * 15L / maxCapacity);
  }
}
