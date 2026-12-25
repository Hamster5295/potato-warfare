package io.github.hamster5295.potatowarfare.content.blocks.turret;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Lightweight proxy block entity for the upper half of the Potato Turret. */
public final class PotatoTurretTopBlockEntity extends BlockEntity {
  public PotatoTurretTopBlockEntity(final BlockPos pos, final BlockState state) {
    super(PotatoTurretContent.TOP_BLOCK_ENTITY.get(), pos, state);
  }

  @Nullable
  public PotatoTurretBlockEntity getController() {
    if (this.level == null) {
      return null;
    }
    final Direction up = this.getBlockState().getValue(PotatoTurretBlock.UP);
    final BlockEntity base =
        this.level.getBlockEntity(this.worldPosition.relative(up.getOpposite()));
    if (base instanceof PotatoTurretBlockEntity turret && turret.isController()) {
      return turret;
    }
    return null;
  }
}
