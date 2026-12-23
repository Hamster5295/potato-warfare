package org.hamster5295.waxprotection.bootstrap;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.hamster5295.waxprotection.api.WaxProtectionApi;
import org.hamster5295.waxprotection.common.particles.ModParticles;
import org.hamster5295.waxprotection.config.ProtectionConfig;
import org.hamster5295.waxprotection.config.WaxProtectionConfig;
import org.hamster5295.waxprotection.content.blocks.steamer.SteamerContent;
import org.hamster5295.waxprotection.content.items.ammo.AmmoContent;
import org.hamster5295.waxprotection.core.protection.ProtectionParticipantRegistry;
import org.hamster5295.waxprotection.core.protection.ProtectionService;
import org.hamster5295.waxprotection.event.BlockProtectedEvent;
import org.hamster5295.waxprotection.event.ExplosionProtectionHandler;
import org.hamster5295.waxprotection.integration.aeronautics.AeronauticsCreativeTabIntegration;
import org.hamster5295.waxprotection.integration.create.CreateDisplayLinkIntegration;
import org.hamster5295.waxprotection.integration.create.projectile.PotatoProjectileIntegration;
import org.hamster5295.waxprotection.integration.sable.SableTargetResolver;
import org.slf4j.Logger;

@Mod(WaxProtectionMod.MODID)
public class WaxProtectionMod {
  public static final String MODID = "create_aeronautics_wax_protection";
  public static final Logger LOGGER = LogUtils.getLogger();

  public WaxProtectionMod(final IEventBus modEventBus, final ModContainer modContainer) {
    WaxProtectionConfig.register(modContainer);

    final ProtectionParticipantRegistry participantRegistry = new ProtectionParticipantRegistry();
    SteamerContent.registerProtection(participantRegistry);

    final ProtectionService protectionService =
        new ProtectionService(
            new SableTargetResolver(participantRegistry),
            ProtectionConfig::protectionCostPerBlock,
            BlockProtectedEvent::post);
    WaxProtectionApi.install(protectionService);

    final ExplosionProtectionHandler explosionHandler =
        new ExplosionProtectionHandler(protectionService);
    NeoForge.EVENT_BUS.addListener(EventPriority.LOW, explosionHandler::onExplosionDetonate);

    CompatLoader.registerOptional(modContainer, protectionService);

    SteamerContent.register(modEventBus);
    AmmoContent.register(modEventBus);
    ModParticles.register(modEventBus);
    CreateDisplayLinkIntegration.register(modEventBus);
    PotatoProjectileIntegration.register(modEventBus);

    AeronauticsCreativeTabIntegration.addCreativeTabItems(
        SteamerContent.ITEM.getId(),
        AmmoContent.INCENDIARY_HONEYCOMB_SHELL.getId(),
        AmmoContent.EXPLOSIVE_HONEYCOMB_SHELL.getId(),
        AmmoContent.TRACKING_HONEYCOMB_SHELL.getId(),
        AmmoContent.BURST_HONEYCOMB_SHELL.getId());
  }
}
