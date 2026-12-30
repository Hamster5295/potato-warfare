package io.github.hamster5295.potatowarfare.compat.spore.mixin;

import io.github.hamster5295.potatowarfare.compat.spore.SporeBlockProtection;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prevents Spore from spawning a falling block for a protected block. This covers the
 * fall-then-remove paths used by several Spore calamities and the falling-block conversions in
 * {@code FoliageSpread}.
 */
@Mixin(FallingBlockEntity.class)
public abstract class FallingBlockEntitySporeProtectionMixin {
  @Inject(
      method =
          "fall(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/entity/item/FallingBlockEntity;",
      at = @At("HEAD"),
      cancellable = true)
  private static void pw$protectFromSporeFall(
      final Level level,
      final BlockPos pos,
      final BlockState state,
      final CallbackInfoReturnable<FallingBlockEntity> cir) {
    if (SporeBlockProtection.protectFall(level, pos)) {
      cir.setReturnValue(null);
    }
  }
}
