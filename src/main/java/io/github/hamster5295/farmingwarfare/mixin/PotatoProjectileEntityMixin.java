package io.github.hamster5295.farmingwarfare.mixin;

import com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity;
import io.github.hamster5295.farmingwarfare.integration.create.projectile.AmmoProjectileAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(PotatoProjectileEntity.class)
public abstract class PotatoProjectileEntityMixin implements AmmoProjectileAccess {
  @Shadow protected float recoveryChance;

  @Override
  public void fw$setRecoveryChance(final float chance) {
    this.recoveryChance = chance;
  }
}
