package io.github.hamster5295.potatowarfare.mixin;

import com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity;
import io.github.hamster5295.potatowarfare.integration.create.projectile.AmmoProjectileAccess;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PotatoProjectileEntity.class)
public abstract class PotatoProjectileEntityMixin implements AmmoProjectileAccess {
  @Shadow protected float recoveryChance;
  @Unique private int pw$longRangeAge;

  @Override
  public void pw$setRecoveryChance(final float chance) {
    this.recoveryChance = chance;
  }

  @Override
  public int pw$getLongRangeAge() {
    return this.pw$longRangeAge;
  }

  @Override
  public void pw$setLongRangeAge(final int age) {
    this.pw$longRangeAge = Math.max(0, age);
  }

  @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
  private void pw$readLongRangeAge(final CompoundTag tag, final CallbackInfo callbackInfo) {
    this.pw$longRangeAge = Math.max(0, tag.getInt("PotatoWarfareLongRangeAge"));
  }

  @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
  private void pw$writeLongRangeAge(final CompoundTag tag, final CallbackInfo callbackInfo) {
    tag.putInt("PotatoWarfareLongRangeAge", this.pw$longRangeAge);
  }
}
