package io.github.hamster5295.farmingwarfare.content.blocks.steamer;

import io.github.hamster5295.farmingwarfare.config.SteamerConfig;
import io.github.hamster5295.farmingwarfare.content.blocks.steamer.multiblock.SteamerTier;

/** Maps server configuration and the steamer tier to runtime machine settings. */
public final class SteamerSettings {
  private SteamerSettings() {}

  public static SteamerMachine.Settings forTier(final SteamerTier tier) {
    return new SteamerMachine.Settings(
        SteamerConfig.smeltTime(), SteamerConfig.pointsPerHoneycomb(), capacityFor(tier));
  }

  public static int capacityFor(final SteamerTier tier) {
    return switch (tier) {
      case SMALL -> SteamerConfig.smallSteamerCapacity();
      case MEDIUM -> SteamerConfig.mediumSteamerCapacity();
      case LARGE -> SteamerConfig.largeSteamerCapacity();
    };
  }
}
