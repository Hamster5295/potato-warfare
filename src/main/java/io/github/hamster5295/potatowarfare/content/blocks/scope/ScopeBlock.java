package io.github.hamster5295.potatowarfare.content.blocks.scope;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import io.github.hamster5295.potatowarfare.common.aiming.AimInitialFacing;
import io.github.hamster5295.potatowarfare.common.aiming.AimOrientation;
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
import net.minecraft.world.phys.Vec3;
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
    final Direction up = context.getClickedFace();
    final float playerYRot = context.getPlayer() != null ? context.getPlayer().getYRot() : 0.0F;
    final Direction front = AimInitialFacing.initialFront(up, playerYRot);
    final BlockState candidate = this.defaultBlockState().setValue(UP, up).setValue(FRONT, front);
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
    return state
        .setValue(UP, rotation.rotate(state.getValue(UP)))
        .setValue(FRONT, rotation.rotate(state.getValue(FRONT)));
  }

  @Override
  protected BlockState mirror(final BlockState state, final Mirror mirror) {
    return state
        .setValue(UP, mirror.mirror(state.getValue(UP)))
        .setValue(FRONT, mirror.mirror(state.getValue(FRONT)));
  }

  @Override
  public BlockState getRotatedBlockState(
      final BlockState originalState, final Direction targetedFace) {
    final Direction up = originalState.getValue(UP);
    final Direction front = originalState.getValue(FRONT);
    return originalState
        .setValue(UP, up.getClockWise(targetedFace.getAxis()))
        .setValue(FRONT, front.getClockWise(targetedFace.getAxis()));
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
              createBox(up, 4.0, 0.0, 4.0, 12.0, 2.0, 12.0),
              createBox(up, 7.0, 2.0, 7.0, 9.0, 8.0, 9.0),
              createBox(up, 6.5, 8.0, 6.5, 9.5, 10.0, 9.5));
    }
    return shapes;
  }

  private static VoxelShape createBox(
      final Direction up,
      final double x1,
      final double y1,
      final double z1,
      final double x2,
      final double y2,
      final double z2) {
    final AimOrientation orientation = AimOrientation.of(up);
    double minX = Double.POSITIVE_INFINITY;
    double minY = Double.POSITIVE_INFINITY;
    double minZ = Double.POSITIVE_INFINITY;
    double maxX = Double.NEGATIVE_INFINITY;
    double maxY = Double.NEGATIVE_INFINITY;
    double maxZ = Double.NEGATIVE_INFINITY;
    for (final double x : new double[] {x1, x2}) {
      for (final double y : new double[] {y1, y2}) {
        for (final double z : new double[] {z1, z2}) {
          final Vec3 corner = new Vec3(x / 16.0 - 0.5, y / 16.0 - 0.5, z / 16.0 - 0.5);
          final Vec3 world = orientation.localToWorld(corner).add(0.5, 0.5, 0.5);
          minX = Math.min(minX, world.x);
          minY = Math.min(minY, world.y);
          minZ = Math.min(minZ, world.z);
          maxX = Math.max(maxX, world.x);
          maxY = Math.max(maxY, world.y);
          maxZ = Math.max(maxZ, world.z);
        }
      }
    }
    return Shapes.box(minX, minY, minZ, maxX, maxY, maxZ);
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
      ScopeClientHooks.markScopeUse(pos);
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
