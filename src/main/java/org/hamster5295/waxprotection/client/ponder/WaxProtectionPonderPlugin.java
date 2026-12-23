package org.hamster5295.waxprotection.client.ponder;

import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import org.hamster5295.waxprotection.CreateAeronauticsWaxProtection;

/** Registers the Honeycomb Steamer's Ponder scenes and Ponder tags. */
public final class WaxProtectionPonderPlugin implements PonderPlugin {
  @Override
  public String getModId() {
    return CreateAeronauticsWaxProtection.MODID;
  }

  @Override
  public void registerScenes(final PonderSceneRegistrationHelper<ResourceLocation> helper) {
    final ResourceLocation steamer = CreateAeronauticsWaxProtection.HONEYCOMB_STEAMER_ITEM.getId();
    helper
        .forComponents(steamer)
        .addStoryBoard("honeycomb_steamer/basics", HoneycombSteamerPonderScenes::basics)
        .addStoryBoard("honeycomb_steamer/multiblock", HoneycombSteamerPonderScenes::multiblock)
        .addStoryBoard("honeycomb_steamer/protection", HoneycombSteamerPonderScenes::protection);
  }

  @Override
  public void registerTags(final PonderTagRegistrationHelper<ResourceLocation> helper) {
    final ResourceLocation steamer = CreateAeronauticsWaxProtection.HONEYCOMB_STEAMER_ITEM.getId();
    helper.addTagToComponent(steamer, AllCreatePonderTags.DISPLAY_SOURCES);
    helper.addTagToComponent(steamer, AllCreatePonderTags.ARM_TARGETS);
  }
}
