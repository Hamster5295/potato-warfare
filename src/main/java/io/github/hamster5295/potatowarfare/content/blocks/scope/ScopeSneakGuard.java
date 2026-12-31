package io.github.hamster5295.potatowarfare.content.blocks.scope;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.player.Player;

/** Tracks a sneak press consumed by leaving a scope so it does not immediately dismount a seat. */
public final class ScopeSneakGuard {
  private static final Set<UUID> CONSUMED = ConcurrentHashMap.newKeySet();

  private ScopeSneakGuard() {}

  public static void consumeShift(final Player player) {
    if (player.isShiftKeyDown()) {
      CONSUMED.add(player.getUUID());
    }
  }

  public static boolean shouldSuppressDismount(final Player player) {
    if (!player.isShiftKeyDown()) {
      CONSUMED.remove(player.getUUID());
      return false;
    }
    return CONSUMED.contains(player.getUUID());
  }

  public static void clear(final Player player) {
    CONSUMED.remove(player.getUUID());
  }
}
