package io.github.hamster5295.farmingwarfare.core.protection;

/**
 * The shared points of all participants on one physical body during a single protection session.
 *
 * <p>Spending is atomic: either every participant can pay the cost and all of them are charged, or
 * nobody is charged at all.
 */
public final class ProtectionPointPool {
  private final int[] points;

  public ProtectionPointPool(final int[] initialPoints) {
    this.points = initialPoints.clone();
    for (int i = 0; i < this.points.length; i++) {
      this.points[i] = Math.max(0, this.points[i]);
    }
  }

  public boolean isEmpty() {
    return this.points.length == 0;
  }

  public boolean canSpend(final int cost) {
    if (this.points.length == 0 || cost < 0) {
      return false;
    }
    for (final int remaining : this.points) {
      if (remaining < cost) {
        return false;
      }
    }
    return true;
  }

  public boolean trySpend(final int cost) {
    if (!this.canSpend(cost)) {
      return false;
    }
    for (int i = 0; i < this.points.length; i++) {
      this.points[i] -= cost;
    }
    return true;
  }

  public int size() {
    return this.points.length;
  }

  public int getPoints(final int index) {
    return this.points[index];
  }
}
