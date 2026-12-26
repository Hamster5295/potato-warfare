package io.github.hamster5295.potatowarfare.content.items.ammo;

import io.github.hamster5295.potatowarfare.common.ammo.ExplosionHelper;
import io.github.hamster5295.potatowarfare.common.ammo.IgnitionHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Edible ammo item that explodes at the eater's head after being consumed. */
public class ExplosiveFoodItem extends Item {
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
    if (!level.isClientSide
        && livingEntity instanceof Player player
        && level instanceof ServerLevel serverLevel) {
      // A null source keeps the eater inside the explosion's affected entity list.
      ExplosionHelper.explode(
          serverLevel, null, player.getEyePosition(), this.explosionRadius, false);
      IgnitionHelper.igniteRandom(
          serverLevel, player.blockPosition(), this.igniteRadius, this.igniteChance);
      if (this.igniteSelf) {
        player.igniteForSeconds(5.0F);
      }
    }
    return result;
  }
}
