package org.hamster5295.waxprotection;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.hamster5295.waxprotection.client.HoneycombSteamerScreen;

@EventBusSubscriber(modid = CreateAeronauticsWaxProtection.MODID, value = Dist.CLIENT)
public final class CreateAeronauticsWaxProtectionClient {
  private CreateAeronauticsWaxProtectionClient() {}

  @SubscribeEvent
  static void registerScreens(final RegisterMenuScreensEvent event) {
    event.register(
        CreateAeronauticsWaxProtection.HONEYCOMB_STEAMER_MENU.get(), HoneycombSteamerScreen::new);
  }
}
