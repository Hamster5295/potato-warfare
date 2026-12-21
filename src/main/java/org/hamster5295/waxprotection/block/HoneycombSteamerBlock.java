package org.hamster5295.waxprotection.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.hamster5295.waxprotection.CreateAeronauticsWaxProtection;
import org.hamster5295.waxprotection.WaxProtectionRules;
import org.hamster5295.waxprotection.blockentity.HoneycombSteamerBlockEntity;
import org.hamster5295.waxprotection.multiblock.MultiblockManager;
import org.hamster5295.waxprotection.protection.ProtectionService;

public class HoneycombSteamerBlock extends BaseEntityBlock {
  public static final MapCodec<HoneycombSteamerBlock> CODEC =
      simpleCodec(HoneycombSteamerBlock::new);
  public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
  public static final BooleanProperty LIT = BlockStateProperties.LIT;

  public HoneycombSteamerBlock(final BlockBehaviour.Properties properties) {
    super(properties);
    this.registerDefaultState(
        this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
  }

  public static BlockBehaviour.Properties createProperties() {
    return BlockBehaviour.Properties.of()
        .mapColor(MapColor.STONE)
        .requiresCorrectToolForDrops()
        .strength(3.5F)
        .lightLevel(state -> state.getValue(LIT) ? 13 : 0);
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(
      final StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING, LIT);
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(final BlockPlaceContext context) {
    return this.defaultBlockState()
        .setValue(FACING, context.getHorizontalDirection().getOpposite())
        .setValue(LIT, false);
  }

  @Override
  protected BlockState rotate(final BlockState state, final Rotation rotation) {
    return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
  }

  @Override
  protected BlockState mirror(final BlockState state, final Mirror mirror) {
    return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
  }

  @Override
  protected RenderShape getRenderShape(final BlockState state) {
    return RenderShape.MODEL;
  }

  @Override
  protected InteractionResult useWithoutItem(
      final BlockState state,
      final Level level,
      final BlockPos pos,
      final Player player,
      final BlockHitResult hitResult) {
    if (level.isClientSide) {
      return InteractionResult.SUCCESS;
    }

    if (!(level.getBlockEntity(pos) instanceof HoneycombSteamerBlockEntity steamer)) {
      return InteractionResult.PASS;
    }
    final HoneycombSteamerBlockEntity controller = steamer.resolveController();
    if (controller == null) {
      return InteractionResult.PASS;
    }

    if (!ProtectionService.isOnPhysicalBody(level, pos)) {
      if (level instanceof ServerLevel serverLevel) {
        emitRefusalSmoke(serverLevel, pos);
      }
      return InteractionResult.CONSUME;
    }

    if (player instanceof ServerPlayer serverPlayer) {
      serverPlayer.openMenu(controller, controller.getBlockPos());
    }
    return InteractionResult.CONSUME;
  }

  @Nullable
  @Override
  protected MenuProvider getMenuProvider(
      final BlockState state, final Level level, final BlockPos pos) {
    // Spectators and mods querying the menu provider must not bypass the physical-body requirement.
    if (!ProtectionService.isOnPhysicalBody(level, pos)) {
      return null;
    }
    if (!(level.getBlockEntity(pos) instanceof HoneycombSteamerBlockEntity steamer)) {
      return null;
    }
    return steamer.resolveController();
  }

  @Override
  public void setPlacedBy(
      final Level level,
      final BlockPos pos,
      final BlockState state,
      @Nullable final LivingEntity placer,
      final ItemStack stack) {
    super.setPlacedBy(level, pos, state, placer, stack);
    if (level instanceof ServerLevel serverLevel) {
      MultiblockManager.tryForm(serverLevel, pos);
    }
  }

  private static void emitRefusalSmoke(final ServerLevel level, final BlockPos pos) {
    final double x = pos.getX() + 0.5;
    final double y = pos.getY() + 1.05;
    final double z = pos.getZ() + 0.5;
    level.sendParticles(ParticleTypes.SMOKE, x, y, z, 10, 0.2, 0.1, 0.2, 0.015);
  }

  @Override
  protected boolean hasAnalogOutputSignal(final BlockState state) {
    return true;
  }

  @Override
  protected int getAnalogOutputSignal(
      final BlockState state, final Level level, final BlockPos pos) {
    if (level.isClientSide) {
      // The server calculates and syncs comparator output; server config is not available on
      // clients.
      return 0;
    }
    if (level.getBlockEntity(pos) instanceof HoneycombSteamerBlockEntity steamer) {
      final HoneycombSteamerBlockEntity controller = steamer.resolveController();
      if (controller != null) {
        return WaxProtectionRules.comparatorSignal(
            controller.getCapacity(), controller.getCapacityLimit());
      }
    }
    return 0;
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
    return new HoneycombSteamerBlockEntity(pos, state);
  }

  @Nullable
  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      final Level level, final BlockState state, final BlockEntityType<T> type) {
    if (level.isClientSide) {
      return null;
    }
    return createTickerHelper(
        type,
        CreateAeronauticsWaxProtection.HONEYCOMB_STEAMER_BE.get(),
        HoneycombSteamerBlockEntity::serverTick);
  }

  @Override
  protected void onRemove(
      final BlockState state,
      final Level level,
      final BlockPos pos,
      final BlockState newState,
      final boolean movedByPiston) {
    if (!state.is(newState.getBlock())
        && level instanceof ServerLevel serverLevel
        && level.getBlockEntity(pos) instanceof HoneycombSteamerBlockEntity steamer) {
      // Dissolve the multiblock before the block entity disappears, then drop only this
      // block's own inventory. Members own no shared items; the controller owns them.
      MultiblockManager.onSteamerRemoved(serverLevel, pos, steamer);
      for (int slot = 0; slot < steamer.getOwnInventory().getSlots(); slot++) {
        final ItemStack stack = steamer.getOwnInventory().getStackInSlot(slot);
        if (!stack.isEmpty()) {
          Containers.dropItemStack(
              level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
        }
      }
      level.updateNeighbourForOutputSignal(pos, this);
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }
}
