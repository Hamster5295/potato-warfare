package org.hamster5295.waxprotection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.hamster5295.waxprotection.core.rules.ProtectionCostRules;
import org.junit.jupiter.api.Test;

class ProtectionCostRulesTest {
  private static final int FULL_COST = 20;

  @Test
  void severityZeroIsSkippedAndInvalidValuesAreIgnored() {
    assertEquals(0, ProtectionCostRules.costForSeverity(0.0F, FULL_COST));
    assertEquals(0, ProtectionCostRules.costForSeverity(-0.5F, FULL_COST));
    assertEquals(0, ProtectionCostRules.costForSeverity(Float.NaN, FULL_COST));
    assertEquals(0, ProtectionCostRules.costForSeverity(Float.NEGATIVE_INFINITY, FULL_COST));
    assertFalse(ProtectionCostRules.isPositiveSeverity(0.0F));
    assertFalse(ProtectionCostRules.isPositiveSeverity(Float.NaN));
    assertTrue(ProtectionCostRules.isPositiveSeverity(0.01F));
  }

  @Test
  void fullDestructionCostsTwentyAndIntermediateSeveritiesScaleLinearly() {
    assertEquals(20, ProtectionCostRules.costForSeverity(1.0F, FULL_COST));
    assertEquals(20, ProtectionCostRules.costForSeverity(2.0F, FULL_COST));
    assertEquals(20, ProtectionCostRules.costForSeverity(Float.POSITIVE_INFINITY, FULL_COST));

    assertEquals(1, ProtectionCostRules.costForSeverity(0.01F, FULL_COST));
    assertEquals(1, ProtectionCostRules.costForSeverity(0.05F, FULL_COST));
    assertEquals(2, ProtectionCostRules.costForSeverity(0.051F, FULL_COST));
    assertEquals(2, ProtectionCostRules.costForSeverity(0.1F, FULL_COST));
    assertEquals(5, ProtectionCostRules.costForSeverity(0.25F, FULL_COST));
    assertEquals(10, ProtectionCostRules.costForSeverity(0.5F, FULL_COST));
    assertEquals(15, ProtectionCostRules.costForSeverity(0.75F, FULL_COST));
    assertEquals(19, ProtectionCostRules.costForSeverity(0.91F, FULL_COST));
    assertEquals(20, ProtectionCostRules.costForSeverity(1.0F, FULL_COST));
  }

  @Test
  void configuredProtectionCostAndZeroCostAreSupported() {
    assertEquals(50, ProtectionCostRules.costForSeverity(1.0F, 50));
    assertEquals(25, ProtectionCostRules.costForSeverity(0.5F, 50));
    assertEquals(0, ProtectionCostRules.costForSeverity(1.0F, 0));
    assertTrue(ProtectionCostRules.isPositiveSeverity(1.0F));
  }
}
