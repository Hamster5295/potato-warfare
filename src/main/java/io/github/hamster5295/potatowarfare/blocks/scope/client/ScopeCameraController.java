package io.github.hamster5295.potatowarfare.blocks.scope.client;

import dev.ryanhcode.sable.companion.math.Pose3dc;
import io.github.hamster5295.potatowarfare.aiming.AimDirectionMath;
import io.github.hamster5295.potatowarfare.aiming.AimLimits;
import io.github.hamster5295.potatowarfare.aiming.AimOrientation;
import io.github.hamster5295.potatowarfare.blocks.scope.ScopeAnchor;
import io.github.hamster5295.potatowarfare.blocks.scope.ScopeGeometry;
import io.github.hamster5295.potatowarfare.blocks.scope.ScopeSneakGuard;
import io.github.hamster5295.potatowarfare.blocks.scope.server.ScopeBlockEntity;
import io.github.hamster5295.potatowarfare.integration.sable.SableBodyPose;
import io.github.hamster5295.potatowarfare.network.ScopeControlPayload;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Client-side orchestration for Spyglass Scope sessions, camera input and interaction. */
public final class ScopeCameraController {
  private static final ScopeCameraSession SESSION = new ScopeCameraSession();

  private ScopeCameraController() {}

  public static void markUse(final BlockPos pos) {
    final ClientLevel level = Minecraft.getInstance().level;
    if (level == null) {
      return;
    }
    SESSION.markUse(level, pos);
  }

  public static void handleControlPayload(final ScopeControlPayload payload) {
    if (!payload.active()) {
      if (SESSION.activePos != null && SESSION.activePos.equals(payload.pos())) {
        SESSION.exitOnInput();
      }
      return;
    }

    final Minecraft minecraft = Minecraft.getInstance();
    final LocalPlayer player = minecraft.player;
    if (player == null) {
      return;
    }
    if (minecraft.screen != null) {
      minecraft.setScreen(null);
    }
    if (player.isUsingItem()) {
      player.stopUsingItem();
    }
    SESSION.beginRemote(
        payload.pos(), payload.remote(), payload.targetHorizontal(), payload.targetVertical());
    final ClientLevel level = minecraft.level;
    if (level != null) {
      final ScopeBlockEntity scope = scopeAt(level, SESSION.activePos);
      if (scope != null) {
        syncPlayerAndScope(player, level, SESSION.activePos, scope);
      }
    }
  }

  public static boolean isActive() {
    return SESSION.activePos != null;
  }

  public static boolean isUsingScope(final Player player) {
    return SESSION.activePos != null && player == Minecraft.getInstance().player;
  }

  public static boolean isFirstPersonViewing(final BlockPos pos) {
    return SESSION.activePos != null
        && SESSION.activePos.equals(pos)
        && Minecraft.getInstance().options.getCameraType().isFirstPerson();
  }

  public static void onClientTick(final ClientTickEvent.Pre event) {
    final Minecraft minecraft = Minecraft.getInstance();
    final LocalPlayer player = minecraft.player;
    final ClientLevel level = minecraft.level;
    if (player == null || level == null) {
      SESSION.clear();
      return;
    }

    if (SESSION.activePos != null) {
      final BlockPos activePos = SESSION.activePos;
      final ScopeBlockEntity scope = scopeAt(level, activePos);
      if (scope == null || !scope.isControlledBy(player.getUUID())) {
        if (SESSION.activationGraceTicks > 0) {
          SESSION.activationGraceTicks--;
          if (scope != null) {
            syncPlayerAndScope(player, level, activePos, scope);
          }
        } else {
          SESSION.loseActive();
        }
      } else if (player.isShiftKeyDown()
          || player.isCrouching()
          || (!SESSION.remoteControl
              && SableBodyPose.distanceSqrTo(level, activePos, player.position(), -1.0F)
                  > ScopeGeometry.CONTROL_RANGE_SQR)) {
        if (player.isShiftKeyDown() || player.isCrouching()) {
          ScopeSneakGuard.consumeShift(player);
        }
        SESSION.exitOnInput();
        return;
      } else {
        SESSION.activationGraceTicks = 0;
        syncPlayerAndScope(player, level, activePos, scope);
      }
    }

    if (SESSION.activePos == null && SESSION.candidatePos != null) {
      if (SESSION.isCandidateExpired(level)) {
        SESSION.candidatePos = null;
        return;
      }
      final BlockPos candidatePos = SESSION.candidatePos;
      final ScopeBlockEntity scope = scopeAt(level, candidatePos);
      if (scope != null && scope.isControlledBy(player.getUUID())) {
        SESSION.beginLocal(candidatePos);
        initializeLocalAim(player, level, SESSION.activePos, scope);
        syncPlayerAndScope(player, level, SESSION.activePos, scope);
      }
    }
  }

  public static void onRenderHand(final RenderHandEvent event) {
    if (isActive()) {
      event.setCanceled(true);
    }
  }

  public static void onMouseScroll(final InputEvent.MouseScrollingEvent event) {
    ScopeZoomController.onMouseScroll(SESSION, event);
  }

  public static void onComputeFov(final ViewportEvent.ComputeFov event) {
    ScopeZoomController.onComputeFov(SESSION, event);
  }

  public static void onComputeCameraAngles(final ViewportEvent.ComputeCameraAngles event) {
    if (SESSION.activePos == null) {
      return;
    }
    final ScopeCameraPose pose = activePose((float) event.getPartialTick());
    if (pose != null) {
      event.setYaw(pose.yaw());
      event.setPitch(pose.pitch());
      event.setRoll(0.0F);
    }
  }

  public static boolean handlePlayerTurn(
      final LocalPlayer player, final double yRotDelta, final double xRotDelta) {
    if (SESSION.activePos == null) {
      return false;
    }
    final ClientLevel level = Minecraft.getInstance().level;
    if (level == null) {
      SESSION.clear();
      return false;
    }
    final BlockPos activePos = SESSION.activePos;
    final ScopeBlockEntity scope = scopeAt(level, activePos);
    if (scope == null
        || (!scope.isControlledBy(player.getUUID()) && SESSION.activationGraceTicks <= 0)) {
      SESSION.loseActive();
      return false;
    }

    final float yawDelta = (float) yRotDelta * 0.15F;
    final float pitchDelta = (float) xRotDelta * 0.15F;
    final float desiredYaw = player.getYRot() + yawDelta;
    final float desiredPitch = Mth.clamp(player.getXRot() + pitchDelta, -90.0F, 90.0F);
    final Vec3 desiredWorldLook = AimDirectionMath.playerLook(desiredYaw, desiredPitch);
    final Pose3dc logicalPose = SableBodyPose.bodyPose(level, activePos, -1.0F);
    final AimOrientation orientation = scope.getOrientation();
    final AimLimits limits = scope.getAimLimits();
    final AimDirectionMath.LocalAim localAim =
        AimDirectionMath.worldDirectionToLocal(
            logicalPose, orientation, limits, desiredWorldLook, SESSION.aimHorizontal);
    SESSION.aimHorizontal = localAim.horizontal();
    SESSION.aimVertical = localAim.vertical();
    applyAimToPlayer(player, level, activePos, scope);
    return true;
  }

  private static void initializeLocalAim(
      final LocalPlayer player,
      final ClientLevel level,
      final BlockPos pos,
      final ScopeBlockEntity scope) {
    final Pose3dc logicalPose = SableBodyPose.bodyPose(level, pos, -1.0F);
    final AimDirectionMath.LocalAim localAim =
        AimDirectionMath.worldDirectionToLocal(
            logicalPose, scope.getOrientation(), scope.getAimLimits(), player.getLookAngle(), 0.0F);
    SESSION.aimHorizontal = localAim.horizontal();
    SESSION.aimVertical = localAim.vertical();
  }

  private static void syncPlayerAndScope(
      final LocalPlayer player,
      final ClientLevel level,
      final BlockPos pos,
      final ScopeBlockEntity scope) {
    applyAimToPlayer(player, level, pos, scope);
  }

  private static void applyAimToPlayer(
      final LocalPlayer player,
      final ClientLevel level,
      final BlockPos pos,
      final ScopeBlockEntity scope) {
    scope.setClientAimLocal(SESSION.aimHorizontal, SESSION.aimVertical);
    final Pose3dc logicalPose = SableBodyPose.bodyPose(level, pos, -1.0F);
    final Vec3 worldDirection =
        AimDirectionMath.localAimToWorldDirection(
            logicalPose, scope.getOrientation(), SESSION.aimHorizontal, SESSION.aimVertical);
    setPlayerRotation(
        player,
        AimDirectionMath.toPlayerYaw(worldDirection),
        AimDirectionMath.toPlayerPitch(worldDirection));
  }

  private static void setPlayerRotation(
      final LocalPlayer player, final float yaw, final float pitch) {
    final float yawDiff = Mth.wrapDegrees(yaw - player.getYRot());
    final float pitchDiff = pitch - player.getXRot();
    player.setYRot(yaw);
    player.setXRot(pitch);
    player.yRotO += yawDiff;
    player.xRotO += pitchDiff;
  }

  @Nullable
  public static ScopeCameraPose activePose(final float partialTicks) {
    return activePose(partialTicks, ScopeAnchor.OBJECTIVE);
  }

  @Nullable
  public static ScopeCameraPose activePose(final float partialTicks, final ScopeAnchor anchor) {
    if (SESSION.activePos == null) {
      return null;
    }
    final ClientLevel level = Minecraft.getInstance().level;
    if (level == null) {
      return null;
    }
    return ScopeCameraPose.compute(level, SESSION.activePos, partialTicks, anchor);
  }

  public static boolean pick(final float partialTicks) {
    final Minecraft minecraft = Minecraft.getInstance();
    final LocalPlayer player = minecraft.player;
    final ClientLevel level = minecraft.level;
    if (player == null || level == null || SESSION.activePos == null) {
      return false;
    }
    return ScopePickHandler.pick(minecraft, player, level, SESSION.activePos, partialTicks);
  }

  @Nullable
  static ScopeBlockEntity scopeAt(final ClientLevel level, final BlockPos pos) {
    return level.getBlockEntity(pos) instanceof ScopeBlockEntity scope ? scope : null;
  }
}
