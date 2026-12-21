package org.hamster5295.waxprotection.compat;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import org.hamster5295.waxprotection.compat.cbc.CbcCompat;
import org.hamster5295.waxprotection.compat.sable.SableTargetResolver;
import org.hamster5295.waxprotection.protection.ProtectionService;

/**
 * Installs the compatibility layers. Each supported mod lives in its own sub-package and talks to
 * the core through the protection service or a target resolver.
 */
public final class CompatLoader {
  private CompatLoader() {}

  public static void install(final ModContainer modContainer) {
    // Sable is a required dependency and supplies physical bodies.
    ProtectionService.setResolver(SableTargetResolver.INSTANCE);

    // Create Big Cannons is optional.
    if (ModList.get().isLoaded("createbigcannons")) {
      CbcCompat.register(modContainer);
    }
  }
}
