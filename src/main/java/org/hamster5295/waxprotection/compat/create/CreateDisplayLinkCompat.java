package org.hamster5295.waxprotection.compat.create;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.hamster5295.waxprotection.CreateAeronauticsWaxProtection;

/** Registers the honeycomb steamer as a Create display-link source. */
public final class CreateDisplayLinkCompat {
  private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
      DeferredRegister.create(
          CreateRegistries.DISPLAY_SOURCE, CreateAeronauticsWaxProtection.MODID);

  private static final DeferredHolder<DisplaySource, SteamerDisplaySource> STEAMER_DISPLAY_SOURCE =
      DISPLAY_SOURCES.register("honeycomb_steamer", SteamerDisplaySource::new);

  private CreateDisplayLinkCompat() {}

  public static void register(final IEventBus modEventBus) {
    DISPLAY_SOURCES.register(modEventBus);
    modEventBus.addListener(CreateDisplayLinkCompat::onCommonSetup);
  }

  private static void onCommonSetup(final FMLCommonSetupEvent event) {
    event.enqueueWork(
        () ->
            DisplaySource.BY_BLOCK_ENTITY.add(
                CreateAeronauticsWaxProtection.HONEYCOMB_STEAMER_BE.get(),
                STEAMER_DISPLAY_SOURCE.get()));
  }
}
