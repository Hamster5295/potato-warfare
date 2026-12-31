package io.github.hamster5295.potatowarfare.common.binding;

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

/** Handles pre-placement binding for all {@link BoundBlockItem} items. */
public final class BlockBindingEvents {
  private BlockBindingEvents() {}

  public static void onRightClickBlock(final PlayerInteractEvent.RightClickBlock event) {
    final Player player = event.getEntity();
    final ItemStack stack = event.getItemStack();
    if (!(stack.getItem() instanceof BoundBlockItem item) || player.isShiftKeyDown()) {
      return;
    }
    final Level level = event.getLevel();
    final BlockPos pos = event.getPos();
    if (!item.canBindAt(level, pos)) {
      return;
    }

    event.setCanceled(true);
    event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    if (level.isClientSide || !(player instanceof ServerPlayer)) {
      return;
    }

    final UUID subLevelId = SableSeatSpace.containingSubLevelId(level, pos);
    item.setBinding(stack, new SableBlockBinding(level.dimension(), pos, subLevelId));
    player.displayClientMessage(
        Component.translatable(item.boundMessageKey(), pos.getX(), pos.getY(), pos.getZ()), true);
    level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.75F, 1.0F);
  }
}
