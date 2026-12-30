package io.github.hamster5295.potatowarfare.core.protection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.hamster5295.potatowarfare.core.rules.ProtectionCostRules;
import org.junit.jupiter.api.Test;

class ProtectionPointPoolTest {
  private static final int FULL_COST = 20;

  @Test
  void everySteamerPaysOnceForEachProtectedBlock() {
    final ProtectionPointPool pool = new ProtectionPointPool(new int[] {100, 60});

    assertTrue(pool.trySpend(20));
    assertEquals(80, pool.getPoints(0));
    assertEquals(40, pool.getPoints(1));

    assertTrue(pool.trySpend(20));
    assertEquals(60, pool.getPoints(0));
    assertEquals(20, pool.getPoints(1));

    assertTrue(pool.trySpend(20));
    assertEquals(40, pool.getPoints(0));
    assertEquals(0, pool.getPoints(1));

    assertTrue(pool.trySpend(20));
    assertEquals(20, pool.getPoints(0));
    assertEquals(0, pool.getPoints(1));

    assertTrue(pool.trySpend(20));
    assertEquals(0, pool.getPoints(0));
    assertEquals(0, pool.getPoints(1));

    assertFalse(pool.trySpend(20));
    assertEquals(0, pool.getPoints(0));
    assertEquals(0, pool.getPoints(1));
  }

  @Test
  void partialSeverityChargesItsProportionalCostToEverySteamer() {
    final ProtectionPointPool pool = new ProtectionPointPool(new int[] {30, 25});
    final int partialCost = ProtectionCostRules.costForSeverity(0.5F, FULL_COST);

    assertEquals(10, partialCost);
    assertTrue(pool.trySpend(partialCost));
    assertEquals(20, pool.getPoints(0));
    assertEquals(15, pool.getPoints(1));

    assertTrue(pool.trySpend(partialCost));
    assertEquals(10, pool.getPoints(0));
    assertEquals(5, pool.getPoints(1));

    assertTrue(pool.trySpend(partialCost));
    assertEquals(0, pool.getPoints(0));
    assertEquals(0, pool.getPoints(1));

    assertFalse(pool.trySpend(partialCost));
    assertEquals(0, pool.getPoints(0));
    assertEquals(0, pool.getPoints(1));
  }

  @Test
  void freeProtectionSpendsZeroWithoutFailing() {
    final ProtectionPointPool pool = new ProtectionPointPool(new int[] {0, 0});
    final int cost = ProtectionCostRules.costForSeverity(1.0F, 0);

    assertEquals(0, cost);
    assertTrue(pool.trySpend(cost));
    assertEquals(0, pool.getPoints(0));
    assertEquals(0, pool.getPoints(1));
  }

  @Test
  void oneSteamerCanProtectAndAllSteamersAreChargedUpToTheirPoints() {
    final ProtectionPointPool pool = new ProtectionPointPool(new int[] {200, 19, 200});

    assertTrue(pool.canSpend(20));
    assertTrue(pool.trySpend(20));
    assertEquals(180, pool.getPoints(0));
    assertEquals(0, pool.getPoints(1));
    assertEquals(180, pool.getPoints(2));
  }

  @Test
  void noSteamerIsChargedWhenNoSteamerCanAffordTheBlock() {
    final ProtectionPointPool pool = new ProtectionPointPool(new int[] {10, 19, 5});

    assertFalse(pool.canSpend(20));
    assertFalse(pool.trySpend(20));
    assertEquals(10, pool.getPoints(0));
    assertEquals(19, pool.getPoints(1));
    assertEquals(5, pool.getPoints(2));
  }

  @Test
  void anEmptyPoolCannotProtectAnything() {
    final ProtectionPointPool pool = new ProtectionPointPool(new int[0]);
    assertTrue(pool.isEmpty());
    assertFalse(pool.canSpend(20));
    assertFalse(pool.trySpend(20));
  }
}
