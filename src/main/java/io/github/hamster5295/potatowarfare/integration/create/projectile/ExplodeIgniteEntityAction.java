package io.github.hamster5295.potatowarfare.integration.create.projectile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileEntityHitAction;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import io.github.hamster5295.potatowarfare.items.ammo.server.ExplosionHelper;
import io.github.hamster5295.potatowarfare.items.ammo.server.IgnitionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Creates an explosion when hitting an entity, ignites the entity and nearby positions. */
public record ExplodeIgniteEntityAction(float radius, int igniteRadius, float igniteChance)
    implements PotatoProjectileEntityHitAction, ExplosiveProjectileAction {
  public static final MapCodec<ExplodeIgniteEntityAction> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Codec.floatRange(0.0F, 20.0F)
                          .optionalFieldOf("radius", 2.0F)
                          .forGetter(ExplodeIgniteEntityAction::radius),
                      Codec.intRange(0, 8)
                          .optionalFieldOf("ignite_radius", 2)
                          .forGetter(ExplodeIgniteEntityAction::igniteRadius),
                      Codec.floatRange(0.0F, 1.0F)
                          .optionalFieldOf("ignite_chance", 0.5F)
                          .forGetter(ExplodeIgniteEntityAction::igniteChance))
                  .apply(instance, ExplodeIgniteEntityAction::new));

  @Override
  public boolean execute(final ItemStack projectile, final EntityHitResult ray, final Type type) {
    final Entity target = ray.getEntity();
    if (target.level().isClientSide || !(target.level() instanceof ServerLevel serverLevel)) {
      return true;
    }
    final Vec3 center = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
    target.igniteForSeconds(5.0F);
    ExplosionHelper.explode(serverLevel, null, center, this.radius, false);
    final SubLevel targetBody = Sable.HELPER.getContaining(target);
    final Vec3 fireCenter =
        targetBody != null ? targetBody.logicalPose().transformPositionInverse(center) : center;
    IgnitionHelper.igniteRandom(
        serverLevel, BlockPos.containing(fireCenter), this.igniteRadius, this.igniteChance);
    return type == Type.ON_HIT;
  }

  @Override
  public MapCodec<? extends PotatoProjectileEntityHitAction> codec() {
    return CODEC;
  }
}
