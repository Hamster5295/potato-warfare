package io.github.hamster5295.potatowarfare.items.cannon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.hamster5295.potatowarfare.items.cannon.CannonBuild.Barrel;
import org.junit.jupiter.api.Test;

class CannonBuildTest {
  @Test
  void stockPreservesAmmoStats() {
    for (boolean mounted : new boolean[] {false, true}) {
      assertEquals(20, CannonBuild.STOCK.reload(20, mounted));
      assertEquals(1.25f, CannonBuild.STOCK.velocity(1.25f, mounted));
      assertEquals(6, CannonBuild.STOCK.split(6, mounted));
    }
  }

  @Test
  void barrelsHaveDistinctTradeoffs() {
    var rifle = new CannonBuild(Barrel.LONG, false);
    assertEquals(1.35f, rifle.velocity(1, false));
    assertEquals(1.6f, rifle.velocity(1, true));
    assertEquals(25, rifle.reload(20, false));
    var rapid = new CannonBuild(Barrel.RAPID, false);
    assertEquals(13, rapid.reload(20, false));
    assertEquals(10, rapid.reload(20, true));
    assertTrue(rapid.velocity(1, true) < 1);
    var scatter = new CannonBuild(Barrel.SCATTER, false);
    assertEquals(3, scatter.split(1, false));
    assertEquals(4, scatter.split(1, true));
    assertEquals(8, scatter.split(8, true));
    assertEquals(40, scatter.reload(20, true));
  }

  @Test
  void loaderStacksWithoutZeroCooldown() {
    for (Barrel barrel : Barrel.values()) {
      var loaded = new CannonBuild(barrel, true);
      for (boolean mounted : new boolean[] {false, true}) {
        assertTrue(loaded.reload(20, mounted) < new CannonBuild(barrel, false).reload(20, mounted));
        assertTrue(loaded.reload(1, mounted) >= 1);
      }
    }
  }
}
