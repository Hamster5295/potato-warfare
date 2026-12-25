package io.github.hamster5295.potatowarfare.content.blocks.turret;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Invisible collision partner occupying the upper half of the 1x2x1 Potato Turret. */
public class PotatoTurretTopBlock extends BaseEntityBlock {
  public static final MapCodec<PotatoTurretTopBlock> CODEC = simpleCodec(PotatoTurretTopBlock::new);

  public PotatoTurretTopBlock(final BlockBehaviour.Properties properties) {
    super(properties);
  }

  public static BlockBehaviour.Properties createProperties() {
    return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5F).noOcclusion();
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }

  @Override
  protected RenderShape getRenderShape(final BlockState state) {
    return RenderShape.INVISIBLE;
  }

  @Override
  public net.minecraft.world.level.material.PushReaction getPistonPushReaction(
      final BlockState state) {
    return net.minecraft.world.level.material.PushReaction.BLOCK;
  }

  @Override
  protected VoxelShape getShape(
      final BlockState state,
      final BlockGetter level,
      final BlockPos pos,
      final CollisionContext context) {
    return Shapes.block();
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
    return new PotatoTurretTopBlockEntity(pos, state);
  }

  @Override
  protected boolean canSurvive(
      final BlockState state, final LevelReader level, final BlockPos pos) {
    return level.getBlockState(pos.below()).is(PotatoTurretContent.BLOCK.get());
  }

  @Override
  protected BlockState updateShape(
      final BlockState state,
      final Direction direction,
      final BlockState neighborState,
      final LevelAccessor level,
      final BlockPos pos,
      final BlockPos neighborPos) {
    if (direction == Direction.DOWN && !neighborState.is(PotatoTurretContent.BLOCK.get())) {
      return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
    }
    return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(final BlockPlaceContext context) {
    return null;
  }

  @Override
  protected ItemInteractionResult useItemOn(
      final ItemStack stack,
      final BlockState state,
      final Level level,
      final BlockPos pos,
      final Player player,
      final InteractionHand hand,
      final BlockHitResult hitResult) {
    final PotatoTurretBlockEntity controller = this.getController(level, pos);
    if (controller == null) {
      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    return controller.handleUseItemOn(stack, level, player, hand);
  }

  @Nullable
  private PotatoTurretBlockEntity getController(final BlockGetter level, final BlockPos pos) {
    if (level.getBlockEntity(pos.below()) instanceof PotatoTurretBlockEntity turret
        && turret.isController()) {
      return turret;
    }
    return null;
  }

  @Override
  protected void onRemove(
      final BlockState state,
      final Level level,
      final BlockPos pos,
      final BlockState newState,
      final boolean movedByPiston) {
    if (!state.is(newState.getBlock()) && !movedByPiston && !level.isClientSide) {
      final BlockPos basePos = pos.below();
      if (level.getBlockState(basePos).is(PotatoTurretContent.BLOCK.get())) {
        level.setBlock(
            basePos,
            net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
            Block.UPDATE_ALL);
      }
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }
}
