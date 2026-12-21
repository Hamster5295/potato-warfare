package org.hamster5295.waxprotection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WaxProtectionRulesTest {
  private static final int SMALL_CAPACITY = 1600;
  private static final int MEDIUM_CAPACITY = 12800;
  private static final int LARGE_CAPACITY = 43200;
  private static final int FULL_COST = 20;

  @Test
  void honeycombAddsOneHundredAndNeverOverflows() {
    assertEquals(100, WaxProtectionRules.addCapacity(0, 100, SMALL_CAPACITY));
    assertEquals(1500, WaxProtectionRules.addCapacity(1400, 100, SMALL_CAPACITY));
    assertEquals(1600, WaxProtectionRules.addCapacity(1500, 100, SMALL_CAPACITY));
    assertEquals(1600, WaxProtectionRules.addCapacity(1600, 100, SMALL_CAPACITY));
  }

  @Test
  void configuredCapacityAndPointsAreRespected() {
    assertEquals(43200, WaxProtectionRules.addCapacity(43150, 100, LARGE_CAPACITY));
    assertEquals(12800, WaxProtectionRules.addCapacity(12750, 100, MEDIUM_CAPACITY));
    assertEquals(1600, WaxProtectionRules.addCapacity(0, 2000, SMALL_CAPACITY));
    assertEquals(100, WaxProtectionRules.addCapacity(100, 0, SMALL_CAPACITY));
  }

  @Test
  void comparatorOutputScalesLinearlyFromZeroToFifteen() {
    assertEquals(0, WaxProtectionRules.comparatorSignal(0, SMALL_CAPACITY));
    assertEquals(7, WaxProtectionRules.comparatorSignal(800, SMALL_CAPACITY));
    assertEquals(15, WaxProtectionRules.comparatorSignal(1600, SMALL_CAPACITY));
    assertEquals(15, WaxProtectionRules.comparatorSignal(5000, SMALL_CAPACITY));
    assertEquals(0, WaxProtectionRules.comparatorSignal(-10, SMALL_CAPACITY));
  }

  @Test
  void comparatorUsesTheCapacityLimitOfTheCurrentSize() {
    assertEquals(7, WaxProtectionRules.comparatorSignal(6400, MEDIUM_CAPACITY));
    assertEquals(15, WaxProtectionRules.comparatorSignal(12800, MEDIUM_CAPACITY));
    assertEquals(0, WaxProtectionRules.comparatorSignal(800, MEDIUM_CAPACITY));
    assertEquals(15, WaxProtectionRules.comparatorSignal(43200, LARGE_CAPACITY));
  }

  @Test
  void severityZeroIsSkippedAndInvalidValuesAreIgnored() {
    assertEquals(0, WaxProtectionRules.costForSeverity(0.0F, FULL_COST));
    assertEquals(0, WaxProtectionRules.costForSeverity(-0.5F, FULL_COST));
    assertEquals(0, WaxProtectionRules.costForSeverity(Float.NaN, FULL_COST));
    assertEquals(0, WaxProtectionRules.costForSeverity(Float.NEGATIVE_INFINITY, FULL_COST));
    assertFalse(WaxProtectionRules.isPositiveSeverity(0.0F));
    assertFalse(WaxProtectionRules.isPositiveSeverity(Float.NaN));
    assertTrue(WaxProtectionRules.isPositiveSeverity(0.01F));
  }

  @Test
  void fullDestructionCostsTwentyAndIntermediateSeveritiesScaleLinearly() {
    assertEquals(20, WaxProtectionRules.costForSeverity(1.0F, FULL_COST));
    assertEquals(20, WaxProtectionRules.costForSeverity(2.0F, FULL_COST));
    assertEquals(20, WaxProtectionRules.costForSeverity(Float.POSITIVE_INFINITY, FULL_COST));

    assertEquals(1, WaxProtectionRules.costForSeverity(0.01F, FULL_COST));
    assertEquals(1, WaxProtectionRules.costForSeverity(0.05F, FULL_COST));
    assertEquals(2, WaxProtectionRules.costForSeverity(0.051F, FULL_COST));
    assertEquals(2, WaxProtectionRules.costForSeverity(0.1F, FULL_COST));
    assertEquals(5, WaxProtectionRules.costForSeverity(0.25F, FULL_COST));
    assertEquals(10, WaxProtectionRules.costForSeverity(0.5F, FULL_COST));
    assertEquals(15, WaxProtectionRules.costForSeverity(0.75F, FULL_COST));
    assertEquals(19, WaxProtectionRules.costForSeverity(0.91F, FULL_COST));
    assertEquals(20, WaxProtectionRules.costForSeverity(1.0F, FULL_COST));
  }

  @Test
  void configuredProtectionCostAndZeroCostAreSupported() {
    assertEquals(50, WaxProtectionRules.costForSeverity(1.0F, 50));
    assertEquals(25, WaxProtectionRules.costForSeverity(0.5F, 50));
    assertEquals(0, WaxProtectionRules.costForSeverity(1.0F, 0));
    assertTrue(WaxProtectionRules.isPositiveSeverity(1.0F));
  }

  @Test
  void everySteamerPaysOnceForEachProtectedBlock() {
    final KilnPointPool pool = new KilnPointPool(new int[] {100, 60});

    assertTrue(pool.trySpend(20));
    assertEquals(80, pool.getPoints(0));
    assertEquals(40, pool.getPoints(1));

    assertTrue(pool.trySpend(20));
    assertEquals(60, pool.getPoints(0));
    assertEquals(20, pool.getPoints(1));

    assertTrue(pool.trySpend(20));
    assertEquals(40, pool.getPoints(0));
    assertEquals(0, pool.getPoints(1));

    assertFalse(pool.trySpend(20));
    assertEquals(40, pool.getPoints(0));
    assertEquals(0, pool.getPoints(1));
  }

  @Test
  void partialSeverityChargesItsProportionalCostToEverySteamer() {
    final KilnPointPool pool = new KilnPointPool(new int[] {30, 25});
    final int partialCost = WaxProtectionRules.costForSeverity(0.5F, FULL_COST);

    assertEquals(10, partialCost);
    assertTrue(pool.trySpend(partialCost));
    assertEquals(20, pool.getPoints(0));
    assertEquals(15, pool.getPoints(1));

    assertTrue(pool.trySpend(partialCost));
    assertEquals(10, pool.getPoints(0));
    assertEquals(5, pool.getPoints(1));

    assertFalse(pool.trySpend(partialCost));
    assertEquals(10, pool.getPoints(0));
    assertEquals(5, pool.getPoints(1));
  }

  @Test
  void freeProtectionSpendsZeroWithoutFailing() {
    final KilnPointPool pool = new KilnPointPool(new int[] {0, 0});
    final int cost = WaxProtectionRules.costForSeverity(1.0F, 0);

    assertEquals(0, cost);
    assertTrue(pool.trySpend(cost));
    assertEquals(0, pool.getPoints(0));
    assertEquals(0, pool.getPoints(1));
  }

  @Test
  void noSteamerIsChargedWhenAnySteamerCannotAffordTheBlock() {
    final KilnPointPool pool = new KilnPointPool(new int[] {200, 19, 200});

    assertFalse(pool.canSpend(20));
    assertFalse(pool.trySpend(20));
    assertEquals(200, pool.getPoints(0));
    assertEquals(19, pool.getPoints(1));
    assertEquals(200, pool.getPoints(2));
  }

  @Test
  void anEmptyPoolCannotProtectAnything() {
    final KilnPointPool pool = new KilnPointPool(new int[0]);
    assertTrue(pool.isEmpty());
    assertFalse(pool.canSpend(20));
    assertFalse(pool.trySpend(20));
  }
}
