package io.github.hamster5295.potatowarfare.content.items;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** An item that applies custom effects when consumed by a living entity. */
public interface ConsumableEffectItem {
  /** Applies this item's consumption effects to the given eater. */
  void applyConsumptionEffects(Level level, LivingEntity livingEntity);
}
