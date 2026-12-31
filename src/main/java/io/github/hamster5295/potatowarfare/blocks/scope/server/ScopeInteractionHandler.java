package io.github.hamster5295.potatowarfare.blocks.scope.server;

import io.github.hamster5295.potatowarfare.blocks.scope.ScopeClientBridge;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Blocks world editing and interaction while a player is using a Spyglass Scope. */
public final class ScopeInteractionHandler {
  private ScopeInteractionHandler() {}

  public static void onLeftClickBlock(final PlayerInteractEvent.LeftClickBlock event) {
    if (isUsingScope(event.getEntity())) {
      event.setCanceled(true);
    }
  }

  public static void onRightClickBlock(final PlayerInteractEvent.RightClickBlock event) {
    if (isUsingScope(event.getEntity())) {
      event.setCanceled(true);
    }
  }

  public static void onRightClickItem(final PlayerInteractEvent.RightClickItem event) {
    if (isUsingScope(event.getEntity())) {
      event.setCanceled(true);
    }
  }

  public static void onEntityInteract(final PlayerInteractEvent.EntityInteract event) {
    if (isUsingScope(event.getEntity())) {
      event.setCanceled(true);
    }
  }

  public static void onEntityInteractSpecific(
      final PlayerInteractEvent.EntityInteractSpecific event) {
    if (isUsingScope(event.getEntity())) {
      event.setCanceled(true);
    }
  }

  public static void onBlockBreak(final BlockEvent.BreakEvent event) {
    if (isUsingScope(event.getPlayer())) {
      event.setCanceled(true);
    }
  }

  public static void onBlockPlace(final BlockEvent.EntityPlaceEvent event) {
    if (event.getEntity() instanceof Player player && isUsingScope(player)) {
      event.setCanceled(true);
    }
  }

  public static void onBlockMultiPlace(final BlockEvent.EntityMultiPlaceEvent event) {
    onBlockPlace(event);
  }

  private static boolean isUsingScope(final Player player) {
    if (player instanceof ServerPlayer) {
      return ScopeControlManager.isControlling(player);
    }
    return ScopeClientBridge.isClientScopeActive();
  }
}
