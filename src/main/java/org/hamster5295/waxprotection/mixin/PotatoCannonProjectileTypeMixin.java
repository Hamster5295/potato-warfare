package org.hamster5295.waxprotection.mixin;

import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.api.registry.CreateRegistries;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.hamster5295.waxprotection.bootstrap.WaxProtectionMod;
import org.hamster5295.waxprotection.content.items.ammo.AmmoBehaviors;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PotatoCannonProjectileType.class)
public abstract class PotatoCannonProjectileTypeMixin {
  private static final ResourceKey<PotatoCannonProjectileType> WAX$SEED_TYPE =
      ResourceKey.create(
          CreateRegistries.POTATO_PROJECTILE_TYPE,
          ResourceLocation.fromNamespaceAndPath(WaxProtectionMod.MODID, "seed"));

  @Inject(method = "getTypeForItem", at = @At("HEAD"), cancellable = true)
  private static void wax$resolveSeedAmmo(
      final RegistryAccess registryAccess,
      final Item item,
      final CallbackInfoReturnable<Optional<Holder.Reference<PotatoCannonProjectileType>>> cir) {
    if (!AmmoBehaviors.isSeedAmmo(item)) {
      return;
    }
    final Optional<Holder.Reference<PotatoCannonProjectileType>> seedType =
        registryAccess
            .registryOrThrow(CreateRegistries.POTATO_PROJECTILE_TYPE)
            .getHolder(WAX$SEED_TYPE);
    if (seedType.isPresent()) {
      cir.setReturnValue(seedType);
    }
  }
}
