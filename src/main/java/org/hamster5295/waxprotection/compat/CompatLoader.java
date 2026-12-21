package org.hamster5295.waxprotection.compat;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import org.hamster5295.waxprotection.compat.cbc.CbcCompat;
import org.hamster5295.waxprotection.core.protection.ProtectionService;

/**
 * Registers optional compatibility modules. Each supported mod lives in its own sub-package and
 * talks to the core through the injected protection service.
 */
public final class CompatLoader {
  private CompatLoader() {}

  public static void registerOptional(
      final ModContainer modContainer, final ProtectionService protectionService) {
    // Create Big Cannons is optional.
    if (ModList.get().isLoaded("createbigcannons")) {
      CbcCompat.register(modContainer, protectionService);
    }
  }
}
