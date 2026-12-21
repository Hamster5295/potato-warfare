package org.hamster5295.waxprotection.config;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.hamster5295.waxprotection.multiblock.SteamerTier;

/** Server gameplay configuration. File: {@code wax-protection-server.toml}. */
public final class WaxProtectionConfig {
  public static final String FILE_NAME = "wax-protection-server.toml";

  private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

  public static final ModConfigSpec.IntValue HONEYCOMB_SMELT_TIME =
      BUILDER
          .comment("Ticks required to smelt one honeycomb. Vanilla furnace speed is 200 ticks.")
          .defineInRange("honeycombSmeltTime", 200, 1, Integer.MAX_VALUE);

  public static final ModConfigSpec.IntValue POINTS_PER_HONEYCOMB =
      BUILDER
          .comment("Points added to the steamer's capacity when one honeycomb finishes smelting.")
          .defineInRange("pointsPerHoneycomb", 100, 0, Integer.MAX_VALUE);

  public static final ModConfigSpec.IntValue PROTECTION_COST_PER_BLOCK =
      BUILDER
          .comment(
              "Points charged from every steamer on the body to protect one fully destroyed block (severity 1.0).",
              "Intermediate severities are scaled proportionally. A value of 0 makes protection free.")
          .defineInRange("protectionCostPerBlock", 20, 0, Integer.MAX_VALUE);

  public static final ModConfigSpec.IntValue SMALL_STEAMER_CAPACITY =
      BUILDER
          .comment("Capacity limit of a single-block small steamer.")
          .defineInRange("smallSteamerCapacity", 1600, 1, Integer.MAX_VALUE);

  public static final ModConfigSpec.IntValue MEDIUM_STEAMER_CAPACITY =
      BUILDER
          .comment("Capacity limit of a 2x2x2 medium steamer.")
          .defineInRange("mediumSteamerCapacity", 12800, 1, Integer.MAX_VALUE);

  public static final ModConfigSpec.IntValue LARGE_STEAMER_CAPACITY =
      BUILDER
          .comment("Capacity limit of a 3x3x3 large steamer.")
          .defineInRange("largeSteamerCapacity", 43200, 1, Integer.MAX_VALUE);

  public static final ModConfigSpec SPEC = BUILDER.build();

  private WaxProtectionConfig() {}

  public static void register(final ModContainer modContainer) {
    modContainer.registerConfig(ModConfig.Type.SERVER, SPEC, FILE_NAME);
  }

  public static int smeltTime() {
    return HONEYCOMB_SMELT_TIME.get();
  }

  public static int pointsPerHoneycomb() {
    return POINTS_PER_HONEYCOMB.get();
  }

  public static int protectionCostPerBlock() {
    return PROTECTION_COST_PER_BLOCK.get();
  }

  public static int capacityFor(final SteamerTier tier) {
    return switch (tier) {
      case SMALL -> SMALL_STEAMER_CAPACITY.get();
      case MEDIUM -> MEDIUM_STEAMER_CAPACITY.get();
      case LARGE -> LARGE_STEAMER_CAPACITY.get();
    };
  }
}
