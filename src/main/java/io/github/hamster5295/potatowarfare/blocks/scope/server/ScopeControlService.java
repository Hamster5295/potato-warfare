package io.github.hamster5295.potatowarfare.blocks.scope.server;

import io.github.hamster5295.potatowarfare.blocks.scope.ScopeGeometry;
import io.github.hamster5295.potatowarfare.blocks.scope.ScopeSneakGuard;
import io.github.hamster5295.potatowarfare.integration.sable.SableBodyPose;
import io.github.hamster5295.potatowarfare.network.ScopeControlPayload;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.PacketDistributor;

/** Manages player scope control sessions, redstone activation and release paths. */
final class ScopeControlService {
  private static final int REMOTE_SNAP_TICKS = 3;

  private final ScopeBlockEntity scope;
  @Nullable private UUID controllingPlayerId;
  private boolean remoteControl;
  private int remoteSnapTicks;

  ScopeControlService(final ScopeBlockEntity scope) {
    this.scope = scope;
  }

  void toggleControl(final ServerPlayer player) {
    if (!(this.scope.getLevel() instanceof ServerLevel level)) {
      return;
    }
    if (this.controllingPlayerId != null && this.controllingPlayerId.equals(player.getUUID())) {
      this.stopControlling(level, true);
      return;
    }
    if (this.controllingPlayerId != null && this.resolveControllingPlayer(level) != null) {
      return;
    }
    if (SableBodyPose.distanceSqrTo(level, this.scope.getBlockPos(), player.position(), -1.0F)
        > ScopeGeometry.CONTROL_RANGE_SQR) {
      player.displayClientMessage(
          Component.translatable("message.create_aeronautics_potato_warfare.scope.too_far_away"),
          true);
      return;
    }

    ScopeControlManager.begin(level, player, this.scope.getBlockPos());
    this.controllingPlayerId = player.getUUID();
    this.scope.setAimActiveInternal(true);
    this.remoteControl = false;
    this.remoteSnapTicks = 0;
    this.scope.aimAtLook(level, SableBodyPose.entityLookWorld(player));
    level.playSound(
        null, player.blockPosition(), SoundEvents.SPYGLASS_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
    player.displayClientMessage(
        Component.translatable(
            "message.create_aeronautics_potato_warfare.scope.controlling",
            this.scope.getBlockState().getBlock().getName()),
        true);
    this.scope.sync();
    this.sendControlPayload(player, true);
  }

  void tickServer(final ServerLevel level) {
    if (this.controllingPlayerId != null) {
      final ServerPlayer player = this.resolveControllingPlayer(level);
      final boolean shiftExit = player != null && (player.isShiftKeyDown() || player.isCrouching());
      if (player == null
          || player.hasDisconnected()
          || player.isRemoved()
          || !player.isAlive()
          || player.isSpectator()
          || player.level() != level
          || shiftExit
          || (!this.remoteControl
              && SableBodyPose.distanceSqrTo(
                      level, this.scope.getBlockPos(), player.position(), -1.0F)
                  > ScopeGeometry.CONTROL_RANGE_SQR)) {
        if (player != null && shiftExit) {
          ScopeSneakGuard.consumeShift(player);
        }
        this.stopControlling(level, player != null && !player.hasDisconnected());
      } else {
        if (this.remoteControl && this.remoteSnapTicks > 0) {
          this.remoteSnapTicks--;
        } else {
          this.scope.aimAtLook(level, SableBodyPose.entityLookWorld(player));
        }
        this.scope.setAimActiveInternal(true);
      }
    }
  }

  void onRedstoneRisingEdge(final ServerLevel level, final ScopeActivationRules rules) {
    final ServerPlayer player = rules.findSeatedPlayer(level);
    if (player == null) {
      return;
    }
    if (this.controllingPlayerId != null && this.controllingPlayerId.equals(player.getUUID())) {
      this.stopControlling(level, true);
      return;
    }
    if (this.controllingPlayerId != null) {
      this.stopControlling(level, false);
    }
    this.forceActivate(level, player);
  }

  public void stopControlling(final ServerLevel level, final boolean notify) {
    final UUID previous = this.controllingPlayerId;
    if (previous == null) {
      return;
    }
    this.controllingPlayerId = null;
    this.scope.setAimActiveInternal(false);
    this.remoteControl = false;
    this.remoteSnapTicks = 0;
    ScopeControlManager.clear(previous, this.scope);
    final ServerPlayer player = level.getServer().getPlayerList().getPlayer(previous);
    final boolean online = player != null && !player.hasDisconnected();
    if (online) {
      if (notify) {
        player.displayClientMessage(
            Component.translatable(
                "message.create_aeronautics_potato_warfare.scope.stopped_controlling",
                this.scope.getBlockState().getBlock().getName()),
            true);
      }
      level.playSound(
          null,
          player.blockPosition(),
          SoundEvents.SPYGLASS_STOP_USING,
          SoundSource.PLAYERS,
          1.0F,
          1.0F);
      this.sendControlPayload(player, false);
    } else {
      level.playSound(
          null,
          this.scope.getBlockPos(),
          SoundEvents.SPYGLASS_STOP_USING,
          SoundSource.PLAYERS,
          1.0F,
          1.0F);
    }
    this.scope.setChanged();
    this.scope.sync();
  }

  /** Releases control immediately when the controlling player disconnects. */
  public void releaseControlOnLogout(final ServerLevel level) {
    if (this.controllingPlayerId == null) {
      return;
    }
    ScopeControlManager.clear(this.controllingPlayerId, this.scope);
    this.controllingPlayerId = null;
    this.scope.setAimActiveInternal(false);
    this.remoteControl = false;
    this.remoteSnapTicks = 0;
    level.playSound(
        null,
        this.scope.getBlockPos(),
        SoundEvents.SPYGLASS_STOP_USING,
        SoundSource.PLAYERS,
        1.0F,
        1.0F);
    this.scope.setChanged();
    this.scope.sync();
  }

  void releaseOnChunkUnloaded() {
    if (this.controllingPlayerId != null) {
      ScopeControlManager.clear(this.controllingPlayerId, this.scope);
      this.controllingPlayerId = null;
      this.scope.setAimActiveInternal(false);
      this.remoteControl = false;
      this.remoteSnapTicks = 0;
    }
  }

  @Nullable
  UUID getControllingPlayerId() {
    return this.controllingPlayerId;
  }

  boolean isControlledBy(final UUID playerId) {
    return playerId.equals(this.controllingPlayerId);
  }

  boolean isRemoteControl() {
    return this.remoteControl;
  }

  void write(final CompoundTag tag) {
    tag.putBoolean("RemoteControl", this.remoteControl);
    if (this.controllingPlayerId != null) {
      tag.putUUID("ControllingPlayer", this.controllingPlayerId);
    }
  }

  void read(final CompoundTag tag) {
    this.controllingPlayerId =
        tag.hasUUID("ControllingPlayer") ? tag.getUUID("ControllingPlayer") : null;
    this.remoteControl = tag.getBoolean("RemoteControl");
  }

  private void forceActivate(final ServerLevel level, final ServerPlayer player) {
    if (player.hasDisconnected() || !player.isAlive() || player.isSpectator()) {
      return;
    }
    player.closeContainer();
    if (player.isUsingItem()) {
      player.stopUsingItem();
    }
    if (player.isSleeping()) {
      player.stopSleeping();
    }
    ScopeControlManager.begin(level, player, this.scope.getBlockPos());
    this.controllingPlayerId = player.getUUID();
    this.scope.setAimActiveInternal(true);
    this.remoteControl = true;
    this.remoteSnapTicks = REMOTE_SNAP_TICKS;
    level.playSound(
        null, player.blockPosition(), SoundEvents.SPYGLASS_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
    player.displayClientMessage(
        Component.translatable(
            "message.create_aeronautics_potato_warfare.scope.controlling",
            this.scope.getBlockState().getBlock().getName()),
        true);
    this.scope.sync();
    this.sendControlPayload(player, true);
  }

  private void sendControlPayload(final ServerPlayer player, final boolean active) {
    if (player.hasDisconnected()) {
      return;
    }
    PacketDistributor.sendToPlayer(
        player,
        new ScopeControlPayload(
            this.scope.getBlockPos(),
            active,
            this.remoteControl,
            this.scope.getTargetedHorizontal(),
            this.scope.getTargetedVertical()));
  }

  @Nullable
  private ServerPlayer resolveControllingPlayer(final ServerLevel level) {
    return this.controllingPlayerId == null
        ? null
        : level.getServer().getPlayerList().getPlayer(this.controllingPlayerId);
  }
}
