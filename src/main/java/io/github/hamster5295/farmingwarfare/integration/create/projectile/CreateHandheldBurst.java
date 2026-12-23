package io.github.hamster5295.farmingwarfare.integration.create.projectile;

import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonItem;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonPacket;
import com.simibubi.create.content.equipment.zapper.ShootableGadgetItemMethods;
import com.simibubi.create.infrastructure.config.AllConfigs;
import dev.ryanhcode.sable.sublevel.SubLevel;
import io.github.hamster5295.farmingwarfare.common.ammo.BurstFireController;
import io.github.hamster5295.farmingwarfare.content.items.ammo.AmmoBehavior;
import io.github.hamster5295.farmingwarfare.integration.sable.SableProjectileRaycast;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Handles burst firing for Create's handheld Potato Cannon. */
public final class CreateHandheldBurst {
  private CreateHandheldBurst() {}

  public static InteractionResultHolder<ItemStack> fire(
      final ServerLevel level,
      final Player player,
      final InteractionHand hand,
      final ItemStack heldStack,
      final PotatoCannonItem.Ammo ammo,
      final AmmoBehavior behavior) {
    final ItemStack ammoStack = ammo.stack();
    final PotatoCannonProjectileType type = ammo.type();
    final ItemStack ammoSnapshot = ammoStack.copyWithCount(1);
    final ItemStack cannonSnapshot = heldStack.copy();
    final SubLevel sourceBody = SableProjectileRaycast.sourceBody(level, player);

    fireVolley(level, player, hand, cannonSnapshot, ammoSnapshot, type, behavior, sourceBody, true);

    if (!player.isCreative()) {
      ammoStack.shrink(1);
      if (ammoStack.isEmpty()) {
        player.getInventory().removeItem(ammoStack);
      }
    }
    if (!BacktankUtil.canAbsorbDamage(
        player, AllConfigs.server().equipment.maxPotatoCannonShots.get())) {
      heldStack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
    }

    final int totalCooldown =
        (behavior.burstCount() - 1) * behavior.burstInterval() + type.reloadTicks();
    ShootableGadgetItemMethods.applyCooldown(
        player,
        heldStack,
        hand,
        stack -> stack.getItem() instanceof PotatoCannonItem,
        totalCooldown);

    if (behavior.burstCount() > 1) {
      BurstFireController.schedule(
          level,
          behavior.burstInterval(),
          behavior.burstCount() - 1,
          behavior.burstInterval(),
          () -> {
            if (player.isRemoved() || !player.isAlive()) {
              return false;
            }
            if (!(player.level() instanceof ServerLevel currentLevel) || currentLevel != level) {
              return false;
            }
            if (!(player.getItemInHand(hand).getItem() instanceof PotatoCannonItem)) {
              return false;
            }
            fireVolley(
                level,
                player,
                hand,
                cannonSnapshot,
                ammoSnapshot,
                type,
                behavior,
                sourceBody,
                false);
            return true;
          });
    }
    return InteractionResultHolder.success(heldStack);
  }

  private static void fireVolley(
      final ServerLevel level,
      final Player player,
      final InteractionHand hand,
      final ItemStack cannonSnapshot,
      final ItemStack ammoSnapshot,
      final PotatoCannonProjectileType type,
      final AmmoBehavior behavior,
      final SubLevel sourceBody,
      final boolean allowRecovery) {
    final Vec3 barrelPos =
        ShootableGadgetItemMethods.getGunBarrelVec(
            player, hand == InteractionHand.MAIN_HAND, new Vec3(0.75F, -0.15F, 1.5F));
    final Vec3 correction =
        ShootableGadgetItemMethods.getGunBarrelVec(
                player, hand == InteractionHand.MAIN_HAND, new Vec3(-0.05F, 0, 0))
            .subtract(player.position().add(0, player.getEyeHeight(), 0));
    final Vec3 lookVec = player.getLookAngle();
    final Vec3 motion =
        lookVec.add(correction).normalize().scale(2).scale(type.velocityMultiplier());
    final float soundPitch = type.soundPitch() + (level.random.nextFloat() - 0.5F) / 4.0F;

    PotatoProjectileSpawner.spawnVolley(
        level,
        player,
        barrelPos,
        motion,
        ammoSnapshot,
        cannonSnapshot,
        type,
        allowRecovery,
        sourceBody,
        behavior,
        null);
    ShootableGadgetItemMethods.sendPackets(
        player,
        self ->
            new PotatoCannonPacket(
                barrelPos, lookVec.normalize(), ammoSnapshot, hand, soundPitch, self));
  }
}
