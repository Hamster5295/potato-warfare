package org.hamster5295.waxprotection.client;

import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import org.hamster5295.waxprotection.bootstrap.WaxProtectionMod;
import org.hamster5295.waxprotection.client.content.blocks.steamer.SteamerScreen;
import org.hamster5295.waxprotection.client.particle.HoneyParticle;
import org.hamster5295.waxprotection.client.particle.HoneySmokeParticle;
import org.hamster5295.waxprotection.client.ponder.WaxProtectionPonderPlugin;
import org.hamster5295.waxprotection.common.particles.ModParticles;
import org.hamster5295.waxprotection.content.blocks.steamer.SteamerContent;

@EventBusSubscriber(modid = WaxProtectionMod.MODID, value = Dist.CLIENT)
public final class ClientBootstrap {
  private ClientBootstrap() {}

  @SubscribeEvent
  static void onClientSetup(final FMLClientSetupEvent event) {
    PonderIndex.addPlugin(new WaxProtectionPonderPlugin());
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
