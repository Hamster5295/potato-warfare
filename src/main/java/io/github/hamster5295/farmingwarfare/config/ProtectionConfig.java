package io.github.hamster5295.farmingwarfare.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Global protection rules shared by every protection-point provider. */
public final class ProtectionConfig {
  private static ModConfigSpec.IntValue protectionCostPerBlock;

  private ProtectionConfig() {}

  static void define(final ModConfigSpec.Builder builder) {
    protectionCostPerBlock =
        builder
            .comment(
                "Points charged from every steamer on the body to protect one fully destroyed block (severity 1.0).",
                "Intermediate severities are scaled proportionally. A value of 0 makes protection free.")
            .defineInRange("protectionCostPerBlock", 20, 0, Integer.MAX_VALUE);
  }

  public static int protectionCostPerBlock() {
    return protectionCostPerBlock.get();
  }
}
