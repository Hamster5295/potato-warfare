package io.github.hamster5295.farmingwarfare.mixin;

import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.api.registry.CreateRegistries;
import dev.eriksonn.aeronautics.content.blocks.mounted_potato_cannon.MountedPotatoCannonInventory;
import io.github.hamster5295.farmingwarfare.bootstrap.FarmingWarfareMod;
import io.github.hamster5295.farmingwarfare.content.items.ammo.AmmoBehaviors;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MountedPotatoCannonInventory.class)
public abstract class MountedPotatoCannonInventoryMixin {
  private static final ResourceKey<PotatoCannonProjectileType> FW$SEED_TYPE =
      ResourceKey.create(
          CreateRegistries.POTATO_PROJECTILE_TYPE,
          ResourceLocation.fromNamespaceAndPath(FarmingWarfareMod.MODID, "seed"));

  @Shadow private PotatoCannonProjectileType cachedProjectileType;

  @Inject(method = "updateCachedType", at = @At("HEAD"), cancellable = true)
  private void fw$resolveSeedAmmo(
      final HolderLookup.Provider registries, final ItemStack stack, final CallbackInfo ci) {
    if (!AmmoBehaviors.isSeedAmmo(stack.getItem())) {
      return;
    }
    this.cachedProjectileType =
        registries
            .lookupOrThrow(CreateRegistries.POTATO_PROJECTILE_TYPE)
            .get(FW$SEED_TYPE)
            .map(Holder.Reference::value)
            .orElse(null);
    ci.cancel();
  }
}
