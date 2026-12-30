package io.github.hamster5295.potatowarfare.content.blocks.scope;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import io.github.hamster5295.potatowarfare.api.AimDirectionProvider;
import io.github.hamster5295.potatowarfare.common.aiming.AimController;
import io.github.hamster5295.potatowarfare.common.aiming.AimDirectionMath;
import io.github.hamster5295.potatowarfare.common.aiming.AimLimits;
import io.github.hamster5295.potatowarfare.common.aiming.AimOrientation;
import io.github.hamster5295.potatowarfare.common.binding.SableBlockBinding;
import io.github.hamster5295.potatowarfare.integration.sable.SableBodyPose;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Block entity for the Spyglass Scope: aim state and player camera control. */
public final class ScopeBlockEntity extends SmartBlockEntity implements AimDirectionProvider {
  public static final String SEAT_BINDING_TAG = "SeatBinding";

  private final AimController aim = new AimController();

  @Nullable private UUID controllingPlayerId;
  @Nullable private SableBlockBinding seatBinding;
  private boolean seatBindingNormalizationChecked;
  private boolean aimActive;
  private float frontYaw;
  private float lastSyncedTargetHorizontal = Float.NaN;
  private float lastSyncedTargetVertical = Float.NaN;
  private boolean lastSyncedAimActive;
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
    return AimLimits.defaultLimits(this.frontYaw);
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

  @Nullable
  public UUID getControllingPlayerId() {
    return this.controllingPlayerId;
  }

  public boolean isControlledBy(final UUID playerId) {
    return playerId.equals(this.controllingPlayerId);
  }

  /** Client-side prediction hook used by the local controlling player. */
  public void setClientAimLocal(final float horizontal, final float vertical) {
    this.aim.setLimits(this.getAimLimits(), false);
    this.aim.load(horizontal, vertical);
    this.aimActive = true;
  }

  public void normalizeSeatBindingIfNeeded(final ServerLevel level) {
    if (this.seatBindingNormalizationChecked) {
      return;
    }
    this.seatBindingNormalizationChecked = true;
    if (this.seatBinding == null || this.seatBinding.isRelative()) {
      return;
    }
    final SableBlockBinding normalized = this.seatBinding.normalizedFor(level, this.worldPosition);
    if (!normalized.equals(this.seatBinding)) {
      this.seatBinding = normalized;
      this.sync();
    }
  }

  public void toggleControl(final ServerPlayer player) {
    if (!(this.level instanceof ServerLevel level)) {
      return;
    }
    if (this.controllingPlayerId != null && this.controllingPlayerId.equals(player.getUUID())) {
      this.stopControlling(level, true);
      return;
    }
    if (this.controllingPlayerId != null && this.resolveControllingPlayer(level) != null) {
      return;
    }
    if (SableBodyPose.distanceSqrTo(level, this.worldPosition, player.position(), -1.0F)
        > ScopeGeometry.CONTROL_RANGE_SQR) {
      player.displayClientMessage(
          Component.translatable("message.create_aeronautics_potato_warfare.scope.too_far_away"),
          true);
      return;
    }

    ScopeControlManager.begin(level, player, this.worldPosition);
    this.controllingPlayerId = player.getUUID();
    this.aimActive = true;
    final Pose3dc bodyPose = SableBodyPose.bodyPose(level, this.worldPosition, -1.0F);
    final AimDirectionMath.LocalAim localAim =
        AimDirectionMath.worldDirectionToLocal(
            bodyPose,
            this.getOrientation(),
            this.getAimLimits(),
            player.getLookAngle(),
            this.aim.getTargetedHorizontal());
    this.aim.setTarget(localAim.horizontal(), localAim.vertical());
    level.playSound(
        null, player.blockPosition(), SoundEvents.SPYGLASS_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
    player.displayClientMessage(
        Component.translatable(
            "message.create_aeronautics_potato_warfare.scope.controlling",
            this.getBlockState().getBlock().getName()),
        true);
    this.sync();
  }

  public void stopControlling(final ServerLevel level, final boolean notify) {
    final UUID previous = this.controllingPlayerId;
    if (previous == null) {
      return;
    }
    this.controllingPlayerId = null;
    this.aimActive = false;
    ScopeControlManager.clear(previous, this);
    final ServerPlayer player = level.getServer().getPlayerList().getPlayer(previous);
    if (player != null) {
      if (notify) {
        player.displayClientMessage(
            Component.translatable(
                "message.create_aeronautics_potato_warfare.scope.stopped_controlling",
                this.getBlockState().getBlock().getName()),
            true);
      }
      level.playSound(
          null,
          player.blockPosition(),
          SoundEvents.SPYGLASS_STOP_USING,
          SoundSource.PLAYERS,
          1.0F,
          1.0F);
    } else {
      level.playSound(
          null,
          this.worldPosition,
          SoundEvents.SPYGLASS_STOP_USING,
          SoundSource.PLAYERS,
          1.0F,
          1.0F);
    }
    this.setChanged();
    this.sync();
  }

  private void tickServer(final ServerLevel level) {
    if (this.controllingPlayerId != null) {
      final ServerPlayer player = this.resolveControllingPlayer(level);
      if (player == null
          || player.isRemoved()
          || !player.isAlive()
          || player.isSpectator()
          || player.isCrouching()
          || SableBodyPose.distanceSqrTo(level, this.worldPosition, player.position(), -1.0F)
              > ScopeGeometry.CONTROL_RANGE_SQR) {
        this.stopControlling(level, player != null);
      } else {
        final Pose3dc bodyPose = SableBodyPose.bodyPose(level, this.worldPosition, -1.0F);
        final AimDirectionMath.LocalAim localAim =
            AimDirectionMath.worldDirectionToLocal(
                bodyPose,
                this.getOrientation(),
                this.getAimLimits(),
                player.getLookAngle(),
                this.aim.getTargetedHorizontal());
        this.aim.setTarget(localAim.horizontal(), localAim.vertical());
        this.aimActive = true;
      }
    }
    this.aim.tick(this.aimActive);
    this.syncAimIfChanged();
  }

  private void tickClient() {
    this.aim.tick(this.aimActive);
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

  private void sync() {
    if (this.level != null && !this.level.isClientSide) {
      this.setChanged();
      this.sendData();
    }
  }

  @Nullable
  private ServerPlayer resolveControllingPlayer(final ServerLevel level) {
    return this.controllingPlayerId == null
        ? null
        : level.getServer().getPlayerList().getPlayer(this.controllingPlayerId);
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
  protected void write(
      final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
    super.write(tag, registries, clientPacket);
    tag.putFloat("TargetedHorizontalRotation", this.aim.getTargetedHorizontal());
    tag.putFloat("TargetedVerticalRotation", this.aim.getTargetedVertical());
    tag.putBoolean("AimActive", this.aimActive);
    final boolean snapAim = this.pendingSnap;
    tag.putBoolean("SnapAim", snapAim);
    if (this.controllingPlayerId != null) {
      tag.putUUID("ControllingPlayer", this.controllingPlayerId);
    }
    if (!clientPacket && this.seatBinding != null) {
      this.seatBinding.writeTo(tag, SEAT_BINDING_TAG, null);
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
    this.controllingPlayerId =
        tag.hasUUID("ControllingPlayer") ? tag.getUUID("ControllingPlayer") : null;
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
    this.seatBinding = SableBlockBinding.readFrom(tag, SEAT_BINDING_TAG, null);
    this.seatBindingNormalizationChecked =
        this.seatBinding == null || this.seatBinding.isRelative();
  }

  @Override
  protected net.minecraft.world.phys.AABB createRenderBoundingBox() {
    return super.createRenderBoundingBox().inflate(0.5, 0.5, 0.5);
  }
}
