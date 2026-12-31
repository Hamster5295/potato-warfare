package io.github.hamster5295.potatowarfare.common.binding;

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
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Base block item that stores a pre-placement Sable-compatible block binding. */
public abstract class BoundBlockItem extends BlockItem {
  protected BoundBlockItem(final Block block, final Properties properties) {
    super(block, properties);
  }

  protected abstract String bindingTag();

  @Nullable
  protected String legacyBindingTag() {
    return null;
  }

  protected abstract BlockEntityType<?> blockEntityType();

  protected abstract String boundTooltipKey();

  protected abstract String unbindTooltipKey();

  protected abstract String boundMessageKey();

  protected abstract String unboundMessageKey();

  public abstract boolean canBindAt(Level level, BlockPos pos);

  @Nullable
  public SableBlockBinding getBinding(final ItemStack stack) {
    return readBinding(stack, this.bindingTag(), this.legacyBindingTag());
  }

  public void setBinding(final ItemStack stack, final SableBlockBinding binding) {
    writeBinding(
        stack, binding, this.bindingTag(), this.legacyBindingTag(), this.blockEntityType());
  }

  @Override
  public boolean isFoil(final ItemStack stack) {
    return this.getBinding(stack) != null;
  }

  @Override
  public void appendHoverText(
      final ItemStack stack,
      final TooltipContext tooltipContext,
      final List<Component> tooltipComponents,
      final TooltipFlag tooltipFlag) {
    super.appendHoverText(stack, tooltipContext, tooltipComponents, tooltipFlag);
    final SableBlockBinding binding = this.getBinding(stack);
    if (binding == null) {
      return;
    }
    final BlockPos pos = binding.pos();
    if (pos == null) {
      return;
    }
    tooltipComponents.add(
        Component.translatable(this.boundTooltipKey(), pos.getX(), pos.getY(), pos.getZ())
            .withStyle(ChatFormatting.GOLD));
    tooltipComponents.add(
        Component.translatable(this.unbindTooltipKey()).withStyle(ChatFormatting.GRAY));
  }

  @Override
  public InteractionResultHolder<ItemStack> use(
      final Level level, final Player player, final InteractionHand usedHand) {
    final ItemStack stack = player.getItemInHand(usedHand);
    if (this.getBinding(stack) == null) {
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
      removeBinding(stack);
      player.displayClientMessage(Component.translatable(this.unboundMessageKey()), true);
    }
    return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
  }

  @Nullable
  public static SableBlockBinding readBinding(
      final ItemStack stack, final String bindingTag, @Nullable final String legacyTag) {
    final CompoundTag tag =
        stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag();
    return SableBlockBinding.readFrom(tag, bindingTag, legacyTag);
  }

  public static void writeBinding(
      final ItemStack stack,
      final SableBlockBinding binding,
      final String bindingTag,
      @Nullable final String legacyTag,
      final BlockEntityType<?> blockEntityType) {
    final CompoundTag tag =
        stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag();
    binding.writeTo(tag, bindingTag, legacyTag);
    BlockEntity.addEntityType(tag, blockEntityType);
    stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
  }

  public static void removeBinding(final ItemStack stack) {
    stack.remove(DataComponents.BLOCK_ENTITY_DATA);
  }
}
