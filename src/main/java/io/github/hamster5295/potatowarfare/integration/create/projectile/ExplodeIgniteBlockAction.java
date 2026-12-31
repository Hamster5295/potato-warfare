package io.github.hamster5295.potatowarfare.integration.create.projectile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileBlockHitAction;
import io.github.hamster5295.potatowarfare.integration.sable.SableImpactResolver;
import io.github.hamster5295.potatowarfare.items.ammo.server.ExplosionHelper;
import io.github.hamster5295.potatowarfare.items.ammo.server.IgnitionHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.BlockHitResult;

/** Creates an explosion at the impact point and randomly ignites nearby positions. */
public record ExplodeIgniteBlockAction(float radius, int igniteRadius, float igniteChance)
    implements PotatoProjectileBlockHitAction, ExplosiveProjectileAction {
  public static final MapCodec<ExplodeIgniteBlockAction> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Codec.floatRange(0.0F, 20.0F)
                          .optionalFieldOf("radius", 2.0F)
                          .forGetter(ExplodeIgniteBlockAction::radius),
                      Codec.intRange(0, 8)
                          .optionalFieldOf("ignite_radius", 2)
                          .forGetter(ExplodeIgniteBlockAction::igniteRadius),
                      Codec.floatRange(0.0F, 1.0F)
                          .optionalFieldOf("ignite_chance", 0.5F)
                          .forGetter(ExplodeIgniteBlockAction::igniteChance))
                  .apply(instance, ExplodeIgniteBlockAction::new));

  @Override
  public boolean execute(
      final LevelAccessor level, final ItemStack projectile, final BlockHitResult ray) {
    if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
      return true;
    }

    final SableImpactResolver.ImpactLocation impact = SableImpactResolver.resolve(level, ray);
    ExplosionHelper.explode(serverLevel, null, impact.worldHitPos(), this.radius, false);
    IgnitionHelper.igniteRandom(
        serverLevel, impact.localBlockPos(), this.igniteRadius, this.igniteChance);
    return true;
  }

  @Override
  public MapCodec<? extends PotatoProjectileBlockHitAction> codec() {
    return CODEC;
  }
}
