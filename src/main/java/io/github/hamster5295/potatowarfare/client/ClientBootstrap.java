package io.github.hamster5295.potatowarfare.client;

import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.TooltipModifier;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import io.github.hamster5295.potatowarfare.client.content.blocks.scope.ScopeCameraController;
import io.github.hamster5295.potatowarfare.client.content.blocks.scope.ScopePartialModels;
import io.github.hamster5295.potatowarfare.client.content.blocks.scope.ScopeRenderer;
import io.github.hamster5295.potatowarfare.client.content.blocks.steamer.SteamerScreen;
import io.github.hamster5295.potatowarfare.client.content.blocks.turret.PotatoTurretPartialModels;
import io.github.hamster5295.potatowarfare.client.content.blocks.turret.PotatoTurretRenderer;
import io.github.hamster5295.potatowarfare.client.particle.HoneyParticle;
import io.github.hamster5295.potatowarfare.client.particle.HoneySmokeParticle;
import io.github.hamster5295.potatowarfare.client.ponder.PotatoWarfarePonderPlugin;
import io.github.hamster5295.potatowarfare.common.particles.ModParticles;
import io.github.hamster5295.potatowarfare.content.blocks.scope.ScopeClientHooks;
import io.github.hamster5295.potatowarfare.content.blocks.scope.ScopeContent;
import io.github.hamster5295.potatowarfare.content.blocks.steamer.SteamerContent;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretContent;
import io.github.hamster5295.potatowarfare.content.items.ammo.AmmoContent;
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
    ScopeClientHooks.setMarkUseHandler(ScopeCameraController::markUse);
    ScopeClientHooks.setActiveSupplier(ScopeCameraController::isActive);
    ScopeClientHooks.setUsingScopePredicate(ScopeCameraController::isUsingScope);
    ScopeClientHooks.setControlPayloadHandler(ScopeCameraController::handleControlPayload);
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
    event.registerSpriteSet(ModParticles.HONEY_SMOKE.get(), HoneySmokeParticle.Provider::new);
    event.registerSpriteSet(ModParticles.HONEY_PARTICLE.get(), HoneyParticle.Provider::new);
  }
}
