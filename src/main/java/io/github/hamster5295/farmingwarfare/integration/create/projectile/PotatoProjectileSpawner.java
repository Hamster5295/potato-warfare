package io.github.hamster5295.farmingwarfare.integration.create.projectile;

import com.simibubi.create.AllEntityTypes;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity;
import dev.ryanhcode.sable.sublevel.SubLevel;
import io.github.hamster5295.farmingwarfare.content.items.ammo.AmmoBehavior;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Spawns one normal Create potato-cannon volley (including Create's split logic). */
public final class PotatoProjectileSpawner {
  private PotatoProjectileSpawner() {}

  public static void spawnVolley(
      final ServerLevel level,
      @Nullable final Entity owner,
      final Vec3 barrelPos,
      final Vec3 motion,
      final ItemStack ammoStack,
      @Nullable final ItemStack cannonStack,
      final PotatoCannonProjectileType type,
      final boolean allowRecovery,
      @Nullable final SubLevel sourceBody,
      final AmmoBehavior behavior,
      @Nullable final Consumer<PotatoProjectileEntity> customizer) {
    final int split = Math.max(1, type.split());
    final Vec3 sprayBase =
        VecHelper.rotate(new Vec3(0, 0.1, 0), 360 * level.random.nextFloat(), Direction.Axis.Z);
    final float sprayChange = 360.0F / split;
    final ItemStack projectileAmmo = ammoStack.copyWithCount(1);

    for (int i = 0; i < split; i++) {
      final PotatoProjectileEntity projectile = AllEntityTypes.POTATO_PROJECTILE.create(level);
      if (projectile == null) {
        continue;
      }
      projectile.setItem(projectileAmmo.copy());
      if (cannonStack != null) {
        projectile.setEnchantmentEffectsFromCannon(cannonStack);
      }

      Vec3 splitMotion = motion;
      if (split > 1) {
        final float imperfection = 40 * (level.random.nextFloat() - 0.5F);
        final Vec3 sprayOffset =
            VecHelper.rotate(sprayBase, i * sprayChange + imperfection, Direction.Axis.Z);
        splitMotion = motion.add(VecHelper.lookAt(sprayOffset, motion));
      }

      if (!allowRecovery || i != 0) {
        ((AmmoProjectileAccess) projectile).fw$setRecoveryChance(0.0F);
      }
      if (behavior.tracking() || type.gravityMultiplier() == 0.0F) {
        projectile.accelerationPower = 0.0;
      }

      projectile.setPos(barrelPos.x, barrelPos.y, barrelPos.z);
      projectile.setDeltaMovement(splitMotion);
      if (owner != null) {
        projectile.setOwner(owner);
      }
      if (customizer != null) {
        customizer.accept(projectile);
      }

      level.addFreshEntity(projectile);
      TrackingProjectileHandler.initialize(level, projectile, sourceBody, behavior);
    }
  }
}
