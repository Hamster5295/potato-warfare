package io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.event;

import io.github.hamster5295.potatowarfare.api.ProtectionOutcome;
import io.github.hamster5295.potatowarfare.api.ProtectionResult;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionBody;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionService;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionSession;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import org.joml.Vector3dc;

/**
 * Protects blocks on physical bodies from explosions. The actual point settlement is delegated to
 * {@link ProtectionService}; this class only adapts vanilla's explosion event and ordering.
 *
 * <p>{@link ExplosionEvent.Detonate} is fired after the affected block list has been computed, but
 * before vanilla destroys the blocks. Removing a protected position from that list keeps the block
 * intact and skips its explosion callback.
 */
public final class ExplosionProtectionHandler {
  private final ProtectionService protectionService;

  public ExplosionProtectionHandler(final ProtectionService protectionService) {
    this.protectionService = protectionService;
  }

  public void onExplosionDetonate(final ExplosionEvent.Detonate event) {
    final Level eventLevel = event.getLevel();
    if (!(eventLevel instanceof ServerLevel level)) {
      return;
    }
    // NeoForge still fires Detonate for explosions that keep blocks intact (for example
    // ExplosionInteraction.NONE). Such explosions must neither protect nor charge steamers.
    if (!event.getExplosion().interactsWithBlocks()) {
      return;
    }

    final List<BlockPos> affectedBlocks = event.getAffectedBlocks();
    if (affectedBlocks.isEmpty()) {
      return;
    }

    final Map<ProtectionBody, Set<BlockPos>> blocksByBody = new LinkedHashMap<>();
    for (final BlockPos pos : affectedBlocks) {
      // The vanilla/Sable affected list also contains air and fluid cells along explosion rays.
      // Only actual blocks that would be destroyed should cost points.
      final BlockState state = level.getBlockState(pos);
      if (state.isAir() || state.getBlock() instanceof LiquidBlock) {
        continue;
      }
      final ProtectionBody body = this.protectionService.findBody(level, pos);
      if (body != null) {
        blocksByBody.computeIfAbsent(body, ignored -> new LinkedHashSet<>()).add(pos.immutable());
      }
    }
    if (blocksByBody.isEmpty()) {
      return;
    }

    final Vec3 center = event.getExplosion().center();
    final Set<BlockPos> protectedPositions = new HashSet<>();

    for (final Map.Entry<ProtectionBody, Set<BlockPos>> entry : blocksByBody.entrySet()) {
      final ProtectionBody body = entry.getKey();
      final ProtectionSession session = this.protectionService.begin(level, body);
      if (!session.hasSteamers()) {
        continue;
      }

      final List<Candidate> candidates = new ArrayList<>(entry.getValue().size());
      for (final BlockPos pos : entry.getValue()) {
        final Vector3dc world = body.blockCenterToWorld(pos);
        final double dx = world.x() - center.x;
        final double dy = world.y() - center.y;
        final double dz = world.z() - center.z;
        candidates.add(new Candidate(pos, dx * dx + dy * dy + dz * dz));
      }

      // Outside-in: blocks farthest from the explosion centre are settled first.
      candidates.sort(
          (a, b) -> {
            final int byDistance = Double.compare(b.distanceSquared(), a.distanceSquared());
            if (byDistance != 0) {
              return byDistance;
            }
            final int byX = Integer.compare(a.pos().getX(), b.pos().getX());
            if (byX != 0) {
              return byX;
            }
            final int byY = Integer.compare(a.pos().getY(), b.pos().getY());
            if (byY != 0) {
              return byY;
            }
            return Integer.compare(a.pos().getZ(), b.pos().getZ());
          });

      for (final Candidate candidate : candidates) {
        // An explosion destroys each affected block completely: severity 1.0.
        final ProtectionResult result = session.tryProtect(candidate.pos(), 1.0F);
        if (result.outcome() == ProtectionOutcome.INSUFFICIENT) {
          // Points only decrease during this explosion, so no later block can be protected either.
          break;
        }
        if (result.protectedBlock()) {
          protectedPositions.add(candidate.pos());
        }
      }
    }

    if (!protectedPositions.isEmpty()) {
      affectedBlocks.removeIf(protectedPositions::contains);
    }
  }

  private record Candidate(BlockPos pos, double distanceSquared) {}
}
