package io.github.hamster5295.potatowarfare.content.blocks.turret;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;
import io.github.hamster5295.potatowarfare.api.AimDirectionProvider;
import io.github.hamster5295.potatowarfare.common.aiming.AimController;
import io.github.hamster5295.potatowarfare.common.aiming.AimDirectionMath;
import io.github.hamster5295.potatowarfare.common.aiming.AimDirectionResolver;
import io.github.hamster5295.potatowarfare.common.aiming.AimInitialFacing;
import io.github.hamster5295.potatowarfare.common.aiming.AimLimits;
import io.github.hamster5295.potatowarfare.common.aiming.AimOrientation;
import io.github.hamster5295.potatowarfare.common.aiming.PonderAimTarget;
import io.github.hamster5295.potatowarfare.common.binding.SableBlockBinding;
import io.github.hamster5295.potatowarfare.content.items.ammo.AmmoBehavior;
import io.github.hamster5295.potatowarfare.content.items.ammo.AmmoComponents;
import io.github.hamster5295.potatowarfare.integration.create.projectile.ExplosiveProjectileAction;
import io.github.hamster5295.potatowarfare.integration.create.projectile.PotatoProjectileSpawner;
import io.github.hamster5295.potatowarfare.integration.sable.SableBodyPose;
import io.github.hamster5295.potatowarfare.integration.sable.SableProjectileRaycast;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Controller block entity for the Potato Turret: aiming, ammo storage and firing. */
public final class PotatoTurretBlockEntity extends KineticBlockEntity implements PonderAimTarget {
  private static final double CONTROL_RANGE_SQR = 9.0;
  private static final double SELF_HIT_CHECK_RANGE = 128.0;
  private static final int SHOT_SAFETY_RETRY_TICKS = 5;
  private static final float STRESS_IMPACT = 4.0F;

  private final PotatoTurretInventory inventory = new PotatoTurretInventory(this);
  private final AimController aim = new AimController();

  @Nullable private UUID controllingPlayerId;
  @Nullable private SableBlockBinding aimBinding;
  private boolean aimActive;
  private float chargeTimer;
  private int burstShotsRemaining;
  private int burstShotTimer;
  private ItemStack burstAmmo = ItemStack.EMPTY;
  @Nullable private PotatoCannonProjectileType cachedProjectileType;
  private float lastSyncedTargetHorizontal = Float.NaN;
  private float lastSyncedTargetVertical = Float.NaN;
  private boolean lastSyncedAimActive;
  private boolean pendingAimSnap;
  private int firingAnimationTicks = PotatoTurretFiringAnimation.MAX_TICKS;
  private float previousCannonCogAngle;
  private float cannonCogAngle;
  private float cannonCogAnimationSpeed;
  private int shotSafetyCooldown;
  private boolean aimBindingNormalizationChecked;
  private float frontYaw;
  private boolean pendingLegacyFrontMigration;
  private float legacyFrontYaw;
  private int maxElevation = 60;
  private int maxDepression = 60;
  private int maxLeftYaw = 180;
  private int maxRightYaw = 180;

  public PotatoTurretBlockEntity(final BlockPos pos, final BlockState state) {
    super(PotatoTurretContent.BLOCK_ENTITY.get(), pos, state);
  }

  @Override
  public void initialize() {
    super.initialize();
    this.updateCachedType();
  }

  @Override
  public void addBehaviours(final List<BlockEntityBehaviour> behaviours) {
    super.addBehaviours(behaviours);
    for (final PotatoTurretLimitSlot slot : PotatoTurretLimitSlot.values()) {
      behaviours.add(new PotatoTurretLimitBehaviour(this, slot));
    }
  }

  public float getFrontYaw() {
    return this.frontYaw;
  }

  public int getMaxElevation() {
    return this.maxElevation;
  }

  public int getMaxDepression() {
    return this.maxDepression;
  }

  public int getMaxLeftYaw() {
    return this.maxLeftYaw;
  }

  public int getMaxRightYaw() {
    return this.maxRightYaw;
  }

  int getLimitValue(final PotatoTurretLimitSlot slot) {
    return switch (slot) {
      case PITCH_FRONT -> this.maxDepression;
      case PITCH_BACK -> this.maxElevation;
      case YAW_LEFT -> this.maxLeftYaw;
      case YAW_RIGHT -> this.maxRightYaw;
    };
  }

  boolean setLimitValue(final PotatoTurretLimitSlot slot, final int value) {
    final int clamped = Mth.clamp(value, 0, slot.maxValue());
    if (this.getLimitValue(slot) == clamped) {
      return false;
    }
    switch (slot) {
      case PITCH_FRONT -> this.maxDepression = clamped;
      case PITCH_BACK -> this.maxElevation = clamped;
      case YAW_LEFT -> this.maxLeftYaw = clamped;
      case YAW_RIGHT -> this.maxRightYaw = clamped;
    }
    this.onAimLimitsChanged();
    return true;
  }

  private AimLimits getAimLimits() {
    return new AimLimits(
        this.frontYaw, this.maxElevation, this.maxDepression, this.maxLeftYaw, this.maxRightYaw);
  }

  private void onAimLimitsChanged() {
    this.aim.setLimits(this.getAimLimits(), true);
    this.sync();
  }

  @Override
  public float calculateStressApplied() {
    return STRESS_IMPACT;
  }

  public boolean isController() {
    return this.getBlockState().is(PotatoTurretContent.BLOCK.get());
  }

  public PotatoTurretInventory getInventory() {
    return this.inventory;
  }

  public float getRenderHorizontal(final float partialTicks) {
    return this.aim.getHorizontal(partialTicks);
  }

  public float getRenderVertical(final float partialTicks) {
    return this.aim.getVertical(partialTicks);
  }

  /** Sets the client-side aim target for Ponder scene animations. */
  public void setPonderAimTarget(final float horizontal, final float vertical) {
    this.aim.setTarget(horizontal, vertical);
  }

  /** Sets whether the client-side aim smoothing is actively tracking a target. */
  public void setPonderAimActive(final boolean active) {
    this.aimActive = active;
  }

  @Override
  public void tick() {
    super.tick();
    if (this.level == null) {
      return;
    }
    if (this.level.isClientSide) {
      this.aim.tick(this.aimActive);
      this.tickClientFiringAnimation();
      return;
    }
    if (!(this.level instanceof ServerLevel serverLevel)) {
      return;
    }
    if (this.pendingLegacyFrontMigration) {
      this.migrateLegacyFront(serverLevel);
    }

    if (this.firingAnimationTicks < PotatoTurretFiringAnimation.MAX_TICKS) {
      this.firingAnimationTicks++;
    }
    this.normalizeAimBindingIfNeeded(serverLevel);
    final boolean active = this.updateAiming(serverLevel);
    this.aimActive = active;
    this.aim.tick(active);
    this.syncAimIfChanged();
    this.tickFiring(serverLevel);
  }

  public ItemInteractionResult handleUseItemOn(
      final ItemStack stack, final Level level, final Player player, final InteractionHand hand) {
    if (level.isClientSide) {
      if (stack.isEmpty() || PotatoTurretInventory.isAmmo(level, stack)) {
        return ItemInteractionResult.SUCCESS;
      }
      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    if (!(player instanceof ServerPlayer serverPlayer)) {
      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    if (stack.isEmpty()) {
      return this.toggleControl(serverPlayer);
    }
    if (!PotatoTurretInventory.isAmmo(level, stack)) {
      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    return this.insertAmmo(serverPlayer, stack, hand)
        ? ItemInteractionResult.SUCCESS
        : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
  }

  public void initializeAimFromBlockState(final BlockState state) {
    final AimOrientation orientation = AimOrientation.of(PotatoTurretBlock.getUp(state));
    final float yaw = orientation.localYaw(PotatoTurretBlock.getFront(state));
    this.frontYaw = yaw;
    this.aim.setLimits(this.getAimLimits(), false);
    this.aim.load(yaw, 0.0F);
    this.aimActive = false;
    this.pendingAimSnap = true;
    this.sync();
  }

  void onWrenchRotated(final BlockState oldState, final BlockState newState) {
    final Direction oldUp = PotatoTurretBlock.getUp(oldState);
    final Direction oldFront = PotatoTurretBlock.getFront(oldState);
    final Direction newUp = PotatoTurretBlock.getUp(newState);
    final Direction newFront = PotatoTurretBlock.getFront(newState);
    final AimOrientation oldOrientation = AimOrientation.of(oldUp);
    final AimOrientation newOrientation = AimOrientation.of(newUp);

    final Vec3 oldCurrentWorld =
        oldOrientation.localToWorld(
            PotatoTurretGeometry.aimVector(
                this.aim.getHorizontal(1.0F), this.aim.getVertical(1.0F)));
    final Vec3 oldTargetWorld =
        oldOrientation.localToWorld(
            PotatoTurretGeometry.aimVector(
                this.aim.getTargetedHorizontal(), this.aim.getTargetedVertical()));
    final Vec3 newCurrentLocal =
        newOrientation.worldToLocal(
            rotateBetweenFrames(oldCurrentWorld, oldUp, oldFront, newUp, newFront));
    final Vec3 newTargetLocal =
        newOrientation.worldToLocal(
            rotateBetweenFrames(oldTargetWorld, oldUp, oldFront, newUp, newFront));

    this.frontYaw = newOrientation.localYaw(newFront);
    this.aim.setLimits(this.getAimLimits(), false);
    this.aim.load(yawOf(newCurrentLocal), pitchOf(newCurrentLocal));
    this.aim.setTarget(yawOf(newTargetLocal), pitchOf(newTargetLocal));
    this.pendingAimSnap = true;
    this.sync();
  }

  private void migrateLegacyFront(final ServerLevel serverLevel) {
    this.pendingLegacyFrontMigration = false;
    final BlockState state = this.getBlockState();
    final Direction up = PotatoTurretBlock.getUp(state);
    final AimOrientation orientation = AimOrientation.of(up);
    final Vec3 worldDirection =
        orientation.localToWorld(PotatoTurretGeometry.aimVector(this.legacyFrontYaw, 0.0F));
    Direction front = Direction.getNearest(worldDirection.x, worldDirection.y, worldDirection.z);
    if (front.getAxis() == up.getAxis()) {
      front = AimInitialFacing.initialFront(up, 0.0F);
    }
    final BlockState newState = state.setValue(PotatoTurretBlock.FRONT, front);
    if (!newState.equals(state)) {
      serverLevel.setBlock(this.worldPosition, newState, Block.UPDATE_ALL);
    }
    this.frontYaw = orientation.localYaw(front);
    this.aim.setLimits(this.getAimLimits(), true);
  }

  private float frontYawForBlockState(final BlockState state) {
    final AimOrientation orientation = AimOrientation.of(PotatoTurretBlock.getUp(state));
    return orientation.localYaw(PotatoTurretBlock.getFront(state));
  }

  private static Vec3 rotateBetweenFrames(
      final Vec3 vector,
      final Direction oldUp,
      final Direction oldFront,
      final Direction newUp,
      final Direction newFront) {
    final Vec3 oldUpVector = directionVector(oldUp);
    final Vec3 oldFrontVector = directionVector(oldFront);
    final Vec3 oldSideVector = oldUpVector.cross(oldFrontVector);
    final Vec3 newUpVector = directionVector(newUp);
    final Vec3 newFrontVector = directionVector(newFront);
    final Vec3 newSideVector = newUpVector.cross(newFrontVector);
    return newUpVector
        .scale(vector.dot(oldUpVector))
        .add(newFrontVector.scale(vector.dot(oldFrontVector)))
        .add(newSideVector.scale(vector.dot(oldSideVector)));
  }

  private static Vec3 directionVector(final Direction direction) {
    return new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
  }

  private static float yawOf(final Vec3 localDirection) {
    final double horizontalSq =
        localDirection.x * localDirection.x + localDirection.z * localDirection.z;
    if (horizontalSq < 1.0E-6) {
      return 0.0F;
    }
    return (float) Math.toDegrees(Math.atan2(localDirection.x, localDirection.z));
  }

  private static float pitchOf(final Vec3 localDirection) {
    final double length = localDirection.length();
    if (length < 1.0E-6) {
      return 0.0F;
    }
    return (float) Math.toDegrees(-Math.asin(Mth.clamp(localDirection.y / length, -1.0, 1.0)));
  }

  private ItemInteractionResult toggleControl(final ServerPlayer player) {
    if (this.controllingPlayerId != null && this.controllingPlayerId.equals(player.getUUID())) {
      this.stopControlling(true);
      return ItemInteractionResult.SUCCESS;
    }
    if (this.controllingPlayerId != null && this.resolveControllingPlayer() != null) {
      return ItemInteractionResult.SUCCESS;
    }
    if (player.distanceToSqr(this.getControlCenter()) > CONTROL_RANGE_SQR) {
      player.displayClientMessage(
          Component.translatable("message.create_aeronautics_potato_warfare.turret.too_far_away"),
          true);
      return ItemInteractionResult.SUCCESS;
    }
    this.controllingPlayerId = player.getUUID();
    this.aimActive = true;
    if (this.level instanceof ServerLevel serverLevel) {
      this.aimAtWorldDirection(serverLevel, player.getLookAngle());
    } else {
      this.aim.setTargetFromPlayer(player, this.getOrientation());
    }
    player.displayClientMessage(
        Component.translatable(
            "message.create_aeronautics_potato_warfare.turret.controlling",
            this.getBlockState().getBlock().getName()),
        true);
    this.sync();
    return ItemInteractionResult.SUCCESS;
  }

  private boolean insertAmmo(
      final ServerPlayer player, final ItemStack held, final InteractionHand hand) {
    final ItemStack current = this.inventory.getAmmoStack();
    if (!current.isEmpty() && !ItemStack.isSameItemSameComponents(current, held)) {
      final ItemStack existing =
          this.inventory.extractItem(PotatoTurretInventory.AMMO_SLOT, current.getCount(), false);
      if (!existing.isEmpty() && !player.hasInfiniteMaterials()) {
        player.getInventory().placeItemBackInInventory(existing);
      }
    }
    final ItemStack attempt = held.copy();
    final ItemStack remainder =
        this.inventory.insertItem(PotatoTurretInventory.AMMO_SLOT, attempt, false);
    final int inserted = attempt.getCount() - remainder.getCount();
    if (inserted <= 0) {
      return false;
    }
    if (!player.hasInfiniteMaterials()) {
      held.shrink(inserted);
      if (held.isEmpty()) {
        player.setItemInHand(hand, ItemStack.EMPTY);
      }
    }
    return true;
  }

  private boolean updateAiming(final ServerLevel serverLevel) {
    if (this.controllingPlayerId != null) {
      final ServerPlayer player = this.resolveControllingPlayer();
      if (player == null
          || player.isRemoved()
          || !player.isAlive()
          || player.isSpectator()
          || player.isCrouching()
          || player.distanceToSqr(this.getControlCenter()) > CONTROL_RANGE_SQR) {
        this.stopControlling(player != null);
      } else {
        this.aimAtWorldDirection(serverLevel, player.getLookAngle());
        return true;
      }
    }

    if (this.aimAtBoundDirectionSource(serverLevel)) {
      return true;
    }
    return false;
  }

  private boolean aimAtBoundDirectionSource(final ServerLevel serverLevel) {
    if (this.aimBinding == null) {
      return false;
    }
    final BlockPos targetPos = this.aimBinding.resolveTargetPos(serverLevel, this.worldPosition);
    if (targetPos == null) {
      return false;
    }
    final AimDirectionProvider provider = AimDirectionResolver.findProvider(serverLevel, targetPos);
    if (provider == null) {
      return false;
    }
    final Vec3 worldDirection = provider.getAimDirection(serverLevel, targetPos);
    if (worldDirection == null || worldDirection.lengthSqr() <= 1.0E-6) {
      return false;
    }
    this.aimAtWorldDirection(serverLevel, worldDirection);
    return true;
  }

  private void aimAtWorldDirection(final ServerLevel level, final Vec3 worldDirection) {
    final Pose3dc bodyPose = SableBodyPose.bodyPose(level, this.worldPosition, -1.0F);
    final AimDirectionMath.LocalAim localAim =
        AimDirectionMath.worldDirectionToLocal(
            bodyPose,
            this.getOrientation(),
            this.getAimLimits(),
            worldDirection,
            this.aim.getTargetedHorizontal());
    this.aim.setTarget(localAim.horizontal(), localAim.vertical());
  }

  private void stopControlling(final boolean notify) {
    final UUID previous = this.controllingPlayerId;
    this.controllingPlayerId = null;
    if (notify && previous != null && this.level instanceof ServerLevel serverLevel) {
      final ServerPlayer player = this.resolvePlayer(serverLevel, previous);
      if (player != null) {
        player.displayClientMessage(
            Component.translatable(
                "message.create_aeronautics_potato_warfare.turret.stopped_controlling",
                this.getBlockState().getBlock().getName()),
            true);
      }
    }
    this.setChanged();
  }

  private void sync() {
    if (this.level != null && !this.level.isClientSide) {
      this.setChanged();
      this.sendData();
    }
  }

  private void syncAimIfChanged() {
    final float horizontal = this.aim.getTargetedHorizontal();
    final float vertical = this.aim.getTargetedVertical();
    if (Float.isNaN(this.lastSyncedTargetHorizontal)
        || horizontal != this.lastSyncedTargetHorizontal
        || vertical != this.lastSyncedTargetVertical
        || this.aimActive != this.lastSyncedAimActive) {
      this.lastSyncedTargetHorizontal = horizontal;
      this.lastSyncedTargetVertical = vertical;
      this.lastSyncedAimActive = this.aimActive;
      this.sendData();
    }
  }

  public void normalizeAimBindingIfNeeded(final ServerLevel level) {
    if (this.aimBindingNormalizationChecked) {
      return;
    }
    this.aimBindingNormalizationChecked = true;
    if (this.aimBinding == null || this.aimBinding.isRelative()) {
      return;
    }
    final SableBlockBinding normalized = this.aimBinding.normalizedFor(level, this.worldPosition);
    if (!normalized.equals(this.aimBinding)) {
      this.aimBinding = normalized;
      this.sync();
    }
  }

  private void tickFiring(final ServerLevel serverLevel) {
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
    final boolean powered = serverLevel.hasNeighborSignal(this.worldPosition);
    if (!powered
        || Math.abs(this.getSpeed()) <= 0.0F
        || !this.inventory.hasAmmo()
        || this.cachedProjectileType == null) {
      this.chargeTimer = 0.0F;
      return;
    }

    final float reloadTicks = Math.max(1, this.cachedProjectileType.reloadTicks());
    this.chargeTimer += Math.abs(this.getSpeed()) / (64.0F * reloadTicks);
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
    final ItemStack shot = this.inventory.extractItem(PotatoTurretInventory.AMMO_SLOT, 1, false);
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
    final SubLevel sourceBody = SableProjectileRaycast.sourceBody(level, this);
    if (sourceBody == null) {
      return false;
    }
    final AimOrientation orientation = this.getOrientation();
    final Vec3 localMuzzle =
        this.getMuzzlePosition(
            orientation, this.aim.getHorizontal(1.0F), this.aim.getVertical(1.0F));
    final Vec3 localAim = orientation.localToWorld(this.aim.getAimVector());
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
      final PotatoCannonProjectileType type,
      final AmmoBehavior behavior) {
    final AimOrientation orientation = this.getOrientation();
    final float yaw = this.aim.getHorizontal(1.0F);
    final float pitch = this.aim.getVertical(1.0F);
    final Vec3 aimVector = orientation.localToWorld(this.aim.getAimVector());
    final Vec3 barrelPos = this.getMuzzlePosition(orientation, yaw, pitch);
    final Vec3 motion = aimVector.scale((double) type.velocityMultiplier() * 2.0);
    final Entity owner = this.resolveControllingPlayer();
    final SubLevel sourceBody = SableProjectileRaycast.sourceBody(level, this);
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
    this.sync();
    AllSoundEvents.FWOOMP.playOnServer(
        level, this.worldPosition, 1.0F, type.soundPitch() + level.random.nextFloat() * 0.2F);
  }

  public void onInventoryChanged() {
    this.updateCachedType();
    this.chargeTimer = 0.0F;
    this.clearBurst();
    this.sync();
  }

  private void updateCachedType() {
    this.cachedProjectileType = this.resolveProjectileType(this.inventory.getAmmoStack());
  }

  @Nullable
  private PotatoCannonProjectileType resolveProjectileType(final ItemStack stack) {
    if (stack.isEmpty() || this.level == null) {
      return null;
    }
    return PotatoCannonProjectileType.getTypeForItem(this.level.registryAccess(), stack.getItem())
        .map(Holder.Reference::value)
        .orElse(null);
  }

  @Nullable
  private ServerPlayer resolveControllingPlayer() {
    if (this.controllingPlayerId == null || !(this.level instanceof ServerLevel serverLevel)) {
      return null;
    }
    return this.resolvePlayer(serverLevel, this.controllingPlayerId);
  }

  @Nullable
  private ServerPlayer resolvePlayer(final ServerLevel level, final UUID playerId) {
    return level.getServer().getPlayerList().getPlayer(playerId);
  }

  public float getBarrelDistance(final float partialTicks) {
    return PotatoTurretFiringAnimation.barrelDistance(this.firingAnimationTicks - 1 + partialTicks);
  }

  public float getBellowDistance(final float partialTicks) {
    return PotatoTurretFiringAnimation.bellowDistance(this.firingAnimationTicks - 1 + partialTicks);
  }

  public float getCannonCogAngle(final float partialTicks) {
    return Mth.lerp(partialTicks, this.previousCannonCogAngle, this.cannonCogAngle);
  }

  private void tickClientFiringAnimation() {
    if (this.firingAnimationTicks < PotatoTurretFiringAnimation.MAX_TICKS) {
      this.firingAnimationTicks++;
    }

    this.previousCannonCogAngle = this.cannonCogAngle;
    float targetSpeed = (float) ((1.0 - Math.exp(-Math.abs(this.getSpeed()) / 32.0)) * 32.0 * 0.3);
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

  private Vec3 getMuzzlePosition(
      final AimOrientation orientation, final float yaw, final float pitch) {
    final Vec3 mountPoint =
        Vec3.atCenterOf(this.worldPosition)
            .add(orientation.localToWorld(PotatoTurretGeometry.mountOffsetFromCenter()));
    return mountPoint.add(orientation.localToWorld(PotatoTurretGeometry.muzzleOffset(yaw, pitch)));
  }

  private AimOrientation getOrientation() {
    return AimOrientation.of(PotatoTurretBlock.getUp(this.getBlockState()));
  }

  private Vec3 getControlCenter() {
    return Vec3.atCenterOf(this.worldPosition);
  }

  @Override
  protected void write(
      final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
    super.write(tag, registries, clientPacket);
    tag.putFloat("TargetedHorizontalRotation", this.aim.getTargetedHorizontal());
    tag.putFloat("TargetedVerticalRotation", this.aim.getTargetedVertical());
    tag.putBoolean("AimActive", this.aimActive);
    final boolean snapAim = this.pendingAimSnap;
    tag.putBoolean("SnapAim", snapAim);
    tag.putInt("FiringAnimationTicks", this.firingAnimationTicks);
    tag.putInt("MaxElevation", this.maxElevation);
    tag.putInt("MaxDepression", this.maxDepression);
    tag.putInt("MaxLeftYaw", this.maxLeftYaw);
    tag.putInt("MaxRightYaw", this.maxRightYaw);

    if (clientPacket) {
      if (snapAim) {
        this.pendingAimSnap = false;
      }
      return;
    }

    tag.put("Inventory", this.inventory.serializeNBT(registries));
    tag.putFloat("ChargeTimer", this.chargeTimer);
    tag.putInt("BurstShotsRemaining", this.burstShotsRemaining);
    tag.putInt("BurstShotTimer", this.burstShotTimer);
    if (!this.burstAmmo.isEmpty()) {
      tag.put("BurstAmmo", this.burstAmmo.saveOptional(registries));
    }
    if (this.controllingPlayerId != null) {
      tag.putUUID("ControllingPlayer", this.controllingPlayerId);
    }
    if (this.aimBinding != null) {
      this.aimBinding.writeTo(tag, "AimBinding", "SeatBinding");
    }
  }

  @Override
  protected void read(
      final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
    super.read(tag, registries, clientPacket);
    if (tag.contains("FiringAnimationTicks")) {
      this.firingAnimationTicks = tag.getInt("FiringAnimationTicks");
    } else {
      this.firingAnimationTicks = PotatoTurretFiringAnimation.MAX_TICKS;
    }
    final float targetHorizontal = tag.getFloat("TargetedHorizontalRotation");
    final float targetVertical = tag.getFloat("TargetedVerticalRotation");
    final float stateFrontYaw = this.frontYawForBlockState(this.getBlockState());
    if (!clientPacket && tag.contains("FrontYaw")) {
      this.frontYaw = tag.getFloat("FrontYaw");
      if (Math.abs(Mth.wrapDegrees(this.frontYaw - stateFrontYaw)) > 1.0E-3F) {
        this.pendingLegacyFrontMigration = true;
        this.legacyFrontYaw = this.frontYaw;
      }
    } else {
      this.frontYaw = stateFrontYaw;
    }
    this.maxElevation =
        Mth.clamp(tag.contains("MaxElevation") ? tag.getInt("MaxElevation") : 60, 0, 60);
    this.maxDepression =
        Mth.clamp(tag.contains("MaxDepression") ? tag.getInt("MaxDepression") : 60, 0, 60);
    this.maxLeftYaw =
        Mth.clamp(tag.contains("MaxLeftYaw") ? tag.getInt("MaxLeftYaw") : 180, 0, 180);
    this.maxRightYaw =
        Mth.clamp(tag.contains("MaxRightYaw") ? tag.getInt("MaxRightYaw") : 180, 0, 180);
    final AimLimits limits = this.getAimLimits();
    if (clientPacket) {
      this.aim.setLimits(limits, true);
      if (tag.getBoolean("SnapAim")) {
        this.aim.load(targetHorizontal, targetVertical);
      } else {
        this.aim.setTarget(targetHorizontal, targetVertical);
      }
      this.aimActive = tag.getBoolean("AimActive");
      return;
    }

    this.aim.setLimits(limits, false);
    if (tag.contains("TargetedHorizontalRotation") && tag.contains("TargetedVerticalRotation")) {
      this.aim.load(targetHorizontal, targetVertical);
    }
    if (tag.contains("Inventory", Tag.TAG_COMPOUND)) {
      this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
    }
    this.updateCachedType();
    this.chargeTimer = tag.getFloat("ChargeTimer");
    this.burstShotsRemaining = tag.getInt("BurstShotsRemaining");
    this.burstShotTimer = tag.getInt("BurstShotTimer");
    this.burstAmmo =
        tag.contains("BurstAmmo", Tag.TAG_COMPOUND)
            ? ItemStack.parseOptional(registries, tag.getCompound("BurstAmmo"))
            : ItemStack.EMPTY;
    this.controllingPlayerId =
        tag.hasUUID("ControllingPlayer") ? tag.getUUID("ControllingPlayer") : null;
    this.aimBinding = SableBlockBinding.readFrom(tag, "AimBinding", "SeatBinding");
    this.aimBindingNormalizationChecked = this.aimBinding == null || this.aimBinding.isRelative();
  }

  @Override
  protected net.minecraft.world.phys.AABB createRenderBoundingBox() {
    return super.createRenderBoundingBox().inflate(2.0, 2.0, 2.0);
  }
}
