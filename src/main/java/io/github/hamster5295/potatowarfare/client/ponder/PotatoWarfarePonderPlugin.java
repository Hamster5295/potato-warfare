package io.github.hamster5295.potatowarfare.client.ponder;

import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import io.github.hamster5295.potatowarfare.client.content.blocks.steamer.ponder.SteamerPonderScenes;
import io.github.hamster5295.potatowarfare.content.blocks.steamer.SteamerContent;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Registers the Honeycomb Steamer's Ponder scenes and Ponder tags. */
public final class PotatoWarfarePonderPlugin implements PonderPlugin {
  @Override
  public String getModId() {
    return PotatoWarfareMod.MODID;
  }

  @Override
  public void registerScenes(final PonderSceneRegistrationHelper<ResourceLocation> helper) {
    final ResourceLocation steamer = SteamerContent.ITEM.getId();
    helper
        .forComponents(steamer)
        .addStoryBoard("honeycomb_steamer/basics", SteamerPonderScenes::basics)
        .addStoryBoard("honeycomb_steamer/protection", SteamerPonderScenes::protection)
        .addStoryBoard("honeycomb_steamer/multiple_steamers", SteamerPonderScenes::multipleSteamers)
        .addStoryBoard("honeycomb_steamer/multiblock", SteamerPonderScenes::multiblock);
  }

  @Override
  public void registerTags(final PonderTagRegistrationHelper<ResourceLocation> helper) {
    final ResourceLocation steamer = SteamerContent.ITEM.getId();
    helper.addTagToComponent(steamer, AllCreatePonderTags.DISPLAY_SOURCES);
    helper.addTagToComponent(steamer, AllCreatePonderTags.ARM_TARGETS);
  }
}
