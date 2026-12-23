package io.github.hamster5295.farmingwarfare.content.items.ammo;

import io.github.hamster5295.farmingwarfare.bootstrap.FarmingWarfareMod;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Shared data components for custom potato-cannon ammo items. */
public final class AmmoComponents {
  private static final DeferredRegister.DataComponents DATA_COMPONENTS =
      DeferredRegister.createDataComponents(
          Registries.DATA_COMPONENT_TYPE, FarmingWarfareMod.MODID);

  public static final DeferredHolder<DataComponentType<?>, DataComponentType<AmmoBehavior>>
      AMMO_BEHAVIOR =
          DATA_COMPONENTS.registerComponentType(
              "ammo_behavior", builder -> builder.persistent(AmmoBehavior.CODEC).cacheEncoding());

  private AmmoComponents() {}

  public static void register(final IEventBus modEventBus) {
    DATA_COMPONENTS.register(modEventBus);
  }

  public static AmmoBehavior behavior(final ItemStack stack) {
    return AmmoBehaviors.resolve(stack);
  }
}
