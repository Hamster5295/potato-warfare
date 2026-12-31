package io.github.hamster5295.potatowarfare.content.blocks.scope;

import io.github.hamster5295.potatowarfare.network.ScopeControlPayload;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

/** Dist-safe bridge from common block/event code to the client camera controller. */
public final class ScopeClientHooks {
  private static Consumer<BlockPos> markUseHandler = pos -> {};
  private static BooleanSupplier activeSupplier = () -> false;
  private static Predicate<Player> usingScopePredicate = player -> false;
  private static Consumer<ScopeControlPayload> controlPayloadHandler = payload -> {};

  private ScopeClientHooks() {}

  public static void setMarkUseHandler(final Consumer<BlockPos> handler) {
    markUseHandler = handler;
  }

  public static void setActiveSupplier(final BooleanSupplier supplier) {
    activeSupplier = supplier;
  }

  public static void setUsingScopePredicate(final Predicate<Player> predicate) {
    usingScopePredicate = predicate;
  }

  public static boolean isUsingScope(final Player player) {
    return usingScopePredicate.test(player);
  }

  public static void setControlPayloadHandler(final Consumer<ScopeControlPayload> handler) {
    controlPayloadHandler = handler;
  }

  public static void handleControlPayload(final ScopeControlPayload payload) {
    controlPayloadHandler.accept(payload);
  }

  public static void markScopeUse(final BlockPos pos) {
    markUseHandler.accept(pos);
  }

  public static boolean isClientScopeActive() {
    return activeSupplier.getAsBoolean();
  }
}
