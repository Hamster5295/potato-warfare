package io.github.hamster5295.potatowarfare.items.cannon;

/** Per-cannon tuning. Never mutate the shared projectile registry entry. */
public record CannonBuild(Barrel barrel, boolean loader) {
  public enum Barrel {
    STANDARD,
    LONG,
    RAPID,
    SCATTER
  }

  public static final CannonBuild STOCK = new CannonBuild(Barrel.STANDARD, false);

  public int reload(int ticks, boolean mounted) {
    float factor =
        switch (barrel) {
          case STANDARD -> 1f;
          case LONG -> mounted ? 1.1f : 1.25f;
          case RAPID -> mounted ? .5f : .65f;
          case SCATTER -> mounted ? 2f : 1.75f;
        };
    if (loader) factor *= mounted ? .75f : .85f;
    return Math.max(1, Math.round(ticks * factor));
  }

  public float velocity(float speed, boolean mounted) {
    return speed
        * switch (barrel) {
          case STANDARD -> 1f;
          case LONG -> mounted ? 1.6f : 1.35f;
          case RAPID -> mounted ? .9f : .8f;
          case SCATTER -> mounted ? .85f : .7f;
        };
  }

  public int split(int original, boolean mounted) {
    return barrel == Barrel.SCATTER ? Math.max(original, mounted ? 4 : 3) : original;
  }
}
