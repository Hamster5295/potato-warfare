package io.github.hamster5295.potatowarfare.client.content.blocks.scope;

import dev.ryanhcode.sable.companion.math.Pose3dc;
import io.github.hamster5295.potatowarfare.common.aiming.AimDirectionMath;
import io.github.hamster5295.potatowarfare.common.aiming.AimLimits;
import io.github.hamster5295.potatowarfare.common.aiming.AimOrientation;
import io.github.hamster5295.potatowarfare.content.blocks.scope.ScopeBlockEntity;
import io.github.hamster5295.potatowarfare.content.blocks.scope.ScopeGeometry;
import io.github.hamster5295.potatowarfare.content.blocks.scope.ScopeSneakGuard;
import io.github.hamster5295.potatowarfare.integration.sable.SableBodyPose;
import io.github.hamster5295.potatowarfare.network.ScopeControlPayload;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Client-side state, camera pose, input clamping and picking for the Spyglass Scope. */
public final class ScopeCameraController {
  private static final int CANDIDATE_TIMEOUT_TICKS = 40;

  @Nullable private static BlockPos candidatePos;
  private static long candidateExpireGameTime;
  @Nullable private static BlockPos activePos;
  private static float clientAimHorizontal;
  private static float clientAimVertical;
  private static double zoom = ScopeZoom.MIN_ZOOM;
  private static boolean remoteControl;
  private static int activationGraceTicks;

  private ScopeCameraController() {}

  public record ScopePose(Vec3 eyePosition, float yaw, float pitch, Vec3 lookVector) {}

  public static void markUse(final BlockPos pos) {
    final ClientLevel level = Minecraft.getInstance().level;
    if (level == null) {
      return;
    }
    candidatePos = pos.immutable();
    candidateExpireGameTime = level.getGameTime() + CANDIDATE_TIMEOUT_TICKS;
  }

  public static void handleControlPayload(final ScopeControlPayload payload) {
    if (!payload.active()) {
      if (activePos != null && activePos.equals(payload.pos())) {
        activePos = null;
        candidatePos = null;
        remoteControl = false;
        activationGraceTicks = 0;
        zoom = ScopeZoom.MIN_ZOOM;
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
    candidatePos = null;
    activePos = payload.pos().immutable();
    remoteControl = payload.remote();
    activationGraceTicks = 20;
    zoom = ScopeZoom.MIN_ZOOM;
    clientAimHorizontal = payload.targetHorizontal();
    clientAimVertical = payload.targetVertical();
    final ClientLevel level = minecraft.level;
    if (level != null) {
      final ScopeBlockEntity scope = scopeAt(level, activePos);
      if (scope != null) {
        syncPlayerAndScope(player, level, activePos, scope);
      }
    }
  }

  public static boolean isActive() {
    return activePos != null;
  }

  public static boolean isUsingScope(final Player player) {
    return activePos != null && player == Minecraft.getInstance().player;
  }

  public static boolean isFirstPersonViewing(final BlockPos pos) {
    return activePos != null
        && activePos.equals(pos)
        && Minecraft.getInstance().options.getCameraType().isFirstPerson();
  }

  public static void onClientTick(final ClientTickEvent.Pre event) {
    final Minecraft minecraft = Minecraft.getInstance();
    final LocalPlayer player = minecraft.player;
    final ClientLevel level = minecraft.level;
    if (player == null || level == null) {
      clear();
      return;
    }

    if (activePos != null) {
      final ScopeBlockEntity scope = scopeAt(level, activePos);
      if (scope == null || !scope.isControlledBy(player.getUUID())) {
        if (activationGraceTicks > 0) {
          activationGraceTicks--;
          if (scope != null) {
            syncPlayerAndScope(player, level, activePos, scope);
          }
        } else {
          activePos = null;
          remoteControl = false;
          zoom = ScopeZoom.MIN_ZOOM;
        }
      } else if (player.isShiftKeyDown()
          || player.isCrouching()
          || (!remoteControl
              && SableBodyPose.distanceSqrTo(level, activePos, player.position(), -1.0F)
                  > ScopeGeometry.CONTROL_RANGE_SQR)) {
        if (player.isShiftKeyDown() || player.isCrouching()) {
          ScopeSneakGuard.consumeShift(player);
        }
        activePos = null;
        candidatePos = null;
        remoteControl = false;
        activationGraceTicks = 0;
        zoom = ScopeZoom.MIN_ZOOM;
        return;
      } else {
        activationGraceTicks = 0;
        syncPlayerAndScope(player, level, activePos, scope);
      }
    }

    if (activePos == null && candidatePos != null) {
      if (level.getGameTime() > candidateExpireGameTime) {
        candidatePos = null;
        return;
      }
      final ScopeBlockEntity scope = scopeAt(level, candidatePos);
      if (scope != null && scope.isControlledBy(player.getUUID())) {
        activePos = candidatePos;
        candidatePos = null;
        remoteControl = false;
        activationGraceTicks = 0;
        zoom = ScopeZoom.MIN_ZOOM;
        initializeLocalAim(player, level, activePos, scope);
        syncPlayerAndScope(player, level, activePos, scope);
      }
    }
  }

  public static void onRenderHand(final RenderHandEvent event) {
    if (isActive()) {
      event.setCanceled(true);
    }
  }

  public static void onMouseScroll(final InputEvent.MouseScrollingEvent event) {
    if (activePos == null) {
      return;
    }
    event.setCanceled(true);
    final double nextZoom = ScopeZoom.applyScroll(zoom, event.getScrollDeltaY());
    if (nextZoom == zoom) {
      return;
    }
    final boolean zoomedIn = nextZoom > zoom;
    zoom = nextZoom;
    final LocalPlayer player = Minecraft.getInstance().player;
    if (player != null) {
      player.playSound(
          zoomedIn ? SoundEvents.SPYGLASS_USE : SoundEvents.SPYGLASS_STOP_USING, 1.0F, 1.0F);
    }
  }

  public static void onComputeFov(final ViewportEvent.ComputeFov event) {
    if (activePos != null) {
      event.setFOV(event.getFOV() / zoom);
    }
  }

  public static void onComputeCameraAngles(final ViewportEvent.ComputeCameraAngles event) {
    if (activePos == null) {
      return;
    }
    final ScopePose pose = activePose((float) event.getPartialTick());
    if (pose != null) {
      event.setYaw(pose.yaw());
      event.setPitch(pose.pitch());
      event.setRoll(0.0F);
    }
  }

  public static boolean handlePlayerTurn(
      final LocalPlayer player, final double yRotDelta, final double xRotDelta) {
    if (activePos == null) {
      return false;
    }
    final ClientLevel level = Minecraft.getInstance().level;
    if (level == null) {
      clear();
      return false;
    }
    final ScopeBlockEntity scope = scopeAt(level, activePos);
    if (scope == null || (!scope.isControlledBy(player.getUUID()) && activationGraceTicks <= 0)) {
      activePos = null;
      remoteControl = false;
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
            logicalPose, orientation, limits, desiredWorldLook, clientAimHorizontal);
    clientAimHorizontal = localAim.horizontal();
    clientAimVertical = localAim.vertical();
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
    clientAimHorizontal = localAim.horizontal();
    clientAimVertical = localAim.vertical();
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
    scope.setClientAimLocal(clientAimHorizontal, clientAimVertical);
    final Pose3dc logicalPose = SableBodyPose.bodyPose(level, pos, -1.0F);
    final Vec3 worldDirection =
        AimDirectionMath.localAimToWorldDirection(
            logicalPose, scope.getOrientation(), clientAimHorizontal, clientAimVertical);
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
  public static ScopePose activePose(final float partialTicks) {
    if (activePos == null) {
      return null;
    }
    final Minecraft minecraft = Minecraft.getInstance();
    final ClientLevel level = minecraft.level;
    if (level == null) {
      return null;
    }
    final ScopeBlockEntity scope = scopeAt(level, activePos);
    if (scope == null) {
      return null;
    }
    final AimOrientation orientation = scope.getOrientation();
    final float horizontal = scope.getRenderHorizontal(partialTicks);
    final float vertical = scope.getRenderVertical(partialTicks);
    final Pose3dc renderPose = SableBodyPose.bodyPose(level, activePos, partialTicks);
    final Vec3 eye =
        ScopeGeometry.eyeWorldPosition(
            level, activePos, orientation, horizontal, vertical, partialTicks);
    final Vec3 worldDirection =
        AimDirectionMath.localAimToWorldDirection(renderPose, orientation, horizontal, vertical);
    return new ScopePose(
        eye,
        AimDirectionMath.toPlayerYaw(worldDirection),
        AimDirectionMath.toPlayerPitch(worldDirection),
        worldDirection);
  }

  public static boolean pick(final float partialTicks) {
    final Minecraft minecraft = Minecraft.getInstance();
    final LocalPlayer player = minecraft.player;
    final ClientLevel level = minecraft.level;
    if (player == null || level == null || activePos == null) {
      return false;
    }
    final ScopePose pose = activePose(partialTicks);
    if (pose == null) {
      return false;
    }
    final double blockRange = player.blockInteractionRange();
    final double entityRange = player.entityInteractionRange();
    final double maxRange = Math.max(blockRange, entityRange);
    final Vec3 eye = pose.eyePosition();
    final Vec3 end = eye.add(pose.lookVector().scale(maxRange));
    final BlockHitResult blockHit =
        level.clip(
            new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
    double blockDistanceSq =
        blockHit.getType() == HitResult.Type.MISS
            ? maxRange * maxRange
            : blockHit.getLocation().distanceToSqr(eye);
    final AABB searchBox = new AABB(eye, end).inflate(1.0, 1.0, 1.0);
    final EntityHitResult entityHit =
        net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(
            player,
            eye,
            end,
            searchBox,
            entity -> !entity.isSpectator() && entity.isPickable(),
            maxRange * maxRange);
    final HitResult result;
    if (entityHit != null && entityHit.getLocation().distanceToSqr(eye) < blockDistanceSq) {
      result = filterHit(entityHit, eye, entityRange);
    } else {
      result = filterHit(blockHit, eye, blockRange);
    }
    minecraft.hitResult = result;
    minecraft.crosshairPickEntity =
        result instanceof EntityHitResult entityResult ? entityResult.getEntity() : null;
    return true;
  }

  private static HitResult filterHit(
      final HitResult hitResult, final Vec3 origin, final double range) {
    if (hitResult.getType() == HitResult.Type.MISS) {
      return hitResult;
    }
    final Vec3 location = hitResult.getLocation();
    if (!location.closerThan(origin, range)) {
      return BlockHitResult.miss(
          location,
          net.minecraft.core.Direction.getNearest(
              location.x - origin.x, location.y - origin.y, location.z - origin.z),
          BlockPos.containing(location));
    }
    return hitResult;
  }

  private static void clear() {
    candidatePos = null;
    activePos = null;
    remoteControl = false;
    activationGraceTicks = 0;
    zoom = ScopeZoom.MIN_ZOOM;
  }

  @Nullable
  private static ScopeBlockEntity scopeAt(final ClientLevel level, final BlockPos pos) {
    return level.getBlockEntity(pos) instanceof ScopeBlockEntity scope ? scope : null;
  }
}
