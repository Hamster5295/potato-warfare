package io.github.hamster5295.potatowarfare.mixin;

import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonItem;
import com.simibubi.create.content.equipment.zapper.ShootableGadgetItemMethods;
import io.github.hamster5295.potatowarfare.integration.create.projectile.CreateHandheldBurst;
import io.github.hamster5295.potatowarfare.items.ammo.AmmoBehavior;
import io.github.hamster5295.potatowarfare.items.ammo.AmmoComponents;
import io.github.hamster5295.potatowarfare.items.cannon.Gunsmith;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PotatoCannonItem.class)
public abstract class PotatoCannonItemMixin {
  @Inject(method = "getAmmo", at = @At("RETURN"), cancellable = true)
  private static void pw$tuneAmmo(
      Player player, ItemStack cannon, CallbackInfoReturnable<PotatoCannonItem.Ammo> cir) {
    var ammo = cir.getReturnValue();
    if (ammo == null) return;
    var tuned = Gunsmith.tune(ammo.type(), Gunsmith.handheld(cannon), false);
    if (tuned != ammo.type()) cir.setReturnValue(new PotatoCannonItem.Ammo(ammo.stack(), tuned));
  }

  @Inject(method = "use", at = @At("HEAD"), cancellable = true)
  private void pw$burstUse(
      final Level level,
      final Player player,
      final InteractionHand hand,
      final CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
    if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
      return;
    }
    final ItemStack heldStack = player.getItemInHand(hand);
    final PotatoCannonItem.Ammo ammo = PotatoCannonItem.getAmmo(player, heldStack);
    if (ammo == null) {
      return;
    }
    final AmmoBehavior behavior = AmmoComponents.behavior(ammo.stack());
    if (!behavior.requiresCustomHandling()) {
      return;
    }
    if (ShootableGadgetItemMethods.shouldSwap(
        player, heldStack, hand, stack -> stack.getItem() instanceof PotatoCannonItem)) {
      cir.setReturnValue(InteractionResultHolder.fail(heldStack));
      return;
    }
    cir.setReturnValue(
        CreateHandheldBurst.fire(serverLevel, player, hand, heldStack, ammo, behavior));
  }
}
