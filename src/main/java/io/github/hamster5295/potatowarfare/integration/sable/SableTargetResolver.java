package io.github.hamster5295.potatowarfare.integration.sable;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.plot.LevelPlot;
import dev.ryanhcode.sable.sublevel.plot.PlotChunkHolder;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionBody;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionParticipant;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionParticipantRegistry;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionTargetResolver;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.joml.Vector3d;
import org.joml.Vector3dc;

/** Sable compatibility layer. All Sable API calls used by the protection system live here. */
public final class SableTargetResolver implements ProtectionTargetResolver {
  private final ProtectionParticipantRegistry participantRegistry;

  public SableTargetResolver(final ProtectionParticipantRegistry participantRegistry) {
    this.participantRegistry = Objects.requireNonNull(participantRegistry, "participantRegistry");
  }

  @Nullable
  @Override
  public ProtectionBody findBody(final Level level, final BlockPos pos) {
    final SubLevel nativeSubLevel = Sable.HELPER.getContaining(level, pos);
    if (nativeSubLevel != null) {
      return new SableProtectionBody(nativeSubLevel);
    }

    // Some mods (for example Create Big Cannons) report block events at the world-space
    // position of a sub-level block rather than at its native plot position. Resolve those
    // back to the body that owns the block projecting onto the reported world position.
    return this.findBodyAtWorldPosition(level, pos);
  }

  @Nullable
  private ProtectionBody findBodyAtWorldPosition(final Level level, final BlockPos worldPos) {
    final BoundingBox3d bounds =
        new BoundingBox3d(
            worldPos.getX(),
            worldPos.getY(),
            worldPos.getZ(),
            worldPos.getX() + 1.0,
            worldPos.getY() + 1.0,
            worldPos.getZ() + 1.0);
    final Vector3d worldCenter =
        new Vector3d(worldPos.getX() + 0.5, worldPos.getY() + 0.5, worldPos.getZ() + 0.5);

    for (final SubLevel subLevel : Sable.HELPER.getAllIntersecting(level, bounds)) {
      final SableProtectionBody body = new SableProtectionBody(subLevel);
      final Vector3d localCenter = subLevel.logicalPose().transformPositionInverse(worldCenter);
      final BlockPos base = BlockPos.containing(localCenter.x(), localCenter.y(), localCenter.z());

      // The event position was rounded to a block, so the exact world centre can fall in
      // this block or one of its neighbours after the inverse rotation.
      for (int dx = -1; dx <= 1; dx++) {
        for (int dy = -1; dy <= 1; dy++) {
          for (int dz = -1; dz <= 1; dz++) {
            final BlockPos candidate = base.offset(dx, dy, dz);
            if (Sable.HELPER.getContaining(level, candidate) != subLevel) {
              continue;
            }
            final Vector3dc world = body.blockCenterToWorld(candidate);
            if (!BlockPos.containing(world.x(), world.y(), world.z()).equals(worldPos)) {
              continue;
            }
            if (!level.getBlockState(candidate).isAir()) {
              return body;
            }
          }
        }
      }
    }
    return null;
  }

  @Override
  public List<ProtectionParticipant> findParticipants(
      final ServerLevel level, final ProtectionBody body) {
    if (!(body instanceof SableProtectionBody sableBody)) {
      return List.of();
    }

    final SubLevel subLevel = sableBody.subLevel();
    final List<BlockEntity> candidates = new ArrayList<>();
    final LevelPlot plot = subLevel.getPlot();

    for (final PlotChunkHolder holder : plot.getLoadedChunks()) {
      final LevelChunk chunk = holder.getChunk();
      if (chunk == null) {
        continue;
      }
      for (final BlockEntity blockEntity : chunk.getBlockEntities().values()) {
        if (blockEntity.isRemoved()) {
          continue;
        }
        if (Sable.HELPER.getContaining(level, blockEntity.getBlockPos()) == subLevel) {
          candidates.add(blockEntity);
        }
      }
    }

    return this.participantRegistry.resolve(level, candidates);
  }

  private record SableProtectionBody(SubLevel subLevel) implements ProtectionBody {
    @Override
    public Vector3dc blockCenterToWorld(final BlockPos pos) {
      return this.subLevel
          .logicalPose()
          .transformPosition(new Vector3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5));
    }
  }
}
