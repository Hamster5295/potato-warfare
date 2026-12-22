package org.hamster5295.waxprotection.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.hamster5295.waxprotection.CreateAeronauticsWaxProtection;
import org.hamster5295.waxprotection.ModParticles;
import org.hamster5295.waxprotection.core.protection.BlockProtectedEvent;

/** Spawns outward honey splash particles whenever a block is protected. */
@EventBusSubscriber(modid = CreateAeronauticsWaxProtection.MODID)
public final class ProtectionParticlesHandler {
  private ProtectionParticlesHandler() {}

  @SubscribeEvent
  public static void onBlockProtected(final BlockProtectedEvent event) {
    final ServerLevel level = event.getLevel();
    final BlockPos pos = event.getPos();
    final double x = pos.getX() + 0.5;
    final double y = pos.getY() + 0.5;
    final double z = pos.getZ() + 0.5;
    final double upwardSpeed = 0.09 + level.random.nextDouble() * 0.05;

    for (final Direction direction : Direction.Plane.HORIZONTAL) {
      final double speed = 0.10 + level.random.nextDouble() * 0.04;
      final double jitter = (level.random.nextDouble() - 0.5) * 0.03;
      final double vx = direction.getStepX() * speed + (direction.getStepZ() != 0 ? jitter : 0.0);
      final double vz = direction.getStepZ() * speed + (direction.getStepX() != 0 ? jitter : 0.0);
      level.sendParticles(ModParticles.HONEY_PARTICLE.get(), x, y, z, 0, vx, upwardSpeed, vz, 1.0);
    }
  }
}
