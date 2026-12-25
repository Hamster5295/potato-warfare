package io.github.hamster5295.potatowarfare.content.blocks.turret;

import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registration entry point for the Potato Turret block feature. */
public final class PotatoTurretContent {
  private static final DeferredRegister.Blocks BLOCKS =
      DeferredRegister.createBlocks(PotatoWarfareMod.MODID);
  private static final DeferredRegister.Items ITEMS =
      DeferredRegister.createItems(PotatoWarfareMod.MODID);
  private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
      DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, PotatoWarfareMod.MODID);

  public static final DeferredBlock<PotatoTurretBlock> BLOCK =
      BLOCKS.register(
          "potato_turret", () -> new PotatoTurretBlock(PotatoTurretBlock.createProperties()));

  public static final DeferredBlock<PotatoTurretTopBlock> TOP_BLOCK =
      BLOCKS.register(
          "potato_turret_top",
          () -> new PotatoTurretTopBlock(PotatoTurretTopBlock.createProperties()));

  public static final DeferredItem<PotatoTurretBlockItem> ITEM =
      ITEMS.register(
          "potato_turret", () -> new PotatoTurretBlockItem(BLOCK.get(), new Item.Properties()));

  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PotatoTurretBlockEntity>>
      BLOCK_ENTITY =
          BLOCK_ENTITIES.register(
              "potato_turret",
              () ->
                  BlockEntityType.Builder.of(
                          (pos, state) -> new PotatoTurretBlockEntity(pos, state), BLOCK.get())
                      .build(null));

  public static final DeferredHolder<
          BlockEntityType<?>, BlockEntityType<PotatoTurretTopBlockEntity>>
      TOP_BLOCK_ENTITY =
          BLOCK_ENTITIES.register(
              "potato_turret_top",
              () ->
                  BlockEntityType.Builder.of(
                          (pos, state) -> new PotatoTurretTopBlockEntity(pos, state),
                          TOP_BLOCK.get())
                      .build(null));

  private PotatoTurretContent() {}

  public static void register(final IEventBus modEventBus) {
    BLOCKS.register(modEventBus);
    ITEMS.register(modEventBus);
    BLOCK_ENTITIES.register(modEventBus);
    modEventBus.addListener(PotatoTurretContent::registerCapabilities);
  }

  private static void registerCapabilities(final RegisterCapabilitiesEvent event) {
    event.registerBlockEntity(
        Capabilities.ItemHandler.BLOCK,
        BLOCK_ENTITY.get(),
        (turret, side) -> turret.getInventory());
    event.registerBlockEntity(
        Capabilities.ItemHandler.BLOCK,
        TOP_BLOCK_ENTITY.get(),
        (top, side) -> {
          final PotatoTurretBlockEntity controller = top.getController();
          return controller != null ? controller.getInventory() : null;
        });
  }
}
