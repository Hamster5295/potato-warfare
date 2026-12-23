package io.github.hamster5295.farmingwarfare.integration.create.projectile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileBlockHitAction;
import io.github.hamster5295.farmingwarfare.integration.sable.SableImpactResolver;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Creates fire around the impact point, using body-local coordinates when hitting a Sable body. */
public record IgniteAreaAction(int radius) implements PotatoProjectileBlockHitAction {
  public static final MapCodec<IgniteAreaAction> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Codec.intRange(0, 8)
                          .optionalFieldOf("radius", 2)
                          .forGetter(IgniteAreaAction::radius))
                  .apply(instance, IgniteAreaAction::new));

  @Override
  public boolean execute(
      final LevelAccessor level, final ItemStack projectile, final BlockHitResult ray) {
    if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
      return true;
    }

    final SableImpactResolver.ImpactLocation impact = SableImpactResolver.resolve(level, ray);
    final BlockPos center = impact.localBlockPos();
    final int radiusSq = this.radius * this.radius;
    for (int dx = -this.radius; dx <= this.radius; dx++) {
      for (int dy = -this.radius; dy <= this.radius; dy++) {
        for (int dz = -this.radius; dz <= this.radius; dz++) {
          if (dx * dx + dy * dy + dz * dz > radiusSq) {
            continue;
          }
          final BlockPos candidate = center.offset(dx, dy, dz);
          final BlockState current = serverLevel.getBlockState(candidate);
          if (!current.isAir() && !current.canBeReplaced()) {
            continue;
          }
          if (!BaseFireBlock.canBePlacedAt(serverLevel, candidate, Direction.UP)) {
            continue;
          }
          serverLevel.setBlockAndUpdate(candidate, BaseFireBlock.getState(serverLevel, candidate));
        }
      }
    }
    return true;
  }

  @Override
  public MapCodec<? extends PotatoProjectileBlockHitAction> codec() {
    return CODEC;
  }
}
