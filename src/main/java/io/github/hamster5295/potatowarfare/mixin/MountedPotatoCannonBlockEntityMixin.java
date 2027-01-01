package io.github.hamster5295.potatowarfare.mixin;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonItem;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import dev.eriksonn.aeronautics.config.AeroConfig;
import dev.eriksonn.aeronautics.content.blocks.mounted_potato_cannon.MountedPotatoCannonBlockEntity;
import dev.eriksonn.aeronautics.content.blocks.mounted_potato_cannon.MountedPotatoCannonInventory;
import dev.eriksonn.aeronautics.mixinterface.PotatoProjectileEntityExtension;
import dev.ryanhcode.sable.sublevel.SubLevel;
import io.github.hamster5295.potatowarfare.integration.create.projectile.PotatoProjectileSpawner;
import io.github.hamster5295.potatowarfare.integration.sable.SableProjectileRaycast;
import io.github.hamster5295.potatowarfare.items.ammo.AmmoBehavior;
import io.github.hamster5295.potatowarfare.items.ammo.AmmoComponents;
import io.github.hamster5295.potatowarfare.items.ammo.server.BurstFireController;
import io.github.hamster5295.potatowarfare.items.cannon.Gunsmith;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MountedPotatoCannonBlockEntity.class)
public abstract class MountedPotatoCannonBlockEntityMixin {
  @Shadow private int initialAmmoReloadTicks;
  @Shadow private int barrelTimer;
  @Shadow private float recoilMagnitude;
  @Shadow private boolean blocked;
  @Shadow private double blockedLength;

  @Redirect(
      method = "resetAndUpdate",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lcom/simibubi/create/api/equipment/potatoCannon/PotatoCannonProjectileType;reloadTicks()I"))
  private int pw$reload(PotatoCannonProjectileType type) {
    return Gunsmith.mounted((MountedPotatoCannonBlockEntity) (Object) this)
        .reload(type.reloadTicks(), true);
  }

  @Unique @Nullable private ItemStack pw$burstAmmoStack;
  @Unique @Nullable private PotatoCannonProjectileType pw$burstType;

  @Shadow
  private void resetToCharging() {
    throw new AssertionError();
  }

  @Redirect(
      method = "tick",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Ldev/eriksonn/aeronautics/content/blocks/mounted_potato_cannon/MountedPotatoCannonInventory;getAmmo()Lcom/simibubi/create/content/equipment/potatoCannon/PotatoCannonItem$Ammo;"))
  private PotatoCannonItem.Ammo pw$captureAmmo(final MountedPotatoCannonInventory inventory) {
    final PotatoCannonItem.Ammo ammo = inventory.getAmmo();
    if (ammo != null) {
      this.pw$burstAmmoStack = ammo.stack().copyWithCount(1);
      this.pw$burstType =
          Gunsmith.tune(
              ammo.type(), Gunsmith.mounted((MountedPotatoCannonBlockEntity) (Object) this), true);
      return new PotatoCannonItem.Ammo(ammo.stack(), this.pw$burstType);
    } else {
      this.pw$burstAmmoStack = null;
      this.pw$burstType = null;
    }
    return ammo;
  }

  @Redirect(
      method = "tick",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Ldev/eriksonn/aeronautics/content/blocks/mounted_potato_cannon/MountedPotatoCannonBlockEntity;resetToCharging()V"))
  private void pw$onResetToCharging(final MountedPotatoCannonBlockEntity instance) {
    final ItemStack ammoStack = this.pw$burstAmmoStack;
    final PotatoCannonProjectileType type = this.pw$burstType;
    this.pw$burstAmmoStack = null;
    this.pw$burstType = null;

    final AmmoBehavior behavior =
        ammoStack != null ? AmmoComponents.behavior(ammoStack) : AmmoBehavior.DEFAULT;
    if (ammoStack == null
        || type == null
        || !behavior.hasBurst()
        || !(instance.getLevel() instanceof ServerLevel serverLevel)) {
      this.resetToCharging();
      return;
    }

    this.resetToCharging();
    this.initialAmmoReloadTicks = -1;
    final ItemStack snapshot = ammoStack.copyWithCount(1);
    final int remaining = behavior.burstCount() - 1;
    final int[] left = {remaining};
    BurstFireController.schedule(
        serverLevel,
        behavior.burstInterval(),
        remaining,
        behavior.burstInterval(),
        () -> {
          if (instance.isRemoved()) {
            return false;
          }
          if (!(instance.getLevel() instanceof ServerLevel currentLevel)
              || currentLevel != serverLevel) {
            return false;
          }
          if (currentLevel.getBlockEntity(instance.getBlockPos()) != instance) {
            return false;
          }
          this.pw$fireMountedVolley(instance, serverLevel, snapshot, type, behavior);
          left[0]--;
          if (left[0] <= 0) {
            instance.resetAndUpdate();
            instance.sendData();
          }
          return true;
        });
  }

  @Unique
  private void pw$fireMountedVolley(
      final MountedPotatoCannonBlockEntity cannon,
      final ServerLevel level,
      final ItemStack ammoStack,
      final PotatoCannonProjectileType type,
      final AmmoBehavior behavior) {
    Vec3 barrelPos = cannon.getBarrelPos();
    final BlockState front =
        level.getBlockState(
            cannon
                .getBlockPos()
                .relative(cannon.getBlockState().getValue(DirectionalKineticBlock.FACING)));
    if (this.blocked && Blocks.MANGROVE_TRAPDOOR == front.getBlock()) {
      barrelPos =
          new Vec3(
                  cannon.getBlockPos().getX() + 0.5,
                  cannon.getBlockPos().getY() + 0.5,
                  cannon.getBlockPos().getZ() + 0.5)
              .add(cannon.getAimingVector().scale(this.blockedLength / 1.725F));
    }
    final Vec3 motion = cannon.getAimingVector().scale((double) type.velocityMultiplier() * 2.0);
    final SubLevel sourceBody = SableProjectileRaycast.sourceBody(level, cannon);
    PotatoProjectileSpawner.spawnVolley(
        level,
        null,
        barrelPos,
        motion,
        ammoStack,
        null,
        type,
        false,
        sourceBody,
        behavior,
        projectile -> {
          if (projectile instanceof PotatoProjectileEntityExtension extension) {
            extension.aeronautics$setDamageMultiplier(2);
            extension.aeronautics$setIsFromMountedPotatoCannon(true);
          }
        });
    this.recoilMagnitude =
        ((float) type.split() / 2.0F)
            * AeroConfig.server().physics.mountedPotatoCannonMagnitude.getF();
    AllSoundEvents.FWOOMP.playOnServer(
        level, cannon.getBlockPos(), 1, type.soundPitch() + level.random.nextFloat() * 0.2F);
    this.barrelTimer = 0;
    cannon.sendData();
  }
}
