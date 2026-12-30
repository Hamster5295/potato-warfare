package io.github.hamster5295.potatowarfare.client.content.blocks.scope;

/** Pure zoom state math for the Spyglass Scope. */
public final class ScopeZoom {
  public static final double MIN_ZOOM = 1.0;
  public static final double MAX_ZOOM = 8.0;
  public static final double STEP_FACTOR = 1.25;

  private ScopeZoom() {}

  public static double applyScroll(final double currentZoom, final double scrollDelta) {
    final double clamped = clamp(currentZoom);
    if (scrollDelta > 0.0) {
      return Math.min(MAX_ZOOM, clamped * STEP_FACTOR);
    }
    if (scrollDelta < 0.0) {
      return Math.max(MIN_ZOOM, clamped / STEP_FACTOR);
    }
    return clamped;
  }

  public static double clamp(final double zoom) {
    return Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom));
  }
}
