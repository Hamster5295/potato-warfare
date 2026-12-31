package io.github.hamster5295.potatowarfare.content.blocks.scope;

import io.github.hamster5295.potatowarfare.network.ScopeControlPayload;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

/** Dist-safe bridge from common scope code to the client-side scope implementation. */
public final class ScopeClientBridge {
  public record Handlers(
      Consumer<BlockPos> markUse,
      BooleanSupplier active,
      Predicate<Player> usingScope,
      Consumer<ScopeControlPayload> controlPayload) {}

  private static final Handlers NO_OP =
      new Handlers(pos -> {}, () -> false, player -> false, payload -> {});

  private static Handlers handlers = NO_OP;

  private ScopeClientBridge() {}

  public static void install(final Handlers installedHandlers) {
    handlers = installedHandlers;
  }

  public static void markScopeUse(final BlockPos pos) {
    handlers.markUse().accept(pos);
  }

  public static boolean isClientScopeActive() {
    return handlers.active().getAsBoolean();
  }

  public static boolean isUsingScope(final Player player) {
    return handlers.usingScope().test(player);
  }

  public static void handleControlPayload(final ScopeControlPayload payload) {
    handlers.controlPayload().accept(payload);
  }
}
