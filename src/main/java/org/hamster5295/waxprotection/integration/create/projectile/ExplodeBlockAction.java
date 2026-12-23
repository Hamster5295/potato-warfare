package org.hamster5295.waxprotection.integration.create.projectile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileBlockHitAction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.hamster5295.waxprotection.integration.sable.SableImpactResolver;

/** Creates an explosion at the impact point, relying on Sable's explosion adapters for bodies. */
public record ExplodeBlockAction(float power, boolean fire)
    implements PotatoProjectileBlockHitAction {
  public static final MapCodec<ExplodeBlockAction> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Codec.floatRange(0.0F, 20.0F)
                          .optionalFieldOf("power", 2.0F)
                          .forGetter(ExplodeBlockAction::power),
                      Codec.BOOL.optionalFieldOf("fire", false).forGetter(ExplodeBlockAction::fire))
                  .apply(instance, ExplodeBlockAction::new));

  @Override
  public boolean execute(
      final LevelAccessor level, final ItemStack projectile, final BlockHitResult ray) {
    if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
      return true;
    }

    final SableImpactResolver.ImpactLocation impact = SableImpactResolver.resolve(level, ray);
    final Vec3 worldHit = impact.worldHitPos();
    serverLevel.explode(
        null,
        worldHit.x,
        worldHit.y,
        worldHit.z,
        this.power,
        this.fire,
        Level.ExplosionInteraction.TNT);
    return true;
  }

  @Override
  public MapCodec<? extends PotatoProjectileBlockHitAction> codec() {
    return CODEC;
  }
}
