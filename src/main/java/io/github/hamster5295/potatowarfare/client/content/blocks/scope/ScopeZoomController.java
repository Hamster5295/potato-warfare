package io.github.hamster5295.potatowarfare.client.content.blocks.scope;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Applies scroll zoom, FOV scaling and zoom sounds for the Spyglass Scope. */
final class ScopeZoomController {
  private ScopeZoomController() {}

  static void onMouseScroll(
      final ScopeCameraSession session, final InputEvent.MouseScrollingEvent event) {
    if (session.activePos == null) {
      return;
    }
    event.setCanceled(true);
    final double nextZoom = ScopeZoom.applyScroll(session.zoom, event.getScrollDeltaY());
    if (nextZoom == session.zoom) {
      return;
    }
    final boolean zoomedIn = nextZoom > session.zoom;
    session.zoom = nextZoom;
    final LocalPlayer player = Minecraft.getInstance().player;
    if (player != null) {
      player.playSound(
          zoomedIn ? SoundEvents.SPYGLASS_USE : SoundEvents.SPYGLASS_STOP_USING, 1.0F, 1.0F);
    }
  }

  static void onComputeFov(final ScopeCameraSession session, final ViewportEvent.ComputeFov event) {
    if (session.activePos != null) {
      event.setFOV(event.getFOV() / session.zoom);
    }
  }
}
