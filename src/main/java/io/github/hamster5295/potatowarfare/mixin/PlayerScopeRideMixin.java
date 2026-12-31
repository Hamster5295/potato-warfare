package io.github.hamster5295.potatowarfare.mixin;

import io.github.hamster5295.potatowarfare.blocks.scope.ScopeClientBridge;
import io.github.hamster5295.potatowarfare.blocks.scope.ScopeSneakGuard;
import io.github.hamster5295.potatowarfare.blocks.scope.server.ScopeControlManager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets Shift leave a Spyglass Scope before it can dismount the player from a seat. */
@Mixin(Player.class)
public abstract class PlayerScopeRideMixin {
  @Inject(method = "wantsToStopRiding", at = @At("HEAD"), cancellable = true)
  private void pw$preferScopeExit(final CallbackInfoReturnable<Boolean> callbackInfo) {
    final Player player = (Player) (Object) this;
    if (ScopeControlManager.isControlling(player)
        || ScopeClientBridge.isUsingScope(player)
        || ScopeSneakGuard.shouldSuppressDismount(player)) {
      callbackInfo.setReturnValue(false);
    }
  }
}
