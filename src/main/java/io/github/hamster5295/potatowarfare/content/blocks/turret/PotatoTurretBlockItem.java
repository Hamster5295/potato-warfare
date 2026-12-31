package io.github.hamster5295.potatowarfare.content.blocks.turret;

import io.github.hamster5295.potatowarfare.common.aiming.AimDirectionResolver;
import io.github.hamster5295.potatowarfare.common.binding.BoundBlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Block item for the Potato Turret, carrying a pre-placement aim-source binding. */
public final class PotatoTurretBlockItem extends BoundBlockItem {
  private static final String BINDING_TAG = "AimBinding";
  private static final String LEGACY_BINDING_TAG = "SeatBinding";

  public PotatoTurretBlockItem(final Block block, final Properties properties) {
    super(block, properties);
  }

  @Override
  protected String bindingTag() {
    return BINDING_TAG;
  }

  @Override
  protected String legacyBindingTag() {
    return LEGACY_BINDING_TAG;
  }

  @Override
  protected BlockEntityType<?> blockEntityType() {
    return PotatoTurretContent.BLOCK_ENTITY.get();
  }

  @Override
  protected String boundTooltipKey() {
    return "tooltip.create_aeronautics_potato_warfare.turret.aim_bound";
  }

  @Override
  protected String unbindTooltipKey() {
    return "tooltip.create_aeronautics_potato_warfare.turret.aim_unbind";
  }

  @Override
  protected String boundMessageKey() {
    return "message.create_aeronautics_potato_warfare.turret.aim_bound";
  }

  @Override
  protected String unboundMessageKey() {
    return "message.create_aeronautics_potato_warfare.turret.aim_unbound";
  }

  @Override
  public boolean canBindAt(final Level level, final BlockPos pos) {
    return AimDirectionResolver.isBindable(level, pos);
  }
}
