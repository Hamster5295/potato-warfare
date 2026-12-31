package io.github.hamster5295.potatowarfare.content.blocks.scope;

import io.github.hamster5295.potatowarfare.common.binding.BoundBlockItem;
import io.github.hamster5295.potatowarfare.common.seat.SeatLikeResolver;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Block item for the Spyglass Scope, carrying a pre-placement seat binding. */
public final class ScopeBlockItem extends BoundBlockItem {
  public ScopeBlockItem(final Block block, final Properties properties) {
    super(block, properties);
  }

  @Override
  protected String bindingTag() {
    return ScopeBlockEntity.SEAT_BINDING_TAG;
  }

  @Override
  protected BlockEntityType<?> blockEntityType() {
    return ScopeContent.BLOCK_ENTITY.get();
  }

  @Override
  protected String boundTooltipKey() {
    return "tooltip.create_aeronautics_potato_warfare.scope.seat_bound";
  }

  @Override
  protected String unbindTooltipKey() {
    return "tooltip.create_aeronautics_potato_warfare.scope.seat_unbind";
  }

  @Override
  protected String boundMessageKey() {
    return "message.create_aeronautics_potato_warfare.scope.seat_bound";
  }

  @Override
  protected String unboundMessageKey() {
    return "message.create_aeronautics_potato_warfare.scope.seat_unbound";
  }

  @Override
  public boolean canBindAt(final Level level, final BlockPos pos) {
    return SeatLikeResolver.isSeatLike(level, pos);
  }
}
