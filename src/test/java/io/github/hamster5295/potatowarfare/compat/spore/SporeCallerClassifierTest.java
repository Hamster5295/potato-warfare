package io.github.hamster5295.potatowarfare.compat.spore;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SporeCallerClassifierTest {
  @Test
  void onlySporeEntityAndUtilityCallersAreDestructiveSources() {
    assertTrue(
        SporeCallerClassifier.isSporeDestructiveSource(
            "com.Harbinger.Spore.Sentities.Calamities.Howitzer"));
    assertTrue(
        SporeCallerClassifier.isSporeDestructiveSource(
            "com.Harbinger.Spore.Sentities.FoliageSpread"));
    assertTrue(
        SporeCallerClassifier.isSporeDestructiveSource(
            "com.Harbinger.Spore.ExtremelySusThings.Utilities"));

    assertFalse(SporeCallerClassifier.isSporeDestructiveSource("com.Harbinger.Spore.Sblocks.Acid"));
    assertFalse(
        SporeCallerClassifier.isSporeDestructiveSource(
            "com.Harbinger.Spore.SBlockEntities.TodBEntity"));
    assertFalse(
        SporeCallerClassifier.isSporeDestructiveSource(
            "com.Harbinger.Spore.Sitems.BaseWeapons.SporeDiggerTools"));
    assertFalse(SporeCallerClassifier.isSporeDestructiveSource("net.minecraft.world.level.Level"));
  }
}
