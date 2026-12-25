package io.github.hamster5295.potatowarfare.content.blocks.turret;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.block.IBE;
import io.github.hamster5295.potatowarfare.common.inventory.InventoryDrops;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Kinetic base and controller of the 1x2x1 Potato Turret multiblock. */
public class PotatoTurretBlock extends KineticBlock
    implements IBE<PotatoTurretBlockEntity>, ICogWheel {
  public static final EnumProperty<Direction> UP = EnumProperty.create("up", Direction.class);

  public PotatoTurretBlock(final BlockBehaviour.Properties properties) {
    super(properties);
    this.registerDefaultState(this.stateDefinition.any().setValue(UP, Direction.UP));
  }

  public static Direction getUp(final BlockState state) {
    return state.getValue(UP);
  }

  @Override
  protected void createBlockStateDefinition(
      final StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(UP);
  }

  public static BlockBehaviour.Properties createProperties() {
    return BlockBehaviour.Properties.of()
        .mapColor(MapColor.METAL)
        .strength(3.5F)
        .requiresCorrectToolForDrops()
        .noOcclusion();
  }

  @Override
  public Direction.Axis getRotationAxis(final BlockState state) {
    return state.getValue(UP).getAxis();
  }

  @Override
  public boolean hasShaftTowards(
      final LevelReader level, final BlockPos pos, final BlockState state, final Direction face) {
    return face == state.getValue(UP).getOpposite();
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
  public BlockState getStateForPlacement(final BlockPlaceContext context) {
    final Direction up = context.getClickedFace();
    final BlockPos topPos = context.getClickedPos().relative(up);
    if (!context.getLevel().getBlockState(topPos).canBeReplaced(context)) {
      return null;
    }
    return this.defaultBlockState().setValue(UP, up);
  }

  @Override
  public void setPlacedBy(
      final Level level,
      final BlockPos pos,
      final BlockState state,
      @Nullable final LivingEntity placer,
      final ItemStack stack) {
    super.setPlacedBy(level, pos, state, placer, stack);
    if (level.isClientSide) {
      return;
    }
    final Direction up = state.getValue(UP);
    final BlockPos topPos = pos.relative(up);
    if (level.getBlockState(topPos).canBeReplaced()) {
      level.setBlock(
          topPos,
          PotatoTurretContent.TOP_BLOCK.get().defaultBlockState().setValue(UP, up),
          Block.UPDATE_ALL);
    } else {
      level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
      Block.popResource(
          level,
          pos,
          stack.isEmpty() ? new ItemStack(PotatoTurretContent.ITEM.get()) : stack.copyWithCount(1));
    }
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
    if (level.getBlockEntity(pos) instanceof PotatoTurretBlockEntity turret) {
      return turret.handleUseItemOn(stack, level, player, hand);
    }
    return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
  }

  @Override
  public void onRemove(
      final BlockState state,
      final Level level,
      final BlockPos pos,
      final BlockState newState,
      final boolean movedByPiston) {
    if (!state.is(newState.getBlock()) && !movedByPiston) {
      final Direction up = state.getValue(UP);
      if (!level.isClientSide
          && level.getBlockEntity(pos) instanceof PotatoTurretBlockEntity turret) {
        InventoryDrops.dropInventory(
            level,
            turret.getInventory(),
            pos.getX() + 0.5 + up.getStepX() * 0.5,
            pos.getY() + 0.5 + up.getStepY() * 0.5,
            pos.getZ() + 0.5 + up.getStepZ() * 0.5,
            true);
      }
      final BlockPos topPos = pos.relative(up);
      if (level.getBlockState(topPos).is(PotatoTurretContent.TOP_BLOCK.get())) {
        level.setBlock(topPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
      }
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }

  @Override
  public PushReaction getPistonPushReaction(final BlockState state) {
    return PushReaction.BLOCK;
  }

  @Override
  public Class<PotatoTurretBlockEntity> getBlockEntityClass() {
    return PotatoTurretBlockEntity.class;
  }

  @Override
  public BlockEntityType<? extends PotatoTurretBlockEntity> getBlockEntityType() {
    return PotatoTurretContent.BLOCK_ENTITY.get();
  }
}
