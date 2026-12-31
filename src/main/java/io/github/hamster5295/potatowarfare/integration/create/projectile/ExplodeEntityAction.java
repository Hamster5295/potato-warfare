package io.github.hamster5295.potatowarfare.integration.create.projectile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileEntityHitAction;
import io.github.hamster5295.potatowarfare.items.ammo.server.ExplosionHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Creates an explosion when a projectile hits an entity. */
public record ExplodeEntityAction(float radius, boolean fire)
    implements PotatoProjectileEntityHitAction, ExplosiveProjectileAction {
  public static final MapCodec<ExplodeEntityAction> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Codec.floatRange(0.0F, 20.0F)
                          .optionalFieldOf("radius", 2.0F)
                          .forGetter(ExplodeEntityAction::radius),
                      Codec.BOOL
                          .optionalFieldOf("fire", false)
                          .forGetter(ExplodeEntityAction::fire))
                  .apply(instance, ExplodeEntityAction::new));

  @Override
  public boolean execute(final ItemStack projectile, final EntityHitResult ray, final Type type) {
    final Entity target = ray.getEntity();
    if (target.level().isClientSide || !(target.level() instanceof ServerLevel serverLevel)) {
      return true;
    }
    final Vec3 center = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
    ExplosionHelper.explode(serverLevel, null, center, this.radius, this.fire);
    return type == Type.ON_HIT;
  }

  @Override
  public MapCodec<? extends PotatoProjectileEntityHitAction> codec() {
    return CODEC;
  }
}
