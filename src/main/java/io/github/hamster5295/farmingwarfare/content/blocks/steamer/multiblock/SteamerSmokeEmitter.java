package io.github.hamster5295.farmingwarfare.content.blocks.steamer.multiblock;

import io.github.hamster5295.farmingwarfare.common.multiblock.MultiblockGeometry;
import io.github.hamster5295.farmingwarfare.common.particles.ModParticles;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;

/** Spawns the steamer's top smoke particles for one controller structure. */
public final class SteamerSmokeEmitter {
  private SteamerSmokeEmitter() {}

  public static void emit(
      final ServerLevel level,
      final List<BlockPos> structurePositions,
      final BlockPos origin,
      final SteamerTier tier,
      final boolean cooking) {
    if ((level.getGameTime() + origin.hashCode()) % 4L != 0L) {
      return;
    }

    final MultiblockGeometry.TopPoint top = MultiblockGeometry.topSurfaceCenter(structurePositions);
    final double spread = Math.max(0.0, tier.edgeLength() - 0.6);
    final double x = top.x() + (level.random.nextDouble() - 0.5) * spread;
    final double y = top.y() + 0.1;
    final double z = top.z() + (level.random.nextDouble() - 0.5) * spread;
    final double vx = (level.random.nextDouble() - 0.5) * 0.012;
    final double vy = 0.035 + level.random.nextDouble() * 0.015;
    final double vz = (level.random.nextDouble() - 0.5) * 0.012;
    final ParticleOptions particle = cooking ? ModParticles.HONEY_SMOKE.get() : ParticleTypes.SMOKE;
    level.sendParticles(particle, x, y, z, 0, vx, vy, vz, 1.0);
  }
}
