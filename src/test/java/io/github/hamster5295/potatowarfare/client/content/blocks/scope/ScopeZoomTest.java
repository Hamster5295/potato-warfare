package io.github.hamster5295.potatowarfare.client.content.blocks.scope;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ScopeZoomTest {
  @Test
  void scrollUpZoomsInAndCapsAtEightTimes() {
    assertEquals(1.25, ScopeZoom.applyScroll(1.0, 1.0), 1.0E-9);
    assertEquals(8.0, ScopeZoom.applyScroll(7.0, 1.0), 1.0E-9);
    assertEquals(8.0, ScopeZoom.applyScroll(8.0, 1.0), 1.0E-9);
  }

  @Test
  void scrollDownZoomsOutAndCapsAtNormal() {
    assertEquals(1.0, ScopeZoom.applyScroll(1.25, -1.0), 1.0E-9);
    assertEquals(1.0, ScopeZoom.applyScroll(1.0, -1.0), 1.0E-9);
  }

  @Test
  void zeroScrollKeepsZoomWithinBounds() {
    assertEquals(1.0, ScopeZoom.applyScroll(0.5, 0.0), 1.0E-9);
    assertEquals(8.0, ScopeZoom.applyScroll(99.0, 0.0), 1.0E-9);
  }
}
