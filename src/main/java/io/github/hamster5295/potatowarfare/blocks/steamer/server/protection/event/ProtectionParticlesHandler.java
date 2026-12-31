package io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.event;

import io.github.hamster5295.potatowarfare.blocks.steamer.SteamerParticles;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Spawns a radial burst of honey particles whenever a block is protected. */
@EventBusSubscriber(modid = PotatoWarfareMod.MODID)
public final class ProtectionParticlesHandler {
  private static final int HONEY_PARTICLE_COUNT = 8;
  private static final float FULL_TURN = (float) (Math.PI * 2.0);

  private ProtectionParticlesHandler() {}

  @SubscribeEvent
  public static void onBlockProtected(final BlockProtectedEvent event) {
    final ServerLevel level = event.getLevel();
    final BlockPos pos = event.getPos();
    final RandomSource random = level.random;
    final double x = pos.getX() + 0.5;
    final double y = pos.getY() + 0.5;
    final double z = pos.getZ() + 0.5;

    for (int i = 0; i < HONEY_PARTICLE_COUNT; i++) {
      final float angle = FULL_TURN * i / HONEY_PARTICLE_COUNT + (random.nextFloat() - 0.5F) * 0.4F;
      final double horizontalSpeed = 0.12 + random.nextDouble() * 0.12;
      final double upwardSpeed = 0.08 + random.nextDouble() * 0.10;
      final double vx = Mth.cos(angle) * horizontalSpeed;
      final double vz = Mth.sin(angle) * horizontalSpeed;
      final double spawnX = x + (random.nextDouble() - 0.5) * 0.5;
      final double spawnY = y + (random.nextDouble() - 0.5) * 0.5;
      final double spawnZ = z + (random.nextDouble() - 0.5) * 0.5;
      level.sendParticles(
          SteamerParticles.HONEY_PARTICLE.get(),
          spawnX,
          spawnY,
          spawnZ,
          0,
          vx,
          upwardSpeed,
          vz,
          1.0);
    }
  }
}
