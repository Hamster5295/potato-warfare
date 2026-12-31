package io.github.hamster5295.potatowarfare.client.ponder;

import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import io.github.hamster5295.potatowarfare.client.content.blocks.scope.ponder.ScopePonderScenes;
import io.github.hamster5295.potatowarfare.client.content.blocks.steamer.ponder.SteamerPonderScenes;
import io.github.hamster5295.potatowarfare.client.content.blocks.turret.ponder.PotatoTurretPonderScenes;
import io.github.hamster5295.potatowarfare.content.blocks.scope.ScopeContent;
import io.github.hamster5295.potatowarfare.content.blocks.steamer.SteamerContent;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretContent;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Registers the Honeycomb Steamer and Potato Turret Ponder scenes and Ponder tags. */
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

    final ResourceLocation turret = PotatoTurretContent.ITEM.getId();
    helper
        .forComponents(turret)
        .addStoryBoard("potato_turret/basics", PotatoTurretPonderScenes::basics)
        .addStoryBoard("potato_turret/manual_aiming", PotatoTurretPonderScenes::manualAiming)
        .addStoryBoard("potato_turret/seat_binding", PotatoTurretPonderScenes::seatBinding);

    final ResourceLocation scope = ScopeContent.ITEM.getId();
    helper
        .forComponents(scope)
        .addStoryBoard("spyglass_scope/basics", ScopePonderScenes::basics)
        .addStoryBoard("spyglass_scope/turret_binding", ScopePonderScenes::turretBinding)
        .addStoryBoard("spyglass_scope/redstone_control", ScopePonderScenes::redstoneControl);
  }

  @Override
  public void registerTags(final PonderTagRegistrationHelper<ResourceLocation> helper) {
    final ResourceLocation steamer = SteamerContent.ITEM.getId();
    helper.addTagToComponent(steamer, AllCreatePonderTags.DISPLAY_SOURCES);
    helper.addTagToComponent(steamer, AllCreatePonderTags.ARM_TARGETS);

    final ResourceLocation turret = PotatoTurretContent.ITEM.getId();
    helper.addTagToComponent(turret, AllCreatePonderTags.KINETIC_APPLIANCES);
    helper.addTagToComponent(turret, AllCreatePonderTags.ARM_TARGETS);
  }
}
