package io.github.hamster5295.farmingwarfare.content.blocks.steamer;

import io.github.hamster5295.farmingwarfare.bootstrap.FarmingWarfareMod;
import io.github.hamster5295.farmingwarfare.content.blocks.steamer.menu.SteamerMenu;
import io.github.hamster5295.farmingwarfare.core.protection.ProtectionParticipantRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registration entry point for the Honeycomb Steamer block feature. */
public final class SteamerContent {
  private static final DeferredRegister.Blocks BLOCKS =
      DeferredRegister.createBlocks(FarmingWarfareMod.MODID);
  private static final DeferredRegister.Items ITEMS =
      DeferredRegister.createItems(FarmingWarfareMod.MODID);
  private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
      DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FarmingWarfareMod.MODID);
  private static final DeferredRegister<MenuType<?>> MENUS =
      DeferredRegister.create(Registries.MENU, FarmingWarfareMod.MODID);

  public static final DeferredBlock<SteamerBlock> BLOCK =
      BLOCKS.register("honeycomb_steamer", () -> new SteamerBlock(SteamerBlock.createProperties()));

  public static final DeferredItem<BlockItem> ITEM =
      ITEMS.registerSimpleBlockItem("honeycomb_steamer", BLOCK);

  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamerBlockEntity>>
      BLOCK_ENTITY =
          BLOCK_ENTITIES.register(
              "honeycomb_steamer",
              () -> BlockEntityType.Builder.of(SteamerBlockEntity::new, BLOCK.get()).build(null));

  public static final DeferredHolder<MenuType<?>, MenuType<SteamerMenu>> MENU =
      MENUS.register(
          "honeycomb_steamer",
          () ->
              IMenuTypeExtension.create(
                  (containerId, inventory, data) ->
                      new SteamerMenu(containerId, inventory, data.readBlockPos())));

  private SteamerContent() {}

  public static void register(final IEventBus modEventBus) {
    BLOCKS.register(modEventBus);
    ITEMS.register(modEventBus);
    BLOCK_ENTITIES.register(modEventBus);
    MENUS.register(modEventBus);
    modEventBus.addListener(SteamerContent::registerCapabilities);
  }

  public static void registerProtection(final ProtectionParticipantRegistry registry) {
    registry.register(new SteamerParticipantProvider());
  }

  private static void registerCapabilities(final RegisterCapabilitiesEvent event) {
    // Exposes the input and fuel slots to hoppers, Create funnels, mechanical arms, etc.
    event.registerBlockEntity(
        Capabilities.ItemHandler.BLOCK,
        BLOCK_ENTITY.get(),
        (steamer, side) -> steamer.getInventory());
  }
}
