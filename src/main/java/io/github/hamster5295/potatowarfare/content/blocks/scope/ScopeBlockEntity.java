package io.github.hamster5295.potatowarfare.content.blocks.scope;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import io.github.hamster5295.potatowarfare.api.AimDirectionProvider;
import io.github.hamster5295.potatowarfare.common.aiming.AimController;
import io.github.hamster5295.potatowarfare.common.aiming.AimDirectionMath;
import io.github.hamster5295.potatowarfare.common.aiming.AimLimits;
import io.github.hamster5295.potatowarfare.common.aiming.AimOrientation;
import io.github.hamster5295.potatowarfare.common.aiming.PonderAimTarget;
import io.github.hamster5295.potatowarfare.integration.sable.SableBodyPose;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Block entity for the Spyglass Scope: aim state, activation rules and player camera control. */
public final class ScopeBlockEntity extends SmartBlockEntity
    implements AimDirectionProvider, PonderAimTarget {
  public static final String SEAT_BINDING_TAG = "SeatBinding";

  private final AimController aim = new AimController();
  private final ScopeActivationRules activationRules = new ScopeActivationRules(this);
  private final ScopeControlService control = new ScopeControlService(this);

  private boolean aimActive;
  private float frontYaw;
  private float lastSyncedTargetHorizontal = Float.NaN;
  private float lastSyncedTargetVertical = Float.NaN;
  private boolean lastSyncedAimActive;
  private boolean lastSyncedRemoteControl;
  private boolean pendingSnap;

  public ScopeBlockEntity(final BlockPos pos, final BlockState state) {
    super(ScopeContent.BLOCK_ENTITY.get(), pos, state);
    this.frontYaw = frontYawForBlockState(state);
    this.aim.setLimits(this.getAimLimits(), false);
    this.aim.load(this.frontYaw, 0.0F);
  }

  @Override
  public void addBehaviours(final List<BlockEntityBehaviour> behaviours) {}

  public static void tick(
      final Level level, final BlockPos pos, final BlockState state, final ScopeBlockEntity scope) {
    if (level.isClientSide) {
      scope.tickClient();
      return;
    }
    if (level instanceof ServerLevel serverLevel) {
      scope.tickServer(serverLevel);
    }
  }

  public AimOrientation getOrientation() {
    return AimOrientation.of(ScopeBlock.getUp(this.getBlockState()));
  }

  public AimLimits getAimLimits() {
    return AimLimits.fullRotationLimits(this.frontYaw);
  }

  @Override
  @Nullable
  public Vec3 getAimDirection(final Level level, final BlockPos pos) {
    final Pose3dc bodyPose = SableBodyPose.bodyPose(level, this.worldPosition, -1.0F);
    return AimDirectionMath.localAimToWorldDirection(
        bodyPose,
        this.getOrientation(),
        this.aim.getTargetedHorizontal(),
        this.aim.getTargetedVertical());
  }

  public float getRenderHorizontal(final float partialTicks) {
    return this.aim.getHorizontal(partialTicks);
  }

  public float getRenderVertical(final float partialTicks) {
    return this.aim.getVertical(partialTicks);
  }

  public float getTargetedHorizontal() {
    return this.aim.getTargetedHorizontal();
  }

  public float getTargetedVertical() {
    return this.aim.getTargetedVertical();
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

  @Nullable
  public UUID getControllingPlayerId() {
    return this.control.getControllingPlayerId();
  }

  public boolean isControlledBy(final UUID playerId) {
    return this.control.isControlledBy(playerId);
  }

  public boolean isRemoteControl() {
    return this.control.isRemoteControl();
  }

  /** Client-side prediction hook used by the local controlling player. */
  public void setClientAimLocal(final float horizontal, final float vertical) {
    this.aim.setLimits(this.getAimLimits(), false);
    this.aim.load(horizontal, vertical);
    this.aimActive = true;
  }

  public void normalizeSeatBindingIfNeeded(final ServerLevel level) {
    this.activationRules.normalizeIfNeeded(level);
  }

  public void toggleControl(final ServerPlayer player) {
    this.control.toggleControl(player);
  }

  public void stopControlling(final ServerLevel level, final boolean notify) {
    this.control.stopControlling(level, notify);
  }

  /** Releases control immediately when the controlling player disconnects. */
  public void releaseControlOnLogout(final ServerLevel level) {
    this.control.releaseControlOnLogout(level);
  }

  private void tickServer(final ServerLevel level) {
    if (this.activationRules.tickRedstone(level)) {
      this.control.onRedstoneRisingEdge(level, this.activationRules);
    }
    this.control.tickServer(level);
    this.aim.tick(this.aimActive);
    this.syncAimIfChanged();
  }

  private void tickClient() {
    this.aim.tick(this.aimActive);
  }

  void aimAtLook(final ServerLevel level, final Vec3 worldLook) {
    final Pose3dc bodyPose = SableBodyPose.bodyPose(level, this.worldPosition, -1.0F);
    final AimDirectionMath.LocalAim localAim =
        AimDirectionMath.worldDirectionToLocal(
            bodyPose,
            this.getOrientation(),
            this.getAimLimits(),
            worldLook,
            this.aim.getTargetedHorizontal());
    this.aim.setTarget(localAim.horizontal(), localAim.vertical());
  }

  void setAimActiveInternal(final boolean active) {
    this.aimActive = active;
  }

  private void syncAimIfChanged() {
    final float horizontal = this.aim.getTargetedHorizontal();
    final float vertical = this.aim.getTargetedVertical();
    if (Float.isNaN(this.lastSyncedTargetHorizontal)
        || horizontal != this.lastSyncedTargetHorizontal
        || vertical != this.lastSyncedTargetVertical
        || this.aimActive != this.lastSyncedAimActive
        || this.control.isRemoteControl() != this.lastSyncedRemoteControl) {
      this.lastSyncedTargetHorizontal = horizontal;
      this.lastSyncedTargetVertical = vertical;
      this.lastSyncedAimActive = this.aimActive;
      this.lastSyncedRemoteControl = this.control.isRemoteControl();
      this.sendData();
    }
  }

  void sync() {
    if (this.level != null && !this.level.isClientSide) {
      this.setChanged();
      this.sendData();
    }
  }

  void onWrenchRotated(final BlockState oldState, final BlockState newState) {
    final Direction oldUp = ScopeBlock.getUp(oldState);
    final Direction oldFront = ScopeBlock.getFront(oldState);
    final Direction newUp = ScopeBlock.getUp(newState);
    final Direction newFront = ScopeBlock.getFront(newState);
    final AimOrientation oldOrientation = AimOrientation.of(oldUp);
    final AimOrientation newOrientation = AimOrientation.of(newUp);

    final Vec3 oldCurrentWorld =
        oldOrientation.localToWorld(
            AimOrientation.aimVector(this.aim.getHorizontal(1.0F), this.aim.getVertical(1.0F)));
    final Vec3 oldTargetWorld =
        oldOrientation.localToWorld(
            AimOrientation.aimVector(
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
    this.pendingSnap = true;
    this.sync();
  }

  private static float frontYawForBlockState(final BlockState state) {
    final AimOrientation orientation = AimOrientation.of(ScopeBlock.getUp(state));
    return orientation.localYaw(ScopeBlock.getFront(state));
  }

  @Override
  public void onChunkUnloaded() {
    this.control.releaseOnChunkUnloaded();
    super.onChunkUnloaded();
  }

  @Override
  protected void write(
      final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
    super.write(tag, registries, clientPacket);
    tag.putFloat("TargetedHorizontalRotation", this.aim.getTargetedHorizontal());
    tag.putFloat("TargetedVerticalRotation", this.aim.getTargetedVertical());
    tag.putBoolean("AimActive", this.aimActive);
    this.control.write(tag);
    final boolean snapAim = this.pendingSnap;
    tag.putBoolean("SnapAim", snapAim);
    if (!clientPacket) {
      this.activationRules.write(tag);
    }
    if (clientPacket && snapAim) {
      this.pendingSnap = false;
    }
  }

  @Override
  protected void read(
      final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
    super.read(tag, registries, clientPacket);
    this.frontYaw = frontYawForBlockState(this.getBlockState());
    final float targetHorizontal = tag.getFloat("TargetedHorizontalRotation");
    final float targetVertical = tag.getFloat("TargetedVerticalRotation");
    final AimLimits limits = this.getAimLimits();
    this.aim.setLimits(limits, false);
    this.control.read(tag);
    this.aimActive = tag.getBoolean("AimActive");
    if (clientPacket) {
      if (tag.getBoolean("SnapAim")) {
        this.aim.load(targetHorizontal, targetVertical);
      } else {
        this.aim.setTarget(targetHorizontal, targetVertical);
      }
      return;
    }
    if (tag.contains("TargetedHorizontalRotation") && tag.contains("TargetedVerticalRotation")) {
      this.aim.load(targetHorizontal, targetVertical);
    }
    this.activationRules.read(tag);
  }

  @Override
  protected net.minecraft.world.phys.AABB createRenderBoundingBox() {
    return super.createRenderBoundingBox().inflate(0.5, 0.5, 0.5);
  }
}
