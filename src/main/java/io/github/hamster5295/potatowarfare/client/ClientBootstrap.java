package io.github.hamster5295.potatowarfare.client;

import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.TooltipModifier;
import io.github.hamster5295.potatowarfare.blocks.scope.ScopeClientBridge;
import io.github.hamster5295.potatowarfare.blocks.scope.client.ScopeCameraController;
import io.github.hamster5295.potatowarfare.blocks.scope.client.ScopePartialModels;
import io.github.hamster5295.potatowarfare.blocks.scope.client.ScopeRenderer;
import io.github.hamster5295.potatowarfare.blocks.scope.server.ScopeContent;
import io.github.hamster5295.potatowarfare.blocks.steamer.SteamerParticles;
import io.github.hamster5295.potatowarfare.blocks.steamer.client.SteamerScreen;
import io.github.hamster5295.potatowarfare.blocks.steamer.client.particle.HoneyParticle;
import io.github.hamster5295.potatowarfare.blocks.steamer.client.particle.HoneySmokeParticle;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.SteamerContent;
import io.github.hamster5295.potatowarfare.blocks.turret.client.PotatoTurretPartialModels;
import io.github.hamster5295.potatowarfare.blocks.turret.client.PotatoTurretRenderer;
import io.github.hamster5295.potatowarfare.blocks.turret.server.PotatoTurretContent;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import io.github.hamster5295.potatowarfare.client.ponder.PotatoWarfarePonderPlugin;
import io.github.hamster5295.potatowarfare.items.ammo.AmmoContent;
import net.createmod.catnip.lang.FontHelper;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.common.NeoForge;

@EventBusSubscriber(modid = PotatoWarfareMod.MODID, value = Dist.CLIENT)
public final class ClientBootstrap {
  private ClientBootstrap() {}

  @SubscribeEvent
  static void onClientSetup(final FMLClientSetupEvent event) {
    PonderIndex.addPlugin(new PotatoWarfarePonderPlugin());
    PotatoTurretPartialModels.init();
    ScopePartialModels.init();
    ScopeClientBridge.install(
        new ScopeClientBridge.Handlers(
            ScopeCameraController::markUse,
            ScopeCameraController::isActive,
            ScopeCameraController::isUsingScope,
            ScopeCameraController::handleControlPayload));
    NeoForge.EVENT_BUS.addListener(ScopeCameraController::onClientTick);
    NeoForge.EVENT_BUS.addListener(ScopeCameraController::onRenderHand);
    NeoForge.EVENT_BUS.addListener(ScopeCameraController::onMouseScroll);
    NeoForge.EVENT_BUS.addListener(ScopeCameraController::onComputeFov);
    NeoForge.EVENT_BUS.addListener(ScopeCameraController::onComputeCameraAngles);
    event.enqueueWork(
        () -> {
          registerTooltipModifier(AmmoContent.BOOSTED_CARROT.get());
          registerTooltipModifier(AmmoContent.EMBER_POTATO.get());
          registerTooltipModifier(AmmoContent.HOT_ROLL.get());
          registerTooltipModifier(AmmoContent.SOLID_GOLD_CARROT.get());
        });
  }

  private static void registerTooltipModifier(final Item item) {
    TooltipModifier.REGISTRY.register(
        item, new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE));
  }

  @SubscribeEvent
  static void registerScreens(final RegisterMenuScreensEvent event) {
    event.register(SteamerContent.MENU.get(), SteamerScreen::new);
  }

  @SubscribeEvent
  static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {
    event.registerBlockEntityRenderer(
        PotatoTurretContent.BLOCK_ENTITY.get(), PotatoTurretRenderer::new);
    event.registerBlockEntityRenderer(ScopeContent.BLOCK_ENTITY.get(), ScopeRenderer::new);
  }

  @SubscribeEvent
  static void registerParticleProviders(final RegisterParticleProvidersEvent event) {
    event.registerSpriteSet(SteamerParticles.HONEY_SMOKE.get(), HoneySmokeParticle.Provider::new);
    event.registerSpriteSet(SteamerParticles.HONEY_PARTICLE.get(), HoneyParticle.Provider::new);
  }
}
