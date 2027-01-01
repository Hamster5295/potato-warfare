package io.github.hamster5295.potatowarfare.items.cannon;

import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonItem;
import dev.eriksonn.aeronautics.content.blocks.mounted_potato_cannon.MountedPotatoCannonBlockEntity;
import io.github.hamster5295.potatowarfare.blocks.turret.server.PotatoTurretBlockEntity;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import io.github.hamster5295.potatowarfare.items.cannon.CannonBuild.Barrel;
import java.util.Locale;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class Gunsmith {
  private static final String KEY = PotatoWarfareMod.MODID + ":gunsmith";
  private static final String LANG = PotatoWarfareMod.MODID + ".gunsmith.";

  private Gunsmith() {}

  private static CannonBuild read(CompoundTag root) {
    if (!root.contains(KEY)) return CannonBuild.STOCK;
    CompoundTag tag = root.getCompound(KEY);
    for (Barrel barrel : Barrel.values()) {
      if (barrel.name().equals(tag.getString("barrel")))
        return new CannonBuild(barrel, tag.getBoolean("loader"));
    }
    return CannonBuild.STOCK;
  }

  private static void write(CompoundTag root, CannonBuild build) {
    if (build.equals(CannonBuild.STOCK)) {
      root.remove(KEY);
      return;
    }
    CompoundTag tag = new CompoundTag();
    tag.putString("barrel", build.barrel().name());
    tag.putBoolean("loader", build.loader());
    root.put(KEY, tag);
  }

  public static CannonBuild handheld(ItemStack stack) {
    return read(stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag());
  }

  public static CannonBuild mounted(BlockEntity cannon) {
    return read(cannon.getPersistentData());
  }

  public static PotatoCannonProjectileType tune(
      PotatoCannonProjectileType type, CannonBuild build, boolean mounted) {
    if (build.equals(CannonBuild.STOCK)) return type;
    return new PotatoCannonProjectileType(
        type.items(),
        build.reload(type.reloadTicks(), mounted),
        type.damage(),
        build.split(type.split(), mounted),
        type.knockback(),
        type.drag(),
        build.velocity(type.velocityMultiplier(), mounted),
        type.gravityMultiplier(),
        type.soundPitch(),
        type.sticky(),
        type.dropStack(),
        type.renderMode(),
        type.preEntityHit(),
        type.onEntityHit(),
        type.onBlockHit());
  }

  private static Component description(CannonBuild build) {
    return Component.translatable(LANG + build.barrel().name().toLowerCase(Locale.ROOT))
        .append(build.loader() ? Component.translatable(LANG + "loader") : Component.empty());
  }

  public static void tooltip(ItemTooltipEvent event) {
    if (event.getItemStack().getItem() instanceof PotatoCannonItem) {
      event.getToolTip().add(description(handheld(event.getItemStack())));
      event.getToolTip().add(Component.translatable(LANG + "hint"));
    }
  }

  private static CannonBuild fit(CannonBuild current, ItemStack part) {
    if (part.is(Items.SPYGLASS)) return new CannonBuild(Barrel.LONG, current.loader());
    if (part.is(Items.REPEATER)) return new CannonBuild(Barrel.RAPID, current.loader());
    if (part.is(Items.HOPPER)) return new CannonBuild(Barrel.SCATTER, current.loader());
    if (part.is(Items.PISTON)) return new CannonBuild(current.barrel(), true);
    if (part.is(Items.SHEARS)) return CannonBuild.STOCK;
    return null;
  }

  public static void onItem(PlayerInteractEvent.RightClickItem event) {
    Player player = event.getEntity();
    ItemStack cannon = event.getItemStack();
    if (event.getHand() != InteractionHand.MAIN_HAND
        || !player.isShiftKeyDown()
        || !(cannon.getItem() instanceof PotatoCannonItem)) return;
    ItemStack part = player.getOffhandItem();
    CannonBuild current = handheld(cannon);
    CannonBuild next = fit(current, part);
    if (next == null) return;
    event.setCanceled(true);
    event.setCancellationResult(InteractionResult.SUCCESS);
    if (apply(player, part, current, next)) {
      CustomData.update(DataComponents.CUSTOM_DATA, cannon, root -> write(root, next));
    }
  }

  public static void onBlock(PlayerInteractEvent.RightClickBlock event) {
    Player player = event.getEntity();
    if (!player.isShiftKeyDown() || event.getHand() != InteractionHand.MAIN_HAND) return;
    BlockEntity cannon = event.getLevel().getBlockEntity(event.getPos());
    if (!(cannon instanceof MountedPotatoCannonBlockEntity
        || cannon instanceof PotatoTurretBlockEntity)) return;
    ItemStack part = event.getItemStack();
    CannonBuild current = mounted(cannon);
    CannonBuild next = part.is(Items.PAPER) ? current : fit(current, part);
    if (next == null) return;
    event.setCanceled(true);
    event.setCancellationResult(InteractionResult.SUCCESS);
    if (!player.mayBuild() || !event.getLevel().mayInteract(player, event.getPos())) return;
    if (apply(player, part, current, next)) {
      write(cannon.getPersistentData(), next);
      cannon.setChanged();
      if (cannon instanceof MountedPotatoCannonBlockEntity mounted) mounted.resetAndUpdate();
    }
  }

  private static boolean apply(
      Player player, ItemStack part, CannonBuild current, CannonBuild next) {
    if (player.level().isClientSide || player.isSpectator() || !player.mayBuild()) return false;
    player.displayClientMessage(description(next), true);
    if (current.equals(next)) return false;
    if (!player.isCreative() && !part.is(Items.SHEARS)) part.shrink(1);
    return true;
  }
}
