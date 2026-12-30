package io.github.hamster5295.potatowarfare.content.blocks.scope;

import io.github.hamster5295.potatowarfare.common.binding.SableBlockBinding;
import io.github.hamster5295.potatowarfare.common.seat.SeatLikeResolver;
import io.github.hamster5295.potatowarfare.integration.sable.SableSeatSpace;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Handles pre-placement seat binding for the Spyglass Scope. */
public final class ScopeBindingEvents {
  private ScopeBindingEvents() {}

  public static void onRightClickBlock(final PlayerInteractEvent.RightClickBlock event) {
    final Player player = event.getEntity();
    final ItemStack stack = event.getItemStack();
    if (!(stack.getItem() instanceof ScopeBlockItem) || player.isShiftKeyDown()) {
      return;
    }
    final Level level = event.getLevel();
    final BlockPos pos = event.getPos();
    if (!SeatLikeResolver.isSeatLike(level, pos)) {
      return;
    }

    event.setCanceled(true);
    event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    if (level.isClientSide || !(player instanceof ServerPlayer)) {
      return;
    }

    final UUID subLevelId = SableSeatSpace.containingSubLevelId(level, pos);
    ScopeBlockItem.setBinding(stack, new SableBlockBinding(level.dimension(), pos, subLevelId));
    player.displayClientMessage(
        Component.translatable(
            "message.create_aeronautics_potato_warfare.scope.seat_bound",
            pos.getX(),
            pos.getY(),
            pos.getZ()),
        true);
    level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.75F, 1.0F);
  }
}
