package io.github.hamster5295.potatowarfare.compat.spore.mixin;

import io.github.hamster5295.potatowarfare.compat.spore.SporeFoodConsumption;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Applies our food effects when an Infection Tendril consumes food from a container. */
@Mixin(targets = "com.Harbinger.Spore.Sentities.Utility.InfectionTendril")
public abstract class InfectionTendrilSporeFoodMixin {
  @Redirect(
      method = "eatTheFood(Lnet/minecraft/world/Container;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;setCount(I)V"))
  private void pw$applyFoodEffects(final ItemStack stack, final int count) {
    if (count == 0 && !stack.isEmpty()) {
      SporeFoodConsumption.applyConsumedEffects((LivingEntity) (Object) this, stack);
    }
    stack.setCount(count);
  }
}
