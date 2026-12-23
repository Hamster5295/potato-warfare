package org.hamster5295.waxprotection.integration.create.projectile;

import com.simibubi.create.api.registry.CreateRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.hamster5295.waxprotection.bootstrap.WaxProtectionMod;

/** Registers custom Create potato-projectile hit action codecs. */
public final class PotatoProjectileIntegration {
  private PotatoProjectileIntegration() {}

  public static void register(final IEventBus modEventBus) {
    modEventBus.addListener(PotatoProjectileIntegration::onRegister);
  }

  private static void onRegister(final RegisterEvent event) {
    event.register(
        CreateRegistries.POTATO_PROJECTILE_BLOCK_HIT_ACTION,
        ResourceLocation.fromNamespaceAndPath(WaxProtectionMod.MODID, "ignite_area"),
        () -> IgniteAreaAction.CODEC);
    event.register(
        CreateRegistries.POTATO_PROJECTILE_BLOCK_HIT_ACTION,
        ResourceLocation.fromNamespaceAndPath(WaxProtectionMod.MODID, "explode"),
        () -> ExplodeBlockAction.CODEC);
    event.register(
        CreateRegistries.POTATO_PROJECTILE_ENTITY_HIT_ACTION,
        ResourceLocation.fromNamespaceAndPath(WaxProtectionMod.MODID, "explode_entity"),
        () -> ExplodeEntityAction.CODEC);
  }
}
