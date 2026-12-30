package io.github.hamster5295.potatowarfare.mixin;

import io.github.hamster5295.potatowarfare.client.content.blocks.scope.ScopeCameraController;
import io.github.hamster5295.potatowarfare.client.content.blocks.scope.ScopeCameraController.ScopePose;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.ClientHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Anchors the camera to the active Spyglass Scope for all first/third person modes. */
@Mixin(Camera.class)
public abstract class CameraScopeMixin {
  @Shadow private float yRot;
  @Shadow private float xRot;
  @Shadow private float roll;

  @Shadow
  protected abstract void setRotation(float yRot, float xRot, float roll);

  @Shadow
  protected abstract void setPosition(Vec3 pos);

  @Shadow
  protected abstract void move(float zoom, float dy, float dx);

  @Shadow
  private float getMaxZoom(final float maxZoom) {
    throw new AssertionError();
  }

  @Inject(method = "setup", at = @At("TAIL"))
  private void pw$scopeCamera(
      final BlockGetter level,
      final Entity entity,
      final boolean detached,
      final boolean thirdPersonReverse,
      final float partialTick,
      final CallbackInfo callbackInfo) {
    final ScopePose pose = ScopeCameraController.activePose(partialTick);
    if (pose == null) {
      return;
    }
    this.setRotation(pose.yaw(), pose.pitch(), 0.0F);
    this.setPosition(pose.eyePosition());
    if (detached) {
      if (thirdPersonReverse) {
        this.setRotation(this.yRot + 180.0F, -this.xRot, -this.roll);
      }
      final float scale = entity instanceof LivingEntity living ? living.getScale() : 1.0F;
      this.move(
          -this.getMaxZoom(
              ClientHooks.getDetachedCameraDistance(
                      (Camera) (Object) this, thirdPersonReverse, scale, 4.0F)
                  * scale),
          0.0F,
          0.0F);
    }
  }
}
