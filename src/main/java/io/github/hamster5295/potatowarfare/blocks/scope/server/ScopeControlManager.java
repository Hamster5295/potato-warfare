package io.github.hamster5295.potatowarfare.blocks.scope.server;

import io.github.hamster5295.potatowarfare.blocks.scope.ScopeSneakGuard;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Tracks which scope each player currently controls on the server. */
public final class ScopeControlManager {
  private static final Map<UUID, Session> ACTIVE = new HashMap<>();

  private ScopeControlManager() {}

  public static void begin(
      final ServerLevel level, final ServerPlayer player, final BlockPos scopePos) {
    final UUID playerId = player.getUUID();
    final Session previous = ACTIVE.get(playerId);
    if (previous != null && (!(previous.level == level) || !previous.pos.equals(scopePos))) {
      if (previous.level.getBlockEntity(previous.pos) instanceof ScopeBlockEntity previousScope) {
        previousScope.stopControlling(previous.level, false);
      }
    }
    ACTIVE.put(playerId, new Session(level, scopePos.immutable()));
  }

  public static void clear(final UUID playerId, final ScopeBlockEntity scope) {
    final Session session = ACTIVE.get(playerId);
    if (session != null
        && session.level == scope.getLevel()
        && session.pos.equals(scope.getBlockPos())) {
      ACTIVE.remove(playerId);
    }
  }

  public static boolean isControlling(final Player player) {
    if (!(player.level() instanceof ServerLevel level)) {
      return false;
    }
    final Session session = ACTIVE.get(player.getUUID());
    if (session == null) {
      return false;
    }
    if (session.level != level
        || !(level.getBlockEntity(session.pos) instanceof ScopeBlockEntity scope)
        || !scope.isControlledBy(player.getUUID())) {
      ACTIVE.remove(player.getUUID());
      return false;
    }
    return true;
  }

  public static void onPlayerLoggedOut(final PlayerEvent.PlayerLoggedOutEvent event) {
    releasePlayer(event.getEntity());
  }

  public static void onPlayerRespawn(final PlayerEvent.PlayerRespawnEvent event) {
    releasePlayer(event.getEntity());
  }

  public static void onPlayerChangedDimension(final PlayerEvent.PlayerChangedDimensionEvent event) {
    releasePlayer(event.getEntity());
  }

  private static void releasePlayer(final Player player) {
    if (!(player instanceof ServerPlayer)) {
      return;
    }
    ScopeSneakGuard.clear(player);
    final UUID playerId = player.getUUID();
    final Session session = ACTIVE.remove(playerId);
    if (session != null
        && session.level.getBlockEntity(session.pos) instanceof ScopeBlockEntity scope
        && scope.isControlledBy(playerId)) {
      scope.releaseControlOnLogout(session.level);
    }
  }

  private record Session(ServerLevel level, BlockPos pos) {}
}
