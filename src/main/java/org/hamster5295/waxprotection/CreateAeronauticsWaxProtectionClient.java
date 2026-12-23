package org.hamster5295.waxprotection;

import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import org.hamster5295.waxprotection.client.HoneycombSteamerScreen;
import org.hamster5295.waxprotection.client.particle.HoneyParticle;
import org.hamster5295.waxprotection.client.particle.HoneySmokeParticle;
import org.hamster5295.waxprotection.client.ponder.WaxProtectionPonderPlugin;

@EventBusSubscriber(modid = CreateAeronauticsWaxProtection.MODID, value = Dist.CLIENT)
public final class CreateAeronauticsWaxProtectionClient {
  private CreateAeronauticsWaxProtectionClient() {}

  @SubscribeEvent
  static void onClientSetup(final FMLClientSetupEvent event) {
    PonderIndex.addPlugin(new WaxProtectionPonderPlugin());
  }

  @SubscribeEvent
  static void registerScreens(final RegisterMenuScreensEvent event) {
    event.register(
        CreateAeronauticsWaxProtection.HONEYCOMB_STEAMER_MENU.get(), HoneycombSteamerScreen::new);
  }

  @SubscribeEvent
  static void registerParticleProviders(final RegisterParticleProvidersEvent event) {
    event.registerSpriteSet(ModParticles.HONEY_SMOKE.get(), HoneySmokeParticle.Provider::new);
    event.registerSpriteSet(ModParticles.HONEY_PARTICLE.get(), HoneyParticle.Provider::new);
  }
}
