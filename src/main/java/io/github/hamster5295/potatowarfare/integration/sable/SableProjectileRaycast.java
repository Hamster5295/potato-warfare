package io.github.hamster5295.potatowarfare.integration.sable;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.mixinterface.clip_overwrite.ClipContextExtension;
import dev.ryanhcode.sable.sublevel.SubLevel;
import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Sable-aware launch raycast used to acquire tracking targets while ignoring the source body. */
public final class SableProjectileRaycast {
  private static final double ENTITY_HIT_INFLATION = 0.3;
  private static final double RAY_OFFSET = 0.75;
  private static final double[][] AIM_OFFSETS = {
    {0.0, 0.0},
    {RAY_OFFSET, 0.0},
    {-RAY_OFFSET, 0.0},
    {0.0, RAY_OFFSET},
    {0.0, -RAY_OFFSET},
    {RAY_OFFSET, RAY_OFFSET},
    {-RAY_OFFSET, RAY_OFFSET},
    {RAY_OFFSET, -RAY_OFFSET},
    {-RAY_OFFSET, -RAY_OFFSET},
  };

  private record RayHit(TrackingTarget target, double distanceSq) {}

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

  public static boolean intersectsSourceBody(
      final Level level,
      final SubLevel body,
      final Vec3 localOrigin,
      final Vec3 localDirection,
      final double range) {
    final BlockPos localPos = BlockPos.containing(localOrigin);
    if (Sable.HELPER.getContaining(level, localPos) == body) {
      final BlockState state = level.getBlockState(localPos);
      final VoxelShape shape = state.getCollisionShape(level, localPos, CollisionContext.empty());
      if (!shape.isEmpty()) {
        final Vec3 relative =
            localOrigin.subtract(localPos.getX(), localPos.getY(), localPos.getZ());
        for (final AABB box : shape.toAabbs()) {
          if (box.contains(relative)) {
            return true;
          }
        }
      }
    }

    final Vec3 worldDirection = body.logicalPose().transformNormal(localDirection);
    if (worldDirection.lengthSqr() < 1.0E-6) {
      return false;
    }
    final Vec3 worldOrigin = body.logicalPose().transformPosition(localOrigin);
    final Vec3 worldEnd = worldOrigin.add(worldDirection.normalize().scale(range));
    final BlockHitResult hit =
        level.clip(
            new ClipContext(
                worldOrigin,
                worldEnd,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                CollisionContext.empty()));
    if (hit.getType() == HitResult.Type.MISS) {
      return false;
    }
    SubLevel hitBody = Sable.HELPER.getContaining(level, hit.getBlockPos());
    if (hitBody == null) {
      hitBody = Sable.HELPER.getContaining(level, hit.getLocation());
    }
    return hitBody == body;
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
    final Vec3 forward = direction.normalize();
    Vec3 right = forward.cross(new Vec3(0, 1, 0));
    if (right.lengthSqr() < 1.0E-6) {
      right = new Vec3(1, 0, 0);
    } else {
      right = right.normalize();
    }
    final Vec3 up = right.cross(forward).normalize();

    RayHit best = null;
    double bestOffsetSq = Double.MAX_VALUE;
    for (final double[] offset : AIM_OFFSETS) {
      final double offsetSq = offset[0] * offset[0] + offset[1] * offset[1];
      final Vec3 rayOrigin = origin.add(right.scale(offset[0])).add(up.scale(offset[1]));
      final RayHit hit =
          findTargetOnRay(level, projectile, rayOrigin, forward, range, owner, sourceBody);
      if (hit == null) {
        continue;
      }
      if (best == null
          || hit.distanceSq() < best.distanceSq()
          || (hit.distanceSq() == best.distanceSq() && offsetSq < bestOffsetSq)) {
        best = hit;
        bestOffsetSq = offsetSq;
      }
    }
    return best != null ? best.target() : null;
  }

  @Nullable
  private static RayHit findTargetOnRay(
      final Level level,
      final Entity projectile,
      final Vec3 origin,
      final Vec3 direction,
      final double range,
      @Nullable final Entity owner,
      @Nullable final SubLevel sourceBody) {
    final Vec3 end = origin.add(direction.scale(range));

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
        findEntityHit(
            level,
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
            ENTITY_HIT_INFLATION);

    double entityDistanceSq = Double.MAX_VALUE;
    if (entityHit != null) {
      entityDistanceSq =
          Sable.HELPER.distanceSquaredWithSubLevels(level, origin, entityHit.getLocation());
    }

    if (entityHit != null && entityDistanceSq <= blockDistanceSq) {
      return new RayHit(TrackingTarget.ofEntity(entityHit.getEntity()), entityDistanceSq);
    }
    if (hitBody != null && bodyLocalPoint != null) {
      return new RayHit(TrackingTarget.ofBody(hitBody, bodyLocalPoint), blockDistanceSq);
    }
    return null;
  }

  @Nullable
  private static EntityHitResult findEntityHit(
      final Level level,
      final Entity projectile,
      final Vec3 origin,
      final Vec3 end,
      final AABB searchBox,
      final Predicate<Entity> predicate,
      final double inflation) {
    Entity nearestEntity = null;
    Vec3 nearestHit = null;
    double nearestDistanceSq = Double.MAX_VALUE;
    for (final Entity candidate : level.getEntities(projectile, searchBox, predicate)) {
      final AABB hitBox = candidate.getBoundingBox().inflate(inflation);
      final Optional<Vec3> clipped = hitBox.clip(origin, end);
      if (clipped.isEmpty() && !hitBox.contains(origin)) {
        continue;
      }
      final Vec3 hit = clipped.orElse(origin);
      final double distanceSq = origin.distanceToSqr(hit);
      if (distanceSq < nearestDistanceSq) {
        nearestEntity = candidate;
        nearestHit = hit;
        nearestDistanceSq = distanceSq;
      }
    }
    return nearestEntity == null ? null : new EntityHitResult(nearestEntity, nearestHit);
  }
}
