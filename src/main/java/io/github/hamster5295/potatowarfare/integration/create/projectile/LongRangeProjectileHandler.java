package io.github.hamster5295.potatowarfare.integration.create.projectile;

import com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import io.github.hamster5295.potatowarfare.common.tags.ModTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import rbasamoyai.ritchiesprojectilelib.RitchiesProjectileLib;

/** Keeps chunks loaded around our custom long-range ammo projectiles while they fly. */
@EventBusSubscriber(modid = PotatoWarfareMod.MODID)
public final class LongRangeProjectileHandler {
  private LongRangeProjectileHandler() {}

  @SubscribeEvent
  public static void onEntityTickPost(final EntityTickEvent.Post event) {
    if (!(event.getEntity() instanceof PotatoProjectileEntity projectile)) {
      return;
    }
    if (projectile.level().isClientSide || !(projectile.level() instanceof ServerLevel level)) {
      return;
    }
    if (projectile.isRemoved() || projectile.getStuckEntity() != null) {
      return;
    }
    if (!projectile.getItem().is(ModTags.LONG_RANGE_AMMO)) {
      return;
    }
    final ChunkPos chunk = projectile.chunkPosition();
    RitchiesProjectileLib.queueForceLoad(level, chunk.x, chunk.z);
  }
}
