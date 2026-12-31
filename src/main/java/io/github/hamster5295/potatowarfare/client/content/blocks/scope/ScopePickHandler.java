package io.github.hamster5295.potatowarfare.client.content.blocks.scope;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Performs block and entity picking along the active Spyglass Scope's optical axis. */
final class ScopePickHandler {
  private ScopePickHandler() {}

  static boolean pick(
      final Minecraft minecraft,
      final LocalPlayer player,
      final ClientLevel level,
      final BlockPos activePos,
      final float partialTicks) {
    final ScopeCameraPose pose = ScopeCameraPose.compute(level, activePos, partialTicks);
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
    final double blockDistanceSq =
        blockHit.getType() == HitResult.Type.MISS
            ? maxRange * maxRange
            : blockHit.getLocation().distanceToSqr(eye);
    final AABB searchBox = new AABB(eye, end).inflate(1.0, 1.0, 1.0);
    final EntityHitResult entityHit =
        ProjectileUtil.getEntityHitResult(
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
          Direction.getNearest(location.x - origin.x, location.y - origin.y, location.z - origin.z),
          BlockPos.containing(location));
    }
    return hitResult;
  }
}
