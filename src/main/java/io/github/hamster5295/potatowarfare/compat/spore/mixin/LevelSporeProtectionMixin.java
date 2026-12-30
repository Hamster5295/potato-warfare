package io.github.hamster5295.potatowarfare.compat.spore.mixin;

import io.github.hamster5295.potatowarfare.compat.spore.SporeBlockProtection;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Intercepts Spore's direct block destruction and replacement calls at the {@link Level} entry
 * points. The mixin config is only enabled when Spore is loaded.
 */
@Mixin(Level.class)
public abstract class LevelSporeProtectionMixin {
  @Inject(
      method =
          "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
      at = @At("HEAD"),
      cancellable = true)
  private void pw$protectFromSporeSetBlock(
      final BlockPos pos,
      final BlockState newState,
      final int flags,
      final int recursionLeft,
      final CallbackInfoReturnable<Boolean> cir) {
    if (SporeBlockProtection.protectSetBlock((Level) (Object) this, pos, newState)) {
      cir.setReturnValue(false);
    }
  }

  @Inject(
      method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z",
      at = @At("HEAD"),
      cancellable = true)
  private void pw$protectFromSporeDestroyBlock(
      final BlockPos pos,
      final boolean dropBlock,
      @Nullable final Entity entity,
      final int recursionLeft,
      final CallbackInfoReturnable<Boolean> cir) {
    if (SporeBlockProtection.protectDestroyBlock((Level) (Object) this, pos)) {
      cir.setReturnValue(false);
    }
  }
}
