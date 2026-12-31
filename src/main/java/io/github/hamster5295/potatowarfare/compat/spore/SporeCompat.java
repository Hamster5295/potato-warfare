package io.github.hamster5295.potatowarfare.compat.spore;

import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionService;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.neoforged.fml.ModContainer;

/**
 * Optional Spore compatibility.
 *
 * <p>Spore destroys blocks through direct {@code Level.destroyBlock}, {@code Level.removeBlock} and
 * {@code Level.setBlock} calls, and through its custom {@code Utilities.explodeCircle} loop. None
 * of those paths fire NeoForge's {@code LivingDestroyBlockEvent}, and the custom loop does not
 * create an {@code ExplosionEvent}. The actual interception therefore lives in the optional Spore
 * mixin config; this class only records that the compatibility module is active.
 */
public final class SporeCompat {
  private SporeCompat() {}

  public static void register(
      final ModContainer modContainer, final ProtectionService protectionService) {
    PotatoWarfareMod.LOGGER.debug("Enabled Spore block destruction compatibility");
  }
}
