package org.hamster5295.waxprotection.client.ponder;

import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import org.hamster5295.waxprotection.bootstrap.WaxProtectionMod;
import org.hamster5295.waxprotection.client.content.blocks.steamer.ponder.SteamerPonderScenes;
import org.hamster5295.waxprotection.content.blocks.steamer.SteamerContent;

/** Registers the Honeycomb Steamer's Ponder scenes and Ponder tags. */
public final class WaxProtectionPonderPlugin implements PonderPlugin {
  @Override
  public String getModId() {
    return WaxProtectionMod.MODID;
  }

  @Override
  public void registerScenes(final PonderSceneRegistrationHelper<ResourceLocation> helper) {
    final ResourceLocation steamer = SteamerContent.ITEM.getId();
    helper
        .forComponents(steamer)
        .addStoryBoard("honeycomb_steamer/basics", SteamerPonderScenes::basics)
        .addStoryBoard("honeycomb_steamer/multiblock", SteamerPonderScenes::multiblock)
        .addStoryBoard("honeycomb_steamer/protection", SteamerPonderScenes::protection);
  }

  @Override
  public void registerTags(final PonderTagRegistrationHelper<ResourceLocation> helper) {
    final ResourceLocation steamer = SteamerContent.ITEM.getId();
    helper.addTagToComponent(steamer, AllCreatePonderTags.DISPLAY_SOURCES);
    helper.addTagToComponent(steamer, AllCreatePonderTags.ARM_TARGETS);
  }
}
