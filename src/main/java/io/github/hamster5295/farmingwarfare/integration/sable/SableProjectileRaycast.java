package io.github.hamster5295.farmingwarfare.integration.sable;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.mixinterface.clip_overwrite.ClipContextExtension;
import dev.ryanhcode.sable.sublevel.SubLevel;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Sable-aware launch raycast used to acquire tracking targets while ignoring the source body. */
public final class SableProjectileRaycast {
  public record TrackingTarget(@Nullable Entity entity, @Nullable SubLevel body, Vec3 localPoint) {
    public static TrackingTarget ofEntity(final Entity entity) {
      return new TrackingTarget(entity, null, Vec3.ZERO);
    }

    public static TrackingTarget ofBody(final SubLevel body, final Vec3 localPoint) {
      return new TrackingTarget(null, body, localPoint);
    }

    @Nullable
    public Vec3 worldPosition() {
      if (this.entity != null) {
        if (this.entity.isRemoved() || !this.entity.isAlive()) {
          return null;
        }
        return this.entity.position().add(0.0, this.entity.getBbHeight() * 0.5, 0.0);
      }
      if (this.body != null) {
        if (this.body.isRemoved()) {
          return null;
        }
        return this.body.logicalPose().transformPosition(this.localPoint);
      }
      return null;
    }
  }

  private SableProjectileRaycast() {}

  @Nullable
  public static SubLevel sourceBody(final Level level, final Entity entity) {
    SubLevel body = Sable.HELPER.getContaining(entity);
    if (body == null) {
      body = Sable.HELPER.getTrackingSubLevel(entity);
    }
    if (body == null) {
      body = Sable.HELPER.getVehicleSubLevel(entity);
    }
    return body;
  }

  @Nullable
  public static SubLevel sourceBody(final Level level, final BlockEntity blockEntity) {
    SubLevel body = Sable.HELPER.getContaining(blockEntity);
    if (body == null) {
      body = Sable.HELPER.getContaining(level, blockEntity.getBlockPos());
    }
    return body;
  }

  @Nullable
  public static TrackingTarget findTarget(
      final Level level,
      final Entity projectile,
      final Vec3 origin,
      final Vec3 direction,
      final double range,
      @Nullable final Entity owner,
      @Nullable final SubLevel sourceBody) {
    if (direction.lengthSqr() < 1.0E-6) {
      return null;
    }
    final Vec3 end = origin.add(direction.normalize().scale(range));

    final ClipContext clipContext =
        new ClipContext(
            origin,
            end,
            ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE,
            CollisionContext.empty());
    if (sourceBody != null && clipContext instanceof ClipContextExtension extension) {
      extension.sable$setIgnoredSubLevel(sourceBody);
    }
    final BlockHitResult blockHit = level.clip(clipContext);

    double blockDistanceSq = Double.MAX_VALUE;
    SubLevel hitBody = null;
    Vec3 bodyLocalPoint = null;
    if (blockHit.getType() != HitResult.Type.MISS) {
      hitBody = Sable.HELPER.getContaining(level, blockHit.getBlockPos());
      if (hitBody == null) {
        hitBody = Sable.HELPER.getContaining(level, blockHit.getLocation());
      }
      if (hitBody == sourceBody) {
        hitBody = null;
      }
      if (hitBody != null) {
        bodyLocalPoint = blockHit.getLocation();
        final Vec3 worldHit = hitBody.logicalPose().transformPosition(bodyLocalPoint);
        blockDistanceSq = origin.distanceToSqr(worldHit);
      } else {
        blockDistanceSq = origin.distanceToSqr(blockHit.getLocation());
      }
    }

    final AABB searchBox = new AABB(origin, end).inflate(1.0);
    final EntityHitResult entityHit =
        net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(
            projectile,
            origin,
            end,
            searchBox,
            candidate -> {
              if (candidate == owner || candidate == projectile) {
                return false;
              }
              if (!candidate.isAlive() || candidate.isSpectator() || !candidate.isPickable()) {
                return false;
              }
              if (candidate
                  instanceof
                  com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity) {
                return false;
              }
              if (sourceBody != null) {
                SubLevel candidateBody = Sable.HELPER.getContaining(candidate);
                if (candidateBody == null) {
                  candidateBody = Sable.HELPER.getTrackingSubLevel(candidate);
                }
                if (candidateBody == sourceBody) {
                  return false;
                }
              }
              return true;
            },
            0.3);

    double entityDistanceSq = Double.MAX_VALUE;
    if (entityHit != null) {
      entityDistanceSq =
          Sable.HELPER.distanceSquaredWithSubLevels(level, origin, entityHit.getLocation());
    }

    if (entityHit != null && entityDistanceSq <= blockDistanceSq) {
      return TrackingTarget.ofEntity(entityHit.getEntity());
    }
    if (hitBody != null && bodyLocalPoint != null) {
      return TrackingTarget.ofBody(hitBody, bodyLocalPoint);
    }
    return null;
  }
}
