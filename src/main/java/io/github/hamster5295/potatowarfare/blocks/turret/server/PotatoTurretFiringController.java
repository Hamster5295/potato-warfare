package io.github.hamster5295.potatowarfare.blocks.turret.server;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import dev.ryanhcode.sable.sublevel.SubLevel;
import io.github.hamster5295.potatowarfare.aiming.AimOrientation;
import io.github.hamster5295.potatowarfare.blocks.turret.PotatoTurretFiringAnimation;
import io.github.hamster5295.potatowarfare.integration.create.projectile.ExplosiveProjectileAction;
import io.github.hamster5295.potatowarfare.integration.create.projectile.PotatoProjectileSpawner;
import io.github.hamster5295.potatowarfare.integration.sable.SableProjectileRaycast;
import io.github.hamster5295.potatowarfare.items.ammo.AmmoBehavior;
import io.github.hamster5295.potatowarfare.items.ammo.AmmoComponents;
import io.github.hamster5295.potatowarfare.items.cannon.Gunsmith;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Handles ammo charging, bursts, firing safety and firing animation state for a turret. */
final class PotatoTurretFiringController {
  private static final double SELF_HIT_CHECK_RANGE = 128.0;
  private static final int SHOT_SAFETY_RETRY_TICKS = 5;

  private final PotatoTurretBlockEntity turret;
  private float chargeTimer;
  private int burstShotsRemaining;
  private int burstShotTimer;
  private ItemStack burstAmmo = ItemStack.EMPTY;
  @Nullable private PotatoCannonProjectileType cachedProjectileType;
  private int firingAnimationTicks = PotatoTurretFiringAnimation.MAX_TICKS;
  private float previousCannonCogAngle;
  private float cannonCogAngle;
  private float cannonCogAnimationSpeed;
  private int shotSafetyCooldown;

  PotatoTurretFiringController(final PotatoTurretBlockEntity turret) {
    this.turret = turret;
  }

  void initialize() {
    this.updateCachedType();
  }

  void tickServerAnimation() {
    if (this.firingAnimationTicks < PotatoTurretFiringAnimation.MAX_TICKS) {
      this.firingAnimationTicks++;
    }
  }

  void tickClientAnimation(final float speed) {
    if (this.firingAnimationTicks < PotatoTurretFiringAnimation.MAX_TICKS) {
      this.firingAnimationTicks++;
    }

    this.previousCannonCogAngle = this.cannonCogAngle;
    float targetSpeed = (float) ((1.0 - Math.exp(-Math.abs(speed) / 32.0)) * 32.0 * 0.3);
    if (this.firingAnimationTicks > 0 && this.firingAnimationTicks <= 3) {
      targetSpeed = Math.max(targetSpeed, 75.0F * this.firingAnimationTicks);
    }
    this.cannonCogAnimationSpeed += (targetSpeed - this.cannonCogAnimationSpeed) * 0.3F;
    this.cannonCogAngle += this.cannonCogAnimationSpeed;
    if (this.cannonCogAngle > 360.0F) {
      this.cannonCogAngle -= 360.0F;
      this.previousCannonCogAngle -= 360.0F;
    }
  }

  void onInventoryChanged() {
    this.updateCachedType();
    this.chargeTimer = 0.0F;
    this.clearBurst();
  }

  float getBarrelDistance(final float partialTicks) {
    return PotatoTurretFiringAnimation.barrelDistance(this.firingAnimationTicks - 1 + partialTicks);
  }

  float getBellowDistance(final float partialTicks) {
    return PotatoTurretFiringAnimation.bellowDistance(this.firingAnimationTicks - 1 + partialTicks);
  }

  float getCannonCogAngle(final float partialTicks) {
    return Mth.lerp(partialTicks, this.previousCannonCogAngle, this.cannonCogAngle);
  }

  void write(
      final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
    tag.putInt("FiringAnimationTicks", this.firingAnimationTicks);
    if (clientPacket) {
      return;
    }
    tag.putFloat("ChargeTimer", this.chargeTimer);
    tag.putInt("BurstShotsRemaining", this.burstShotsRemaining);
    tag.putInt("BurstShotTimer", this.burstShotTimer);
    if (!this.burstAmmo.isEmpty()) {
      tag.put("BurstAmmo", this.burstAmmo.saveOptional(registries));
    }
  }

  void read(
      final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
    if (tag.contains("FiringAnimationTicks")) {
      this.firingAnimationTicks = tag.getInt("FiringAnimationTicks");
    } else {
      this.firingAnimationTicks = PotatoTurretFiringAnimation.MAX_TICKS;
    }
    if (clientPacket) {
      return;
    }
    this.updateCachedType();
    this.chargeTimer = tag.getFloat("ChargeTimer");
    this.burstShotsRemaining = tag.getInt("BurstShotsRemaining");
    this.burstShotTimer = tag.getInt("BurstShotTimer");
    this.burstAmmo =
        tag.contains("BurstAmmo", Tag.TAG_COMPOUND)
            ? ItemStack.parseOptional(registries, tag.getCompound("BurstAmmo"))
            : ItemStack.EMPTY;
  }

  void tickFiring(final ServerLevel serverLevel) {
    if (this.burstShotsRemaining > 0) {
      if (--this.burstShotTimer <= 0) {
        this.fireBurstShot(serverLevel);
      }
      return;
    }
    if (this.shotSafetyCooldown > 0) {
      this.shotSafetyCooldown--;
      return;
    }
    final boolean powered = serverLevel.hasNeighborSignal(this.turret.getBlockPos());
    if (!powered
        || Math.abs(this.turret.getSpeed()) <= 0.0F
        || !this.turret.getInventory().hasAmmo()
        || this.cachedProjectileType == null) {
      this.chargeTimer = 0.0F;
      return;
    }

    final float reloadTicks =
        Gunsmith.mounted(turret).reload(this.cachedProjectileType.reloadTicks(), true);
    this.chargeTimer += Math.abs(this.turret.getSpeed()) / (64.0F * reloadTicks);
    if (this.chargeTimer >= 1.0F) {
      this.chargeTimer = 0.0F;
      this.fireAmmoCycle(serverLevel);
    }
  }

  private void fireAmmoCycle(final ServerLevel serverLevel) {
    final PotatoCannonProjectileType type = this.cachedProjectileType;
    if (type == null) {
      return;
    }
    if (this.isExplosiveShotBlocked(serverLevel, type)) {
      this.deferBlockedShot();
      return;
    }
    final ItemStack shot =
        this.turret.getInventory().extractItem(PotatoTurretInventory.AMMO_SLOT, 1, false);
    if (shot.isEmpty()) {
      return;
    }
    final AmmoBehavior behavior = AmmoComponents.behavior(shot);
    this.fireVolley(serverLevel, shot, type, behavior);
    if (behavior.burstCount() > 1) {
      this.burstAmmo = shot.copyWithCount(1);
      this.burstShotsRemaining = behavior.burstCount() - 1;
      this.burstShotTimer = Math.max(1, behavior.burstInterval());
    }
  }

  private void fireBurstShot(final ServerLevel serverLevel) {
    if (this.burstAmmo.isEmpty()) {
      this.clearBurst();
      return;
    }
    final PotatoCannonProjectileType type = this.resolveProjectileType(this.burstAmmo);
    if (type == null) {
      this.clearBurst();
      return;
    }
    final AmmoBehavior behavior = AmmoComponents.behavior(this.burstAmmo);
    if (this.isExplosiveShotBlocked(serverLevel, type)) {
      this.clearBurst();
      this.deferBlockedShot();
      return;
    }
    this.fireVolley(serverLevel, this.burstAmmo, type, behavior);
    this.burstShotsRemaining--;
    if (this.burstShotsRemaining <= 0) {
      this.clearBurst();
    } else {
      this.burstShotTimer = Math.max(1, behavior.burstInterval());
    }
  }

  private void clearBurst() {
    this.burstShotsRemaining = 0;
    this.burstShotTimer = 0;
    this.burstAmmo = ItemStack.EMPTY;
  }

  private void deferBlockedShot() {
    this.chargeTimer = 1.0F;
    this.shotSafetyCooldown = SHOT_SAFETY_RETRY_TICKS;
  }

  private boolean isExplosiveShotBlocked(
      final ServerLevel level, final PotatoCannonProjectileType type) {
    if (!isExplosive(type)) {
      return false;
    }
    final SubLevel sourceBody = SableProjectileRaycast.sourceBody(level, this.turret);
    if (sourceBody == null) {
      return false;
    }
    final AimOrientation orientation = this.turret.getOrientation();
    final Vec3 localMuzzle =
        this.turret.getMuzzlePosition(
            orientation,
            this.turret.getRenderHorizontal(1.0F),
            this.turret.getRenderVertical(1.0F));
    final Vec3 localAim = orientation.localToWorld(this.turret.getAimVector());
    return SableProjectileRaycast.intersectsSourceBody(
        level, sourceBody, localMuzzle, localAim, SELF_HIT_CHECK_RANGE);
  }

  private static boolean isExplosive(final PotatoCannonProjectileType type) {
    return type.onBlockHit()
            .filter(action -> action instanceof ExplosiveProjectileAction)
            .isPresent()
        || type.onEntityHit()
            .filter(action -> action instanceof ExplosiveProjectileAction)
            .isPresent();
  }

  private void fireVolley(
      final ServerLevel level,
      final ItemStack ammoStack,
      final PotatoCannonProjectileType baseType,
      final AmmoBehavior behavior) {
    final PotatoCannonProjectileType type = Gunsmith.tune(baseType, Gunsmith.mounted(turret), true);
    final AimOrientation orientation = this.turret.getOrientation();
    final float yaw = this.turret.getRenderHorizontal(1.0F);
    final float pitch = this.turret.getRenderVertical(1.0F);
    final Vec3 aimVector = orientation.localToWorld(this.turret.getAimVector());
    final Vec3 barrelPos = this.turret.getMuzzlePosition(orientation, yaw, pitch);
    final Vec3 motion = aimVector.scale((double) type.velocityMultiplier() * 2.0);
    final Entity owner = this.turret.resolveControllingPlayer();
    final SubLevel sourceBody = SableProjectileRaycast.sourceBody(level, this.turret);
    PotatoProjectileSpawner.spawnVolley(
        level,
        owner,
        barrelPos,
        motion,
        ammoStack.copyWithCount(1),
        null,
        type,
        false,
        sourceBody,
        behavior,
        null);
    this.firingAnimationTicks = 0;
    this.turret.sync();
    AllSoundEvents.FWOOMP.playOnServer(
        level,
        this.turret.getBlockPos(),
        1.0F,
        type.soundPitch() + level.random.nextFloat() * 0.2F);
  }

  private void updateCachedType() {
    this.cachedProjectileType =
        this.resolveProjectileType(this.turret.getInventory().getAmmoStack());
  }

  @Nullable
  private PotatoCannonProjectileType resolveProjectileType(final ItemStack stack) {
    final Level level = this.turret.getLevel();
    if (stack.isEmpty() || level == null) {
      return null;
    }
    return PotatoCannonProjectileType.getTypeForItem(level.registryAccess(), stack.getItem())
        .map(Holder.Reference::value)
        .orElse(null);
  }
}
