package io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.event;

import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionService;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent;

/** Protects blocks on physical bodies from mobGriefing block destruction events. */
public final class MobGriefingProtectionHandler {
  private final ProtectionService protectionService;

  public MobGriefingProtectionHandler(final ProtectionService protectionService) {
    this.protectionService = protectionService;
  }

  public void onLivingDestroyBlock(final LivingDestroyBlockEvent event) {
    if (event.isCanceled()) {
      return;
    }
    if (!(event.getEntity().level() instanceof ServerLevel level)) {
      return;
    }
    if (event.getEntity() instanceof Player) {
      return;
    }
    if (this.protectionService.tryProtect(level, event.getPos(), 1.0F).protectedBlock()) {
      event.setCanceled(true);
    }
  }
}
