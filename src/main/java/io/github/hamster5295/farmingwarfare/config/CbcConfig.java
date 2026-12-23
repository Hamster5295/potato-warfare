package io.github.hamster5295.farmingwarfare.config;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Configuration for the optional Create Big Cannons integration. */
public final class CbcConfig {
  private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

  public static final ModConfigSpec.DoubleValue DIRECT_HIT_SEVERITY =
      BUILDER
          .comment(
              "Destruction severity passed to the protection service for each blocked Create Big Cannons direct projectile hit.",
              "0.0 skips direct-hit protection, 1.0 costs 20 points from every steamer on the body, intermediate values scale proportionally.")
          .defineInRange("cbcDirectHitSeverity", 1.0D, 0.0D, 1.0D);

  static final ModConfigSpec SPEC = BUILDER.build();

  private CbcConfig() {}

  public static void register(final ModContainer modContainer) {
    modContainer.registerConfig(ModConfig.Type.COMMON, SPEC);
  }

  public static float directHitSeverity() {
    return (float) DIRECT_HIT_SEVERITY.getAsDouble();
  }
}
