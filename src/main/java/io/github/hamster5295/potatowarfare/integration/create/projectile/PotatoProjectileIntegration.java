package io.github.hamster5295.potatowarfare.integration.create.projectile;

import com.simibubi.create.api.registry.CreateRegistries;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Registers custom Create potato-projectile hit action codecs. */
public final class PotatoProjectileIntegration {
  private PotatoProjectileIntegration() {}

  public static void register(final IEventBus modEventBus) {
    modEventBus.addListener(PotatoProjectileIntegration::onRegister);
  }

  private static void onRegister(final RegisterEvent event) {
    event.register(
        CreateRegistries.POTATO_PROJECTILE_BLOCK_HIT_ACTION,
        ResourceLocation.fromNamespaceAndPath(PotatoWarfareMod.MODID, "ignite_area"),
        () -> IgniteAreaAction.CODEC);
    event.register(
        CreateRegistries.POTATO_PROJECTILE_BLOCK_HIT_ACTION,
        ResourceLocation.fromNamespaceAndPath(PotatoWarfareMod.MODID, "explode"),
        () -> ExplodeBlockAction.CODEC);
    event.register(
        CreateRegistries.POTATO_PROJECTILE_BLOCK_HIT_ACTION,
        ResourceLocation.fromNamespaceAndPath(PotatoWarfareMod.MODID, "explode_ignite"),
        () -> ExplodeIgniteBlockAction.CODEC);
    event.register(
        CreateRegistries.POTATO_PROJECTILE_ENTITY_HIT_ACTION,
        ResourceLocation.fromNamespaceAndPath(PotatoWarfareMod.MODID, "explode_entity"),
        () -> ExplodeEntityAction.CODEC);
    event.register(
        CreateRegistries.POTATO_PROJECTILE_ENTITY_HIT_ACTION,
        ResourceLocation.fromNamespaceAndPath(PotatoWarfareMod.MODID, "explode_ignite_entity"),
        () -> ExplodeIgniteEntityAction.CODEC);
    event.register(
        CreateRegistries.POTATO_PROJECTILE_ENTITY_HIT_ACTION,
        ResourceLocation.fromNamespaceAndPath(PotatoWarfareMod.MODID, "burst_bypass"),
        () -> BurstBypassAction.CODEC);
  }
}
