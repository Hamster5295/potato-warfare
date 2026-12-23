package org.hamster5295.waxprotection.bootstrap;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import org.hamster5295.waxprotection.compat.cbc.CbcCompat;
import org.hamster5295.waxprotection.core.protection.ProtectionService;

/**
 * Registers optional compatibility modules. Required integrations (Sable, Create, Aeronautics) are
 * wired directly by the mod bootstrap; optional mods live under {@code compat}.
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
