package io.github.hamster5295.potatowarfare.content.blocks.turret;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.block.IBE;
import io.github.hamster5295.potatowarfare.common.aiming.AimInitialFacing;
import io.github.hamster5295.potatowarfare.common.aiming.AimOrientation;
import io.github.hamster5295.potatowarfare.common.inventory.InventoryDrops;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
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

/** Kinetic base and controller of the Potato Turret. */
public class PotatoTurretBlock extends KineticBlock
    implements IBE<PotatoTurretBlockEntity>, ICogWheel {
  public static final EnumProperty<Direction> UP = EnumProperty.create("up", Direction.class);
  public static final EnumProperty<Direction> FRONT = EnumProperty.create("front", Direction.class);
  private static final VoxelShape[] SHAPES = createShapes();

  public PotatoTurretBlock(final BlockBehaviour.Properties properties) {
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

  @Override
  protected void createBlockStateDefinition(
      final StateDefinition.Builder<Block, BlockState> builder) {
    super.createBlockStateDefinition(builder);
    builder.add(UP, FRONT);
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

  @Nullable
  @Override
  public BlockState getStateForPlacement(final BlockPlaceContext context) {
    final Direction up = context.getClickedFace();
    final float playerYRot = context.getPlayer() != null ? context.getPlayer().getYRot() : 0.0F;
    final Direction front = AimInitialFacing.initialFront(up, playerYRot);
    return this.defaultBlockState().setValue(UP, up).setValue(FRONT, front);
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
    final InteractionResult result = super.onWrenched(state, context);
    if (result.consumesAction() && !context.getLevel().isClientSide) {
      final BlockState newState = context.getLevel().getBlockState(context.getClickedPos());
      if (newState.is(this)
          && !newState.equals(state)
          && context.getLevel().getBlockEntity(context.getClickedPos())
              instanceof PotatoTurretBlockEntity turret) {
        turret.onWrenchRotated(state, newState);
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

  private static VoxelShape[] createShapes() {
    final VoxelShape[] shapes = new VoxelShape[Direction.values().length];
    for (final Direction up : Direction.values()) {
      shapes[up.ordinal()] =
          Shapes.or(
              createBox(up, 0.0, 0.0, 0.0, 16.0, 6.0, 16.0),
              createBox(up, 1.0, 6.0, 1.0, 15.0, 15.0, 15.0));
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
        && level.getBlockEntity(pos) instanceof PotatoTurretBlockEntity turret) {
      turret.normalizeSeatBindingIfNeeded(serverLevel);
      turret.initializeAimFromBlockState(state);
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
      if (!level.isClientSide
          && level.getBlockEntity(pos) instanceof PotatoTurretBlockEntity turret) {
        InventoryDrops.dropInventory(
            level,
            turret.getInventory(),
            pos.getX() + 0.5,
            pos.getY() + 0.5,
            pos.getZ() + 0.5,
            true);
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
