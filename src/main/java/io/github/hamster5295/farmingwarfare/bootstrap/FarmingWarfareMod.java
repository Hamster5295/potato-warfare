package io.github.hamster5295.farmingwarfare.bootstrap;

import com.mojang.logging.LogUtils;
import io.github.hamster5295.farmingwarfare.api.FarmingWarfareApi;
import io.github.hamster5295.farmingwarfare.common.creative.ModCreativeTabs;
import io.github.hamster5295.farmingwarfare.common.particles.ModParticles;
import io.github.hamster5295.farmingwarfare.config.FarmingWarfareConfig;
import io.github.hamster5295.farmingwarfare.config.ProtectionConfig;
import io.github.hamster5295.farmingwarfare.content.blocks.steamer.SteamerContent;
import io.github.hamster5295.farmingwarfare.content.items.ammo.AmmoComponents;
import io.github.hamster5295.farmingwarfare.content.items.ammo.AmmoContent;
import io.github.hamster5295.farmingwarfare.core.protection.ProtectionParticipantRegistry;
import io.github.hamster5295.farmingwarfare.core.protection.ProtectionService;
import io.github.hamster5295.farmingwarfare.event.BlockProtectedEvent;
import io.github.hamster5295.farmingwarfare.event.ExplosionProtectionHandler;
import io.github.hamster5295.farmingwarfare.integration.create.CreateDisplayLinkIntegration;
import io.github.hamster5295.farmingwarfare.integration.create.projectile.PotatoProjectileIntegration;
import io.github.hamster5295.farmingwarfare.integration.sable.SableTargetResolver;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(FarmingWarfareMod.MODID)
public class FarmingWarfareMod {
  public static final String MODID = "create_aeronautics_farming_warfare";
  public static final Logger LOGGER = LogUtils.getLogger();

  public FarmingWarfareMod(final IEventBus modEventBus, final ModContainer modContainer) {
    FarmingWarfareConfig.register(modContainer);

    final ProtectionParticipantRegistry participantRegistry = new ProtectionParticipantRegistry();
    SteamerContent.registerProtection(participantRegistry);

    final ProtectionService protectionService =
        new ProtectionService(
            new SableTargetResolver(participantRegistry),
            ProtectionConfig::protectionCostPerBlock,
            BlockProtectedEvent::post);
    FarmingWarfareApi.install(protectionService);

    final ExplosionProtectionHandler explosionHandler =
        new ExplosionProtectionHandler(protectionService);
    NeoForge.EVENT_BUS.addListener(EventPriority.LOW, explosionHandler::onExplosionDetonate);

    CompatLoader.registerOptional(modContainer, protectionService);

    SteamerContent.register(modEventBus);
    AmmoComponents.register(modEventBus);
    AmmoContent.register(modEventBus);
    ModCreativeTabs.register(modEventBus);
    ModParticles.register(modEventBus);
    CreateDisplayLinkIntegration.register(modEventBus);
    PotatoProjectileIntegration.register(modEventBus);
  }
}
