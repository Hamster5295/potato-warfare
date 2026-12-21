package org.hamster5295.waxprotection;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.hamster5295.waxprotection.core.rules.CapacityRules;
import org.junit.jupiter.api.Test;

class CapacityRulesTest {
  private static final int SMALL_CAPACITY = 1600;
  private static final int MEDIUM_CAPACITY = 12800;
  private static final int LARGE_CAPACITY = 43200;

  @Test
  void honeycombAddsOneHundredAndNeverOverflows() {
    assertEquals(100, CapacityRules.addCapacity(0, 100, SMALL_CAPACITY));
    assertEquals(1500, CapacityRules.addCapacity(1400, 100, SMALL_CAPACITY));
    assertEquals(1600, CapacityRules.addCapacity(1500, 100, SMALL_CAPACITY));
    assertEquals(1600, CapacityRules.addCapacity(1600, 100, SMALL_CAPACITY));
  }

  @Test
  void configuredCapacityAndPointsAreRespected() {
    assertEquals(43200, CapacityRules.addCapacity(43150, 100, LARGE_CAPACITY));
    assertEquals(12800, CapacityRules.addCapacity(12750, 100, MEDIUM_CAPACITY));
    assertEquals(1600, CapacityRules.addCapacity(0, 2000, SMALL_CAPACITY));
    assertEquals(100, CapacityRules.addCapacity(100, 0, SMALL_CAPACITY));
  }

  @Test
  void comparatorOutputScalesLinearlyFromZeroToFifteen() {
    assertEquals(0, CapacityRules.comparatorSignal(0, SMALL_CAPACITY));
    assertEquals(7, CapacityRules.comparatorSignal(800, SMALL_CAPACITY));
    assertEquals(15, CapacityRules.comparatorSignal(1600, SMALL_CAPACITY));
    assertEquals(15, CapacityRules.comparatorSignal(5000, SMALL_CAPACITY));
    assertEquals(0, CapacityRules.comparatorSignal(-10, SMALL_CAPACITY));
  }

  @Test
  void comparatorUsesTheCapacityLimitOfTheCurrentSize() {
    assertEquals(7, CapacityRules.comparatorSignal(6400, MEDIUM_CAPACITY));
    assertEquals(15, CapacityRules.comparatorSignal(12800, MEDIUM_CAPACITY));
    assertEquals(0, CapacityRules.comparatorSignal(800, MEDIUM_CAPACITY));
    assertEquals(15, CapacityRules.comparatorSignal(43200, LARGE_CAPACITY));
  }
}
