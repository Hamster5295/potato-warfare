package io.github.hamster5295.potatowarfare.client.content.projectile;

import com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity;
import dev.ryanhcode.sable.sublevel.SubLevel;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import io.github.hamster5295.potatowarfare.content.items.ammo.AmmoContent;
import io.github.hamster5295.potatowarfare.integration.sable.SableProjectileRaycast;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.joml.Vector3f;

/** Client-side particle trails for the three upgraded potato projectiles. */
@EventBusSubscriber(modid = PotatoWarfareMod.MODID, value = Dist.CLIENT)
public final class PotatoProjectileTrailHandler {
  private static final TrailStyle BOOSTED_CARROT_TRAIL =
      new TrailStyle(
          dust(1.0F, 0.65F, 0.15F, 0.75F),
          List.of(new Accent(ParticleTypes.END_ROD, 0.18)),
          2.0,
          4,
          0.10);
  private static final TrailStyle EMBER_POTATO_TRAIL =
      new TrailStyle(
          dust(0.85F, 0.22F, 0.06F, 0.9F),
          List.of(new Accent(ParticleTypes.FLAME, 0.30), new Accent(ParticleTypes.SMOKE, 0.12)),
          1.8,
          3,
          0.14);
  private static final TrailStyle HOT_ROLL_TRAIL =
      new TrailStyle(
          dust(1.0F, 0.55F, 0.12F, 0.8F),
          List.of(new Accent(ParticleTypes.FLAME, 0.45), new Accent(ParticleTypes.SMOKE, 0.18)),
          2.0,
          4,
          0.12);

  private PotatoProjectileTrailHandler() {}

  @SubscribeEvent
  public static void onEntityTickPost(final EntityTickEvent.Post event) {
    if (!(event.getEntity() instanceof PotatoProjectileEntity projectile)) {
      return;
    }
    if (!(projectile.level() instanceof ClientLevel level)) {
      return;
    }
    if (projectile.isRemoved() || projectile.getStuckEntity() != null) {
      return;
    }
    final TrailStyle style = styleFor(projectile.getItem().getItem());
    if (style == null) {
      return;
    }

    final Vec3 localPos = projectile.position();
    final Vec3 localMotion = projectile.getDeltaMovement();
    if (localMotion.lengthSqr() < 1.0E-4) {
      return;
    }
    final Vec3 localPrevious = localPos.subtract(localMotion);
    final SubLevel body = SableProjectileRaycast.sourceBody(level, projectile);
    final Vec3 worldPos;
    final Vec3 worldPrevious;
    if (body != null) {
      worldPos = body.logicalPose().transformPosition(localPos);
      worldPrevious = body.logicalPose().transformPosition(localPrevious);
    } else {
      worldPos = localPos;
      worldPrevious = localPrevious;
    }

    final Vec3 worldMotion = worldPos.subtract(worldPrevious);
    final double distance = worldMotion.length();
    final int count =
        Mth.clamp(
            (int) Math.ceil(distance * style.particlesPerBlock()), 1, style.maxParticlesPerTick());
    final RandomSource random = level.random;
    for (int i = 0; i < count; i++) {
      final double t = (i + random.nextDouble()) / count;
      final Vec3 point = worldPrevious.add(worldMotion.scale(t));
      final double spread = style.spread();
      final double x = point.x + (random.nextDouble() - 0.5) * spread;
      final double y = point.y + (random.nextDouble() - 0.5) * spread;
      final double z = point.z + (random.nextDouble() - 0.5) * spread;
      final Vec3 drift = worldMotion.scale(-0.06 + random.nextDouble() * -0.03);
      final double vx = drift.x + (random.nextDouble() - 0.5) * 0.03;
      final double vy = drift.y + (random.nextDouble() - 0.5) * 0.03;
      final double vz = drift.z + (random.nextDouble() - 0.5) * 0.03;
      level.addParticle(style.primary(), x, y, z, vx, vy, vz);
      for (final Accent accent : style.accents()) {
        if (random.nextDouble() < accent.chance()) {
          level.addParticle(accent.particle(), x, y, z, vx, vy, vz);
        }
      }
    }
  }

  @Nullable
  private static TrailStyle styleFor(final Item item) {
    if (item == AmmoContent.BOOSTED_CARROT.get()) {
      return BOOSTED_CARROT_TRAIL;
    }
    if (item == AmmoContent.EMBER_POTATO.get()) {
      return EMBER_POTATO_TRAIL;
    }
    if (item == AmmoContent.HOT_ROLL.get()) {
      return HOT_ROLL_TRAIL;
    }
    return null;
  }

  private static ParticleOptions dust(
      final float red, final float green, final float blue, final float scale) {
    return new net.minecraft.core.particles.DustParticleOptions(
        new Vector3f(red, green, blue), scale);
  }

  private record Accent(ParticleOptions particle, double chance) {}

  private record TrailStyle(
      ParticleOptions primary,
      List<Accent> accents,
      double particlesPerBlock,
      int maxParticlesPerTick,
      double spread) {}
}
