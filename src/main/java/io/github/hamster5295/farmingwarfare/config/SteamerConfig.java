package io.github.hamster5295.farmingwarfare.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Server configuration specific to the Honeycomb Steamer block feature. */
public final class SteamerConfig {
  private static ModConfigSpec.IntValue honeycombSmeltTime;
  private static ModConfigSpec.IntValue pointsPerHoneycomb;
  private static ModConfigSpec.IntValue smallSteamerCapacity;
  private static ModConfigSpec.IntValue mediumSteamerCapacity;
  private static ModConfigSpec.IntValue largeSteamerCapacity;

  private SteamerConfig() {}

  static void define(final ModConfigSpec.Builder builder) {
    honeycombSmeltTime =
        builder
            .comment("Ticks required to smelt one honeycomb. Vanilla furnace speed is 200 ticks.")
            .defineInRange("honeycombSmeltTime", 200, 1, Integer.MAX_VALUE);
    pointsPerHoneycomb =
        builder
            .comment("Points added to the steamer's capacity when one honeycomb finishes smelting.")
            .defineInRange("pointsPerHoneycomb", 100, 0, Integer.MAX_VALUE);
    smallSteamerCapacity =
        builder
            .comment("Capacity limit of a single-block small steamer.")
            .defineInRange("smallSteamerCapacity", 1600, 1, Integer.MAX_VALUE);
    mediumSteamerCapacity =
        builder
            .comment("Capacity limit of a 2x2x2 medium steamer.")
            .defineInRange("mediumSteamerCapacity", 12800, 1, Integer.MAX_VALUE);
    largeSteamerCapacity =
        builder
            .comment("Capacity limit of a 3x3x3 large steamer.")
            .defineInRange("largeSteamerCapacity", 43200, 1, Integer.MAX_VALUE);
  }

  public static int smeltTime() {
    return honeycombSmeltTime.get();
  }

  public static int pointsPerHoneycomb() {
    return pointsPerHoneycomb.get();
  }

  public static int smallSteamerCapacity() {
    return smallSteamerCapacity.get();
  }

  public static int mediumSteamerCapacity() {
    return mediumSteamerCapacity.get();
  }

  public static int largeSteamerCapacity() {
    return largeSteamerCapacity.get();
  }
}
