package io.github.hamster5295.potatowarfare.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.hamster5295.potatowarfare.client.content.blocks.scope.ScopeCameraController;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Picks blocks and entities from the scope eyepiece while the scope is active. */
@Mixin(GameRenderer.class)
public abstract class GameRendererScopeMixin {
  @Inject(method = "pick(F)V", at = @At("HEAD"), cancellable = true)
  private void pw$scopePick(final float partialTicks, final CallbackInfo callbackInfo) {
    if (ScopeCameraController.pick(partialTicks)) {
      callbackInfo.cancel();
    }
  }

  @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
  private void pw$noScopeHurtBob(
      final PoseStack poseStack, final float partialTicks, final CallbackInfo callbackInfo) {
    if (ScopeCameraController.isActive()) {
      callbackInfo.cancel();
    }
  }

  @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
  private void pw$noScopeViewBob(
      final PoseStack poseStack, final float partialTicks, final CallbackInfo callbackInfo) {
    if (ScopeCameraController.isActive()) {
      callbackInfo.cancel();
    }
  }
}
