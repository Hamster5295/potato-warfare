package io.github.hamster5295.potatowarfare.integration.create.projectile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileBlockHitAction;
import io.github.hamster5295.potatowarfare.integration.sable.SableImpactResolver;
import io.github.hamster5295.potatowarfare.items.ammo.server.ExplosionHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.BlockHitResult;

/** Creates an explosion at the impact point, relying on Sable's explosion adapters for bodies. */
public record ExplodeBlockAction(float radius, boolean fire)
    implements PotatoProjectileBlockHitAction, ExplosiveProjectileAction {
  public static final MapCodec<ExplodeBlockAction> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Codec.floatRange(0.0F, 20.0F)
                          .optionalFieldOf("radius", 2.0F)
                          .forGetter(ExplodeBlockAction::radius),
                      Codec.BOOL.optionalFieldOf("fire", false).forGetter(ExplodeBlockAction::fire))
                  .apply(instance, ExplodeBlockAction::new));

  @Override
  public boolean execute(
      final LevelAccessor level, final ItemStack projectile, final BlockHitResult ray) {
    if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
      return true;
    }

    final SableImpactResolver.ImpactLocation impact = SableImpactResolver.resolve(level, ray);
    ExplosionHelper.explode(serverLevel, null, impact.worldHitPos(), this.radius, this.fire);
    return true;
  }

  @Override
  public MapCodec<? extends PotatoProjectileBlockHitAction> codec() {
    return CODEC;
  }
}
