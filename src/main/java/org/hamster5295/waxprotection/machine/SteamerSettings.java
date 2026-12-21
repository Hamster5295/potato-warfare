package org.hamster5295.waxprotection.machine;

import org.hamster5295.waxprotection.config.WaxProtectionConfig;
import org.hamster5295.waxprotection.multiblock.SteamerTier;

/** Maps server configuration and the steamer tier to runtime machine settings. */
public final class SteamerSettings {
  private SteamerSettings() {}

  public static SteamerMachine.Settings forTier(final SteamerTier tier) {
    return new SteamerMachine.Settings(
        WaxProtectionConfig.smeltTime(),
        WaxProtectionConfig.pointsPerHoneycomb(),
        capacityFor(tier));
  }

  public static int capacityFor(final SteamerTier tier) {
    return switch (tier) {
      case SMALL -> WaxProtectionConfig.smallSteamerCapacity();
      case MEDIUM -> WaxProtectionConfig.mediumSteamerCapacity();
      case LARGE -> WaxProtectionConfig.largeSteamerCapacity();
    };
  }
}
