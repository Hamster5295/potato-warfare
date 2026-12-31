package io.github.hamster5295.potatowarfare.integration.create;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlock;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.SteamerContent;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.event.ProtectionStateChangedEvent;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.core.BlockPos;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registers the honeycomb steamer as a Create display-link source. */
public final class CreateDisplayLinkIntegration {
  private static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
      DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, PotatoWarfareMod.MODID);

  private static final DeferredHolder<DisplaySource, SteamerDisplaySource> STEAMER_DISPLAY_SOURCE =
      DISPLAY_SOURCES.register("honeycomb_steamer", SteamerDisplaySource::new);

  private static final DeferredHolder<DisplaySource, VolumeBarDisplaySource>
      VOLUME_BAR_DISPLAY_SOURCE =
          DISPLAY_SOURCES.register("volume_bar", VolumeBarDisplaySource::new);

  private CreateDisplayLinkIntegration() {}

  public static void register(final IEventBus modEventBus) {
    DISPLAY_SOURCES.register(modEventBus);
    modEventBus.addListener(CreateDisplayLinkIntegration::onCommonSetup);
    NeoForge.EVENT_BUS.addListener(CreateDisplayLinkIntegration::onProtectionStateChanged);
  }

  private static void onProtectionStateChanged(final ProtectionStateChangedEvent event) {
    for (final BlockPos pos : event.getPositions()) {
      DisplayLinkBlock.notifyGatherers(event.getLevel(), pos);
    }
  }

  private static void onCommonSetup(final FMLCommonSetupEvent event) {
    event.enqueueWork(
        () -> {
          final var steamerType = SteamerContent.BLOCK_ENTITY.get();
          DisplaySource.BY_BLOCK_ENTITY.add(steamerType, STEAMER_DISPLAY_SOURCE.get());
          DisplaySource.BY_BLOCK_ENTITY.add(steamerType, VOLUME_BAR_DISPLAY_SOURCE.get());
        });
  }
}
