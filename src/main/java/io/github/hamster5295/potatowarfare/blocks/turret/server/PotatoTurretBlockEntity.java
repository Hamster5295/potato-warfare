package io.github.hamster5295.potatowarfare.blocks.turret.server;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import io.github.hamster5295.potatowarfare.aiming.AimController;
import io.github.hamster5295.potatowarfare.aiming.AimDirectionMath;
import io.github.hamster5295.potatowarfare.aiming.AimInitialFacing;
import io.github.hamster5295.potatowarfare.aiming.AimLimits;
import io.github.hamster5295.potatowarfare.aiming.AimOrientation;
import io.github.hamster5295.potatowarfare.aiming.PonderAimTarget;
import io.github.hamster5295.potatowarfare.blocks.turret.PotatoTurretGeometry;
import io.github.hamster5295.potatowarfare.integration.sable.SableBodyPose;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Controller block entity for the Potato Turret: aiming, ammo storage and firing. */
public final class PotatoTurretBlockEntity extends KineticBlockEntity implements PonderAimTarget {
  private static final float STRESS_IMPACT = 4.0F;

  private final PotatoTurretInventory inventory = new PotatoTurretInventory(this);
  private final AimController aim = new AimController();
  private final PotatoTurretFiringController firing = new PotatoTurretFiringController(this);
  private final PotatoTurretControlState control = new PotatoTurretControlState(this);
  private final PotatoTurretAimBinding aimBinding = new PotatoTurretAimBinding(this);

  private boolean aimActive;
  private float lastSyncedTargetHorizontal = Float.NaN;
  private float lastSyncedTargetVertical = Float.NaN;
  private boolean lastSyncedAimActive;
  private boolean pendingAimSnap;
  private boolean pendingLegacyFrontMigration;
  private float frontYaw;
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
    this.firing.initialize();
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
  @Override
  public void setPonderAimTarget(final float horizontal, final float vertical) {
    this.aim.setTarget(horizontal, vertical);
  }

  /** Sets whether the client-side aim smoothing is actively tracking a target. */
  @Override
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
      this.firing.tickClientAnimation(this.getSpeed());
      return;
    }
    if (!(this.level instanceof ServerLevel serverLevel)) {
      return;
    }
    if (this.pendingLegacyFrontMigration) {
      this.migrateLegacyFront(serverLevel);
    }

    this.firing.tickServerAnimation();
    this.aimBinding.normalizeIfNeeded(serverLevel);
    final boolean active = this.updateAiming(serverLevel);
    this.aimActive = active;
    this.aim.tick(active);
    this.syncAimIfChanged();
    this.firing.tickFiring(serverLevel);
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
      this.control.handleUse(serverPlayer);
      return ItemInteractionResult.SUCCESS;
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
            AimOrientation.rotateBetweenFrames(oldCurrentWorld, oldUp, oldFront, newUp, newFront));
    final Vec3 newTargetLocal =
        newOrientation.worldToLocal(
            AimOrientation.rotateBetweenFrames(oldTargetWorld, oldUp, oldFront, newUp, newFront));

    this.frontYaw = newOrientation.localYaw(newFront);
    this.aim.setLimits(this.getAimLimits(), false);
    this.aim.load(AimOrientation.yawOf(newCurrentLocal), AimOrientation.pitchOf(newCurrentLocal));
    this.aim.setTarget(
        AimOrientation.yawOf(newTargetLocal), AimOrientation.pitchOf(newTargetLocal));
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
    if (this.control.update(serverLevel)) {
      return true;
    }
    return this.aimBinding.aimAtBoundDirectionSource(serverLevel);
  }

  void aimAtWorldDirection(final ServerLevel level, final Vec3 worldDirection) {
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

  void aimAtPlayer(final ServerPlayer player) {
    this.aim.setTargetFromPlayer(player, this.getOrientation());
  }

  void setAimActive(final boolean active) {
    this.aimActive = active;
  }

  @Nullable
  ServerPlayer resolveControllingPlayer() {
    return this.control.resolveControllingPlayer();
  }

  void sync() {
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
    this.aimBinding.normalizeIfNeeded(level);
  }

  public void onInventoryChanged() {
    this.firing.onInventoryChanged();
    this.sync();
  }

  public float getBarrelDistance(final float partialTicks) {
    return this.firing.getBarrelDistance(partialTicks);
  }

  public float getBellowDistance(final float partialTicks) {
    return this.firing.getBellowDistance(partialTicks);
  }

  public float getCannonCogAngle(final float partialTicks) {
    return this.firing.getCannonCogAngle(partialTicks);
  }

  Vec3 getMuzzlePosition(final AimOrientation orientation, final float yaw, final float pitch) {
    final Vec3 mountPoint =
        Vec3.atCenterOf(this.worldPosition)
            .add(orientation.localToWorld(PotatoTurretGeometry.mountOffsetFromCenter()));
    return mountPoint.add(orientation.localToWorld(PotatoTurretGeometry.muzzleOffset(yaw, pitch)));
  }

  AimOrientation getOrientation() {
    return AimOrientation.of(PotatoTurretBlock.getUp(this.getBlockState()));
  }

  Vec3 getAimVector() {
    return this.aim.getAimVector();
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
    tag.putInt("MaxElevation", this.maxElevation);
    tag.putInt("MaxDepression", this.maxDepression);
    tag.putInt("MaxLeftYaw", this.maxLeftYaw);
    tag.putInt("MaxRightYaw", this.maxRightYaw);
    this.firing.write(tag, registries, clientPacket);

    if (clientPacket) {
      if (snapAim) {
        this.pendingAimSnap = false;
      }
      return;
    }

    tag.put("Inventory", this.inventory.serializeNBT(registries));
    if (this.control.getPlayerId() != null) {
      tag.putUUID("ControllingPlayer", this.control.getPlayerId());
    }
    this.aimBinding.write(tag);
  }

  @Override
  protected void read(
      final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
    super.read(tag, registries, clientPacket);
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
      this.firing.read(tag, registries, true);
      return;
    }

    this.aim.setLimits(limits, false);
    if (tag.contains("TargetedHorizontalRotation") && tag.contains("TargetedVerticalRotation")) {
      this.aim.load(targetHorizontal, targetVertical);
    }
    if (tag.contains("Inventory", Tag.TAG_COMPOUND)) {
      this.inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
    }
    this.firing.read(tag, registries, false);
    this.control.setPlayerId(
        tag.hasUUID("ControllingPlayer") ? tag.getUUID("ControllingPlayer") : null);
    this.aimBinding.read(tag);
  }

  @Override
  protected net.minecraft.world.phys.AABB createRenderBoundingBox() {
    return super.createRenderBoundingBox().inflate(2.0, 2.0, 2.0);
  }
}
