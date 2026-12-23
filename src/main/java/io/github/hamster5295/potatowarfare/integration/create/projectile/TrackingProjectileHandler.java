package io.github.hamster5295.potatowarfare.integration.create.projectile;

import com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import io.github.hamster5295.potatowarfare.content.items.ammo.AmmoBehavior;
import io.github.hamster5295.potatowarfare.content.items.ammo.AmmoComponents;
import io.github.hamster5295.potatowarfare.integration.sable.SableProjectileRaycast;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Acquires launch-time tracking targets and steers tracking projectiles on the server. */
@EventBusSubscriber(modid = PotatoWarfareMod.MODID)
public final class TrackingProjectileHandler {
  private static final Map<UUID, SableProjectileRaycast.TrackingTarget> TARGETS = new HashMap<>();

  private TrackingProjectileHandler() {}

  public static void initialize(
      final ServerLevel level,
      final PotatoProjectileEntity projectile,
      @Nullable final SubLevel sourceBody,
      final AmmoBehavior behavior) {
    if (!behavior.tracking()) {
      return;
    }
    projectile.accelerationPower = 0.0;
    final Vec3 direction = projectile.getDeltaMovement();
    if (direction.lengthSqr() < 1.0E-6) {
      return;
    }
    final SableProjectileRaycast.TrackingTarget target =
        SableProjectileRaycast.findTarget(
            level,
            projectile,
            projectile.position(),
            direction,
            behavior.trackingRange(),
            projectile.getOwner(),
            sourceBody);
    if (target != null) {
      TARGETS.put(projectile.getUUID(), target);
      logLockOn(projectile, target);
    }
  }

  private static void logLockOn(
      final PotatoProjectileEntity projectile, final SableProjectileRaycast.TrackingTarget target) {
    final Vec3 targetPosition = target.worldPosition();
    final String targetName =
        target.entity() != null ? target.entity().getName().getString() : "Sable sub-level";
    final double distance =
        targetPosition != null ? projectile.position().distanceTo(targetPosition) : 0.0;
    final String message =
        projectile.getItem().getHoverName().getString()
            + " locked onto "
            + targetName
            + " ("
            + Math.round(distance * 10.0) / 10.0
            + " blocks)";
    PotatoWarfareMod.LOGGER.info("[Tracking] {}", message);
    if (projectile.getOwner() instanceof ServerPlayer player) {
      player.sendSystemMessage(Component.literal(message).withStyle(ChatFormatting.GOLD));
    }
  }

  @SubscribeEvent
  public static void onEntityTick(final EntityTickEvent.Pre event) {
    final Entity entity = event.getEntity();
    if (!(entity instanceof PotatoProjectileEntity projectile) || entity.level().isClientSide()) {
      return;
    }
    if (!(entity.level() instanceof ServerLevel level)) {
      return;
    }

    final AmmoBehavior behavior = AmmoComponents.behavior(projectile.getItem());
    if (behavior.tracking()
        || (projectile.getProjectileType() != null
            && projectile.getProjectileType().gravityMultiplier() == 0.0F)) {
      projectile.accelerationPower = 0.0;
    }

    final UUID id = projectile.getUUID();
    final SableProjectileRaycast.TrackingTarget target = TARGETS.get(id);
    if (target == null) {
      return;
    }
    if (projectile.getStuckEntity() != null) {
      TARGETS.remove(id);
      return;
    }

    final Vec3 targetWorld = target.worldPosition();
    if (targetWorld == null) {
      TARGETS.remove(id);
      return;
    }

    final Vec3 projectilePos = projectile.position();
    final SubLevel projectileBody = Sable.HELPER.getContaining(level, projectilePos);
    final Vec3 targetInProjectileSpace =
        projectileBody != null
            ? projectileBody.logicalPose().transformPositionInverse(targetWorld)
            : targetWorld;
    final Vec3 desired = targetInProjectileSpace.subtract(projectilePos);
    final Vec3 delta = projectile.getDeltaMovement();
    final double speed = delta.length();
    if (speed < 1.0E-4 || desired.lengthSqr() < 1.0E-6) {
      return;
    }

    final Vec3 currentDirection = delta.scale(1.0 / speed);
    final Vec3 desiredDirection = desired.normalize();
    Vec3 newDirection = currentDirection.lerp(desiredDirection, behavior.trackingTurnRate());
    if (newDirection.lengthSqr() < 1.0E-6) {
      newDirection = desiredDirection;
    }
    projectile.setDeltaMovement(newDirection.normalize().scale(speed));
    projectile.hasImpulse = true;
  }

  @SubscribeEvent
  public static void onEntityLeaveLevel(final EntityLeaveLevelEvent event) {
    if (event.getEntity() instanceof PotatoProjectileEntity projectile) {
      TARGETS.remove(projectile.getUUID());
    }
  }
}
