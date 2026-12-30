package io.github.hamster5295.potatowarfare.mixin;

import io.github.hamster5295.potatowarfare.client.content.blocks.scope.ScopeCameraController;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Shows the vanilla spyglass overlay while using a Spyglass Scope. */
@Mixin(Gui.class)
public abstract class GuiScopeMixin {
  @Redirect(
      method = "renderCameraOverlays",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isScoping()Z"))
  private boolean pw$scopeScoping(final LocalPlayer player) {
    return player.isScoping() || ScopeCameraController.isActive();
  }
}
