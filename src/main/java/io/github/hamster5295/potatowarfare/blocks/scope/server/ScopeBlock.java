package io.github.hamster5295.potatowarfare.blocks.scope.server;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import io.github.hamster5295.potatowarfare.aiming.AimMountBlockHelper;
import io.github.hamster5295.potatowarfare.blocks.scope.ScopeClientBridge;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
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

/** Mounted spyglass block. The bracket collides; the rotating spyglass has no collision. */
public class ScopeBlock extends BaseEntityBlock implements IWrenchable {
  public static final MapCodec<ScopeBlock> CODEC = simpleCodec(ScopeBlock::new);
  public static final EnumProperty<Direction> UP = EnumProperty.create("up", Direction.class);
  public static final EnumProperty<Direction> FRONT = EnumProperty.create("front", Direction.class);
  private static final VoxelShape[] SHAPES = createShapes();

  public ScopeBlock(final BlockBehaviour.Properties properties) {
    super(properties);
    this.registerDefaultState(
        this.stateDefinition.any().setValue(UP, Direction.UP).setValue(FRONT, Direction.NORTH));
  }

  public static Direction getUp(final BlockState state) {
    return state.getValue(UP);
  }

  public static Direction getFront(final BlockState state) {
    return state.getValue(FRONT);
  }

  public static BlockBehaviour.Properties createProperties() {
    return BlockBehaviour.Properties.of()
        .mapColor(MapColor.METAL)
        .strength(3.5F)
        .requiresCorrectToolForDrops()
        .noOcclusion();
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(
      final StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(UP, FRONT);
  }

  @Nullable
  @Override
  public BlockState getStateForPlacement(final BlockPlaceContext context) {
    final BlockState candidate =
        AimMountBlockHelper.initialState(this.defaultBlockState(), context, UP, FRONT);
    return candidate.canSurvive(context.getLevel(), context.getClickedPos()) ? candidate : null;
  }

  @Override
  protected boolean canSurvive(
      final BlockState state, final LevelReader level, final BlockPos pos) {
    final Direction up = state.getValue(UP);
    final BlockPos supportPos = pos.relative(up.getOpposite());
    final BlockState supportState = level.getBlockState(supportPos);
    return supportState.isFaceSturdy(level, supportPos, up);
  }

  @Override
  protected BlockState updateShape(
      final BlockState state,
      final Direction direction,
      final BlockState neighborState,
      final LevelAccessor level,
      final BlockPos currentPos,
      final BlockPos neighborPos) {
    if (direction == state.getValue(UP).getOpposite() && !state.canSurvive(level, currentPos)) {
      return Blocks.AIR.defaultBlockState();
    }
    return super.updateShape(state, direction, neighborState, level, currentPos, neighborPos);
  }

  @Override
  protected BlockState rotate(final BlockState state, final Rotation rotation) {
    return AimMountBlockHelper.rotate(state, rotation, UP, FRONT);
  }

  @Override
  protected BlockState mirror(final BlockState state, final Mirror mirror) {
    return AimMountBlockHelper.mirror(state, mirror, UP, FRONT);
  }

  @Override
  public BlockState getRotatedBlockState(
      final BlockState originalState, final Direction targetedFace) {
    return AimMountBlockHelper.rotateAroundFace(originalState, targetedFace, UP, FRONT);
  }

  @Override
  public InteractionResult onWrenched(final BlockState state, final UseOnContext context) {
    final InteractionResult result = IWrenchable.super.onWrenched(state, context);
    if (result.consumesAction() && !context.getLevel().isClientSide) {
      final BlockState newState = context.getLevel().getBlockState(context.getClickedPos());
      if (newState.is(this)
          && !newState.equals(state)
          && context.getLevel().getBlockEntity(context.getClickedPos())
              instanceof ScopeBlockEntity scope) {
        scope.onWrenchRotated(state, newState);
      }
    }
    return result;
  }

  @Override
  protected VoxelShape getShape(
      final BlockState state,
      final BlockGetter level,
      final BlockPos pos,
      final CollisionContext context) {
    return SHAPES[state.getValue(UP).ordinal()];
  }

  @Override
  protected VoxelShape getCollisionShape(
      final BlockState state,
      final BlockGetter level,
      final BlockPos pos,
      final CollisionContext context) {
    return SHAPES[state.getValue(UP).ordinal()];
  }

  private static VoxelShape[] createShapes() {
    final VoxelShape[] shapes = new VoxelShape[Direction.values().length];
    for (final Direction up : Direction.values()) {
      shapes[up.ordinal()] =
          Shapes.or(
              AimMountBlockHelper.orientedBox(up, 4.0, 0.0, 4.0, 12.0, 2.0, 12.0),
              AimMountBlockHelper.orientedBox(up, 7.0, 2.0, 7.0, 9.0, 8.0, 9.0),
              AimMountBlockHelper.orientedBox(up, 6.5, 8.0, 6.5, 9.5, 10.0, 9.5));
    }
    return shapes;
  }

  @Override
  public void setPlacedBy(
      final Level level,
      final BlockPos pos,
      final BlockState state,
      @Nullable final LivingEntity placer,
      final ItemStack stack) {
    super.setPlacedBy(level, pos, state, placer, stack);
    if (level instanceof ServerLevel serverLevel
        && level.getBlockEntity(pos) instanceof ScopeBlockEntity scope) {
      scope.normalizeSeatBindingIfNeeded(serverLevel);
    }
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
    return new ScopeBlockEntity(pos, state);
  }

  @Nullable
  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      final Level level, final BlockState state, final BlockEntityType<T> type) {
    return createTickerHelper(type, ScopeContent.BLOCK_ENTITY.get(), ScopeBlockEntity::tick);
  }

  @Override
  protected RenderShape getRenderShape(final BlockState state) {
    return RenderShape.INVISIBLE;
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
    if (!stack.isEmpty() || player.isCrouching()) {
      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    if (level.isClientSide) {
      ScopeClientBridge.markScopeUse(pos);
      return ItemInteractionResult.SUCCESS;
    }
    if (player instanceof ServerPlayer serverPlayer
        && level.getBlockEntity(pos) instanceof ScopeBlockEntity scope) {
      scope.toggleControl(serverPlayer);
    }
    return ItemInteractionResult.SUCCESS;
  }

  @Override
  protected InteractionResult useWithoutItem(
      final BlockState state,
      final Level level,
      final BlockPos pos,
      final Player player,
      final BlockHitResult hitResult) {
    return InteractionResult.PASS;
  }

  @Override
  protected void onRemove(
      final BlockState state,
      final Level level,
      final BlockPos pos,
      final BlockState newState,
      final boolean movedByPiston) {
    if (!state.is(newState.getBlock())
        && !movedByPiston
        && level instanceof net.minecraft.server.level.ServerLevel serverLevel
        && level.getBlockEntity(pos) instanceof ScopeBlockEntity scope) {
      scope.stopControlling(serverLevel, false);
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }

  @Override
  public PushReaction getPistonPushReaction(final BlockState state) {
    return PushReaction.BLOCK;
  }
}
