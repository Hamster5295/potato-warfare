package io.github.hamster5295.farmingwarfare.content.items.ammo;

import io.github.hamster5295.farmingwarfare.common.ammo.ExplosionHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Edible ammo item that explodes at the eater's head after being consumed. */
public class ExplosiveFoodItem extends Item {
  private final float explosionRadius;

  public ExplosiveFoodItem(final Properties properties, final float explosionRadius) {
    super(properties);
    this.explosionRadius = explosionRadius;
  }

  @Override
  public ItemStack finishUsingItem(
      final ItemStack stack, final Level level, final LivingEntity livingEntity) {
    final ItemStack result = super.finishUsingItem(stack, level, livingEntity);
    if (!level.isClientSide
        && livingEntity instanceof Player player
        && level instanceof ServerLevel serverLevel) {
      ExplosionHelper.explode(
          serverLevel, player, player.getEyePosition(), this.explosionRadius, false);
    }
    return result;
  }
}
