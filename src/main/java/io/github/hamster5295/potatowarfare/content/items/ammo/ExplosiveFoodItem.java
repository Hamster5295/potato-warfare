package io.github.hamster5295.potatowarfare.content.items.ammo;

import io.github.hamster5295.potatowarfare.common.ammo.ExplosionHelper;
import io.github.hamster5295.potatowarfare.common.ammo.IgnitionHelper;
import io.github.hamster5295.potatowarfare.content.items.ConsumableEffectItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Edible ammo item that explodes at the eater's head after being consumed. */
public class ExplosiveFoodItem extends Item implements ConsumableEffectItem {
  private final float explosionRadius;
  private final int igniteRadius;
  private final float igniteChance;
  private final boolean igniteSelf;

  public ExplosiveFoodItem(final Properties properties, final float explosionRadius) {
    this(properties, explosionRadius, 0, 0.0F, false);
  }

  public ExplosiveFoodItem(
      final Properties properties,
      final float explosionRadius,
      final int igniteRadius,
      final float igniteChance,
      final boolean igniteSelf) {
    super(properties);
    this.explosionRadius = explosionRadius;
    this.igniteRadius = igniteRadius;
    this.igniteChance = igniteChance;
    this.igniteSelf = igniteSelf;
  }

  @Override
  public ItemStack finishUsingItem(
      final ItemStack stack, final Level level, final LivingEntity livingEntity) {
    final ItemStack result = super.finishUsingItem(stack, level, livingEntity);
    this.applyConsumptionEffects(level, livingEntity);
    return result;
  }

  @Override
  public void applyConsumptionEffects(final Level level, final LivingEntity livingEntity) {
    if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
      return;
    }
    // A null source keeps the eater inside the explosion's affected entity list.
    ExplosionHelper.explode(
        serverLevel, null, livingEntity.getEyePosition(), this.explosionRadius, false);
    IgnitionHelper.igniteRandom(
        serverLevel, livingEntity.blockPosition(), this.igniteRadius, this.igniteChance);
    if (this.igniteSelf) {
      livingEntity.igniteForSeconds(5.0F);
    }
  }
}
