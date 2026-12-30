package io.github.hamster5295.potatowarfare.compat.spore;

import io.github.hamster5295.potatowarfare.content.items.ConsumableEffectItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Applies our food effects when Spore mobs consume food through their custom container-eating logic
 * instead of calling {@code Item.finishUsingItem}.
 */
public final class SporeFoodConsumption {
  private SporeFoodConsumption() {}

  public static void applyConsumedEffects(final LivingEntity eater, final ItemStack stack) {
    if (stack.isEmpty() || !(stack.getItem() instanceof ConsumableEffectItem effectItem)) {
      return;
    }
    effectItem.applyConsumptionEffects(eater.level(), eater);
  }
}
