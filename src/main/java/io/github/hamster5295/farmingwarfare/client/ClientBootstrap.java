package io.github.hamster5295.farmingwarfare.client;

import io.github.hamster5295.farmingwarfare.bootstrap.FarmingWarfareMod;
import io.github.hamster5295.farmingwarfare.client.content.blocks.steamer.SteamerScreen;
import io.github.hamster5295.farmingwarfare.client.particle.HoneyParticle;
import io.github.hamster5295.farmingwarfare.client.particle.HoneySmokeParticle;
import io.github.hamster5295.farmingwarfare.client.ponder.FarmingWarfarePonderPlugin;
import io.github.hamster5295.farmingwarfare.common.particles.ModParticles;
import io.github.hamster5295.farmingwarfare.content.blocks.steamer.SteamerContent;
import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(modid = FarmingWarfareMod.MODID, value = Dist.CLIENT)
public final class ClientBootstrap {
  private ClientBootstrap() {}

  @SubscribeEvent
  static void onClientSetup(final FMLClientSetupEvent event) {
    PonderIndex.addPlugin(new FarmingWarfarePonderPlugin());
  }

  @SubscribeEvent
  static void registerScreens(final RegisterMenuScreensEvent event) {
    event.register(SteamerContent.MENU.get(), SteamerScreen::new);
  }

  @SubscribeEvent
  static void registerParticleProviders(final RegisterParticleProvidersEvent event) {
    event.registerSpriteSet(ModParticles.HONEY_SMOKE.get(), HoneySmokeParticle.Provider::new);
    event.registerSpriteSet(ModParticles.HONEY_PARTICLE.get(), HoneyParticle.Provider::new);
  }
}
