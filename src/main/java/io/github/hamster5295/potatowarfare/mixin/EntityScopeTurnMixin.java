package io.github.hamster5295.potatowarfare.mixin;

import io.github.hamster5295.potatowarfare.client.content.blocks.scope.ScopeCameraController;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Routes local player mouse look into the active Spyglass Scope instead of free rotation. */
@Mixin(Entity.class)
public abstract class EntityScopeTurnMixin {
  @Inject(method = "turn(DD)V", at = @At("HEAD"), cancellable = true)
  private void pw$scopeTurn(final double yRot, final double xRot, final CallbackInfo callbackInfo) {
    if ((Object) this instanceof LocalPlayer player
        && ScopeCameraController.handlePlayerTurn(player, yRot, xRot)) {
      callbackInfo.cancel();
    }
  }
}
