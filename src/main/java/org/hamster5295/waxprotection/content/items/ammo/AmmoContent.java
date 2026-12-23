package org.hamster5295.waxprotection.content.items.ammo;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.hamster5295.waxprotection.bootstrap.WaxProtectionMod;

/** Registration entry point for standalone ammo items. */
public final class AmmoContent {
  private static final DeferredRegister.Items ITEMS =
      DeferredRegister.createItems(WaxProtectionMod.MODID);
  private static final DeferredRegister.DataComponents DATA_COMPONENTS =
      DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, WaxProtectionMod.MODID);

  public static final DeferredHolder<DataComponentType<?>, DataComponentType<AmmoBehavior>>
      AMMO_BEHAVIOR =
          DATA_COMPONENTS.registerComponentType(
              "ammo_behavior", builder -> builder.persistent(AmmoBehavior.CODEC).cacheEncoding());

  public static final DeferredItem<Item> INCENDIARY_HONEYCOMB_SHELL =
      registerShell("incendiary_honeycomb_shell", new AmmoBehavior(1, 1, false, 64.0, 0.15F));

  public static final DeferredItem<Item> EXPLOSIVE_HONEYCOMB_SHELL =
      registerShell("explosive_honeycomb_shell", new AmmoBehavior(1, 1, false, 64.0, 0.15F));

  public static final DeferredItem<Item> TRACKING_HONEYCOMB_SHELL =
      registerShell("tracking_honeycomb_shell", new AmmoBehavior(1, 1, true, 64.0, 0.18F));

  public static final DeferredItem<Item> BURST_HONEYCOMB_SHELL =
      registerShell("burst_honeycomb_shell", new AmmoBehavior(3, 4, false, 64.0, 0.15F));

  private AmmoContent() {}

  private static DeferredItem<Item> registerShell(final String id, final AmmoBehavior behavior) {
    return ITEMS.register(
        id,
        () ->
            new Item(new Item.Properties().stacksTo(16).component(AMMO_BEHAVIOR.get(), behavior)));
  }

  public static void register(final IEventBus modEventBus) {
    ITEMS.register(modEventBus);
    DATA_COMPONENTS.register(modEventBus);
  }

  public static AmmoBehavior behavior(final ItemStack stack) {
    final AmmoBehavior behavior = stack.get(AMMO_BEHAVIOR.get());
    return behavior != null ? behavior : AmmoBehavior.DEFAULT;
  }
}
