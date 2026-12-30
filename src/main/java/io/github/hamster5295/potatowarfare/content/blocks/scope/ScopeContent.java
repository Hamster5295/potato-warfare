package io.github.hamster5295.potatowarfare.content.blocks.scope;

import io.github.hamster5295.potatowarfare.api.PotatoWarfareCapabilities;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registration entry point for the Spyglass Scope block. */
public final class ScopeContent {
  private static final DeferredRegister.Blocks BLOCKS =
      DeferredRegister.createBlocks(PotatoWarfareMod.MODID);
  private static final DeferredRegister.Items ITEMS =
      DeferredRegister.createItems(PotatoWarfareMod.MODID);
  private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
      DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, PotatoWarfareMod.MODID);

  public static final DeferredBlock<ScopeBlock> BLOCK =
      BLOCKS.register("spyglass_scope", () -> new ScopeBlock(ScopeBlock.createProperties()));

  public static final DeferredItem<BlockItem> ITEM =
      ITEMS.register("spyglass_scope", () -> new BlockItem(BLOCK.get(), new Item.Properties()));

  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ScopeBlockEntity>>
      BLOCK_ENTITY =
          BLOCK_ENTITIES.register(
              "spyglass_scope",
              () -> BlockEntityType.Builder.of(ScopeBlockEntity::new, BLOCK.get()).build(null));

  private ScopeContent() {}

  public static void register(final IEventBus modEventBus) {
    BLOCKS.register(modEventBus);
    ITEMS.register(modEventBus);
    BLOCK_ENTITIES.register(modEventBus);
    modEventBus.addListener(ScopeContent::registerCapabilities);
  }

  private static void registerCapabilities(final RegisterCapabilitiesEvent event) {
    event.registerBlockEntity(
        PotatoWarfareCapabilities.AIM_DIRECTION, BLOCK_ENTITY.get(), (scope, side) -> scope);
  }
}
