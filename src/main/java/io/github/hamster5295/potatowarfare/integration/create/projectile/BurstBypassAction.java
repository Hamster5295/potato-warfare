package io.github.hamster5295.potatowarfare.integration.create.projectile;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileEntityHitAction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;

/** Clears vanilla hurt cooldown before a burst projectile deals damage. */
public record BurstBypassAction() implements PotatoProjectileEntityHitAction {
  public static final MapCodec<BurstBypassAction> CODEC = MapCodec.unit(BurstBypassAction::new);

  @Override
  public boolean execute(final ItemStack projectile, final EntityHitResult ray, final Type type) {
    if (type == Type.PRE_HIT && ray.getEntity() instanceof LivingEntity living) {
      living.invulnerableTime = 0;
    }
    return false;
  }

  @Override
  public MapCodec<? extends PotatoProjectileEntityHitAction> codec() {
    return CODEC;
  }
}
