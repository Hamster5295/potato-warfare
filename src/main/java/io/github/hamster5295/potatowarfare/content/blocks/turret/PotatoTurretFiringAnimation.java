package io.github.hamster5295.potatowarfare.content.blocks.turret;

/** Firing animation curves reused from Create Aeronautics' fixed potato cannon. */
public final class PotatoTurretFiringAnimation {
  public static final int MAX_TICKS = 100;
  private static final float BELLOW_RETURN_TICKS = 10.0F;

  private PotatoTurretFiringAnimation() {}

  public static float barrelDistance(final float time) {
    final float t = Math.max(time, 0.5F);
    return -0.5F * (0.75F * t * (float) Math.exp(-0.75F * t));
  }

  public static float bellowDistance(final float time) {
    final float progress = Math.max(0.0F, Math.min(time / BELLOW_RETURN_TICKS, 1.0F));
    return 0.15F * (1.0F - progress);
  }
}
