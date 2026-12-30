package io.github.hamster5295.potatowarfare.compat.spore.mixin;

import io.github.hamster5295.potatowarfare.compat.spore.SporeFoodConsumption;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Applies our food effects when a Worker eats food from its inventory. */
@Mixin(targets = "com.Harbinger.Spore.Sentities.Fungoid.Worker")
public abstract class WorkerSporeFoodMixin {
  @Redirect(
      method = "eatFood()V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
  private void pw$applyFoodEffects(final ItemStack stack, final int amount) {
    if (amount > 0) {
      SporeFoodConsumption.applyConsumedEffects((LivingEntity) (Object) this, stack);
    }
    stack.shrink(amount);
  }
}
