package io.github.hamster5295.potatowarfare.bootstrap;

import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionService;
import io.github.hamster5295.potatowarfare.compat.cbc.CbcCompat;
import io.github.hamster5295.potatowarfare.compat.spore.SporeCompat;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;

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
    // Spore is optional.
    if (ModList.get().isLoaded("spore")) {
      SporeCompat.register(modContainer, protectionService);
    }
  }
}
