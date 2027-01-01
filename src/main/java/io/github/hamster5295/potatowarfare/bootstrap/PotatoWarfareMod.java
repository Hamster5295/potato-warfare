package io.github.hamster5295.potatowarfare.bootstrap;

import com.mojang.logging.LogUtils;
import io.github.hamster5295.potatowarfare.api.PotatoWarfareApi;
import io.github.hamster5295.potatowarfare.binding.BlockBindingEvents;
import io.github.hamster5295.potatowarfare.blocks.scope.server.ScopeContent;
import io.github.hamster5295.potatowarfare.blocks.scope.server.ScopeControlManager;
import io.github.hamster5295.potatowarfare.blocks.scope.server.ScopeInteractionHandler;
import io.github.hamster5295.potatowarfare.blocks.steamer.SteamerParticles;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.SteamerContent;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionParticipantRegistry;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionService;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.event.BlockProtectedEvent;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.event.ExplosionProtectionHandler;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.event.MobGriefingProtectionHandler;
import io.github.hamster5295.potatowarfare.blocks.turret.server.PotatoTurretContent;
import io.github.hamster5295.potatowarfare.config.PotatoWarfareConfig;
import io.github.hamster5295.potatowarfare.config.ProtectionConfig;
import io.github.hamster5295.potatowarfare.datagen.PotatoWarfareDataGen;
import io.github.hamster5295.potatowarfare.integration.create.CreateDisplayLinkIntegration;
import io.github.hamster5295.potatowarfare.integration.create.arm.PotatoTurretArmIntegration;
import io.github.hamster5295.potatowarfare.integration.create.projectile.PotatoProjectileIntegration;
import io.github.hamster5295.potatowarfare.integration.sable.SableTargetResolver;
import io.github.hamster5295.potatowarfare.items.ammo.AmmoComponents;
import io.github.hamster5295.potatowarfare.items.ammo.AmmoContent;
import io.github.hamster5295.potatowarfare.items.cannon.Gunsmith;
import io.github.hamster5295.potatowarfare.network.PotatoWarfareNetwork;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(PotatoWarfareMod.MODID)
public class PotatoWarfareMod {
  public static final String MODID = "create_aeronautics_potato_warfare";
  public static final Logger LOGGER = LogUtils.getLogger();

  public PotatoWarfareMod(final IEventBus modEventBus, final ModContainer modContainer) {
    PotatoWarfareConfig.register(modContainer);

    final ProtectionParticipantRegistry participantRegistry = new ProtectionParticipantRegistry();
    SteamerContent.registerProtection(participantRegistry);

    final ProtectionService protectionService =
        new ProtectionService(
            new SableTargetResolver(participantRegistry),
            ProtectionConfig::protectionCostPerBlock,
            BlockProtectedEvent::post);
    PotatoWarfareApi.install(protectionService);

    final ExplosionProtectionHandler explosionHandler =
        new ExplosionProtectionHandler(protectionService);
    NeoForge.EVENT_BUS.addListener(EventPriority.LOW, explosionHandler::onExplosionDetonate);

    final MobGriefingProtectionHandler mobGriefingHandler =
        new MobGriefingProtectionHandler(protectionService);
    NeoForge.EVENT_BUS.addListener(EventPriority.LOW, mobGriefingHandler::onLivingDestroyBlock);
    NeoForge.EVENT_BUS.addListener(ScopeInteractionHandler::onLeftClickBlock);
    NeoForge.EVENT_BUS.addListener(ScopeInteractionHandler::onRightClickBlock);
    NeoForge.EVENT_BUS.addListener(ScopeInteractionHandler::onRightClickItem);
    NeoForge.EVENT_BUS.addListener(ScopeInteractionHandler::onEntityInteract);
    NeoForge.EVENT_BUS.addListener(ScopeInteractionHandler::onEntityInteractSpecific);
    NeoForge.EVENT_BUS.addListener(ScopeInteractionHandler::onBlockBreak);
    NeoForge.EVENT_BUS.addListener(ScopeInteractionHandler::onBlockPlace);
    NeoForge.EVENT_BUS.addListener(ScopeInteractionHandler::onBlockMultiPlace);
    NeoForge.EVENT_BUS.addListener(BlockBindingEvents::onRightClickBlock);

    NeoForge.EVENT_BUS.addListener(ScopeControlManager::onPlayerLoggedOut);
    NeoForge.EVENT_BUS.addListener(ScopeControlManager::onPlayerRespawn);
    NeoForge.EVENT_BUS.addListener(ScopeControlManager::onPlayerChangedDimension);

    NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Gunsmith::onItem);
    NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Gunsmith::onBlock);
    NeoForge.EVENT_BUS.addListener(Gunsmith::tooltip);
    CompatLoader.registerOptional(modContainer, protectionService);
    modEventBus.addListener(PotatoWarfareNetwork::register);
    modEventBus.addListener(PotatoWarfareDataGen::gatherData);

    SteamerContent.register(modEventBus);
    PotatoTurretContent.register(modEventBus);
    ScopeContent.register(modEventBus);
    AmmoComponents.register(modEventBus);
    AmmoContent.register(modEventBus);
    ModCreativeTabs.register(modEventBus);
    SteamerParticles.register(modEventBus);
    CreateDisplayLinkIntegration.register(modEventBus);
    PotatoTurretArmIntegration.register(modEventBus);
    PotatoProjectileIntegration.register(modEventBus);
  }
}
