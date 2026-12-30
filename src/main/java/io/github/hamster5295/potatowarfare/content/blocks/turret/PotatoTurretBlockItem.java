package io.github.hamster5295.potatowarfare.content.blocks.turret;

import io.github.hamster5295.potatowarfare.common.binding.SableBlockBinding;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Block item for the Potato Turret, carrying a pre-placement aim-source binding. */
public final class PotatoTurretBlockItem extends BlockItem {
  public PotatoTurretBlockItem(final Block block, final Properties properties) {
    super(block, properties);
  }

  @Override
  public boolean isFoil(final ItemStack stack) {
    return getBinding(stack) != null;
  }

  @Override
  public void appendHoverText(
      final ItemStack stack,
      final TooltipContext tooltipContext,
      final List<Component> tooltipComponents,
      final TooltipFlag tooltipFlag) {
    super.appendHoverText(stack, tooltipContext, tooltipComponents, tooltipFlag);
    final SableBlockBinding binding = getBinding(stack);
    if (binding == null) {
      return;
    }
    final BlockPos pos = binding.pos();
    if (pos == null) {
      return;
    }
    tooltipComponents.add(
        Component.translatable(
                "tooltip.create_aeronautics_potato_warfare.turret.aim_bound",
                pos.getX(),
                pos.getY(),
                pos.getZ())
            .withStyle(ChatFormatting.GOLD));
    tooltipComponents.add(
        Component.translatable("tooltip.create_aeronautics_potato_warfare.turret.aim_unbind")
            .withStyle(ChatFormatting.GRAY));
  }

  @Override
  public InteractionResultHolder<ItemStack> use(
      final Level level, final Player player, final InteractionHand usedHand) {
    final ItemStack stack = player.getItemInHand(usedHand);
    if (getBinding(stack) == null) {
      return super.use(level, player, usedHand);
    }
    if (level.isClientSide) {
      level.playSound(
          player,
          player.blockPosition(),
          SoundEvents.ITEM_FRAME_REMOVE_ITEM,
          SoundSource.BLOCKS,
          0.75F,
          1.0F);
    } else {
      clearBinding(stack);
      player.displayClientMessage(
          Component.translatable("message.create_aeronautics_potato_warfare.turret.aim_unbound"),
          true);
    }
    return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
  }

  @Nullable
  public static SableBlockBinding getBinding(final ItemStack stack) {
    final CompoundTag tag =
        stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag();
    return SableBlockBinding.readFrom(tag, "AimBinding", "SeatBinding");
  }

  public static void setBinding(final ItemStack stack, final SableBlockBinding binding) {
    final CompoundTag tag =
        stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag();
    binding.writeTo(tag, "AimBinding", "SeatBinding");
    BlockEntity.addEntityType(tag, PotatoTurretContent.BLOCK_ENTITY.get());
    stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
  }

  public static void clearBinding(final ItemStack stack) {
    stack.remove(DataComponents.BLOCK_ENTITY_DATA);
  }
}
