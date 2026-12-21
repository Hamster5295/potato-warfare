package org.hamster5295.waxprotection.compat.create;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlock;
import net.minecraft.core.BlockPos;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.hamster5295.waxprotection.CreateAeronauticsWaxProtection;
import org.hamster5295.waxprotection.event.SteamerStateChangedEvent;

/** Registers the honeycomb steamer as a Create display-link source. */
public final class CreateDisplayLinkCompat {
  private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
      DeferredRegister.create(
          CreateRegistries.DISPLAY_SOURCE, CreateAeronauticsWaxProtection.MODID);

  private static final DeferredHolder<DisplaySource, SteamerDisplaySource> STEAMER_DISPLAY_SOURCE =
      DISPLAY_SOURCES.register("honeycomb_steamer", SteamerDisplaySource::new);

  private static final DeferredHolder<DisplaySource, VolumeBarDisplaySource>
      VOLUME_BAR_DISPLAY_SOURCE =
          DISPLAY_SOURCES.register("volume_bar", VolumeBarDisplaySource::new);

  private CreateDisplayLinkCompat() {}

  public static void register(final IEventBus modEventBus) {
    DISPLAY_SOURCES.register(modEventBus);
    modEventBus.addListener(CreateDisplayLinkCompat::onCommonSetup);
    NeoForge.EVENT_BUS.addListener(CreateDisplayLinkCompat::onSteamerStateChanged);
  }

  private static void onSteamerStateChanged(final SteamerStateChangedEvent event) {
    for (final BlockPos pos : event.getPositions()) {
      DisplayLinkBlock.notifyGatherers(event.getLevel(), pos);
    }
  }

  private static void onCommonSetup(final FMLCommonSetupEvent event) {
    event.enqueueWork(
        () -> {
          final var steamerType = CreateAeronauticsWaxProtection.HONEYCOMB_STEAMER_BE.get();
          DisplaySource.BY_BLOCK_ENTITY.add(steamerType, STEAMER_DISPLAY_SOURCE.get());
          DisplaySource.BY_BLOCK_ENTITY.add(steamerType, VOLUME_BAR_DISPLAY_SOURCE.get());
        });
  }
}
