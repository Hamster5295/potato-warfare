package io.github.hamster5295.potatowarfare.datagen;

import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/** en_us translations generated from the mod language keys. */
public final class EnglishLanguageProvider extends LanguageProvider {
  public EnglishLanguageProvider(final PackOutput output) {
    super(output, PotatoWarfareMod.MODID, "en_us");
  }

  @Override
  protected void addTranslations() {
    this.add("create_aeronautics_potato_warfare.gunsmith.standard", "Standard");
    this.add("create_aeronautics_potato_warfare.gunsmith.long", "Long barrel");
    this.add("create_aeronautics_potato_warfare.gunsmith.rapid", "Rapid fire");
    this.add("create_aeronautics_potato_warfare.gunsmith.scatter", "Scatter");
    this.add("create_aeronautics_potato_warfare.gunsmith.loader", " + speed loader");
    this.add(
        "create_aeronautics_potato_warfare.gunsmith.hint",
        "Sneak-use with spyglass, repeater, hopper or piston offhand. Shears reset.");

    this.add("block.create_aeronautics_potato_warfare.honeycomb_steamer", "Honeycomb Steamer");
    this.add(
        "create_aeronautics_potato_warfare.display_source.honeycomb_steamer", "Current Volume");
    this.add("create_aeronautics_potato_warfare.display_source.volume_bar", "Volume Bar");
    this.add(
        "create_aeronautics_potato_warfare.configuration.cbcDirectHitSeverity",
        "CBC direct hit severity (0.0–1.0)");
    this.add(
        "create_aeronautics_potato_warfare.configuration.honeycombSmeltTime",
        "Honeycomb smelt time (ticks)");
    this.add(
        "create_aeronautics_potato_warfare.configuration.pointsPerHoneycomb",
        "Points per honeycomb");
    this.add(
        "create_aeronautics_potato_warfare.configuration.protectionCostPerBlock",
        "Protection cost per fully destroyed block");
    this.add(
        "create_aeronautics_potato_warfare.configuration.smallSteamerCapacity",
        "Small steamer capacity");
    this.add(
        "create_aeronautics_potato_warfare.configuration.mediumSteamerCapacity",
        "Medium steamer capacity");
    this.add(
        "create_aeronautics_potato_warfare.configuration.largeSteamerCapacity",
        "Large steamer capacity");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_basics.header",
        "Honeycomb Steamer");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiblock.header",
        "Multiblock Steamers");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_protection.header",
        "Protection & Automation");
    this.add(
        "create_aeronautics_potato_warfare.ponder.mod_name", "Create Aeronautics: Potato Warfare");
    this.add("itemGroup.create_aeronautics_potato_warfare", "Create Aeronautics: Potato Warfare");
    this.add("item.create_aeronautics_potato_warfare.boosted_carrot", "Boosted Carrot");
    this.add("item.create_aeronautics_potato_warfare.ember_potato", "Ember Potato");
    this.add("item.create_aeronautics_potato_warfare.solid_gold_carrot", "Solid Gold Carrot");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_basics.text_1",
        "Honeycomb Steamers protect blocks on a Sable physical body");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_basics.text_2",
        "A steamer not placed on a physical body cannot be used");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_basics.text_3",
        "Honeycomb Steamers must be placed on a physical body; they only work on a physical body!");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_basics.text_4",
        "Right-click the steamer to open its interface");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_basics.text_5",
        "Insert honeycomb as input and any furnace fuel");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_basics.text_6",
        "While smelting honeycomb, it builds up protection for its physical body");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiblock.text_1",
        "A complete 2×2×2 cube forms a Medium Steamer with stronger protection capability");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiblock.text_2",
        "Right-click any block to open the steamer interface");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiblock.text_3",
        "Steamers can be stacked up to 3×3×3");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiblock.text_4",
        "When building a larger steamer, items in the original steamer drop out and its stored"
            + " protection is lost");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiblock.text_5",
        "Breaking any member dissolves the structure into standalone steamers");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiple_steamers.header",
        "Multiple Steamers");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiple_steamers.text_1",
        "Placing multiple separate steamers on a physical body is unwise...");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiple_steamers.text_2",
        "When defending, both steamers are drained");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiple_steamers.text_3",
        "If any one steamer fails to defend, the structure will be destroyed");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_protection.text_1",
        "When the physical body is about to be destroyed...");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_protection.text_2",
        "...the steamer will protect its blocks");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_protection.text_3",
        "Comparators and Display Links can show the steamer's status");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_basics.header", "Potato Turret");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_basics.text_1",
        "Potato Turrets need rotational power to work");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_basics.text_2",
        "Feed ammo into the turret with an andesite funnel and belt");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_basics.text_3",
        "Apply a redstone signal and the turret fires automatically");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_basics.text_4",
        "As long as it has ammo and power, it keeps firing");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_manual_aiming.header",
        "Manual Aiming");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_manual_aiming.text_1",
        "Right-click the turret base with an empty hand to take control");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_manual_aiming.text_2",
        "The turret follows the direction you are looking");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_manual_aiming.text_3",
        "Right-click again to stop controlling it");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_seat_binding.header",
        "Seat Binding");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_seat_binding.text_1",
        "Right-click a seat while holding a Potato Turret to bind it to that seat");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_seat_binding.text_2",
        "A bound turret remembers that seat");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_seat_binding.text_3",
        "Multiple turrets can be bound to the same seat");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_seat_binding.text_4",
        "When a player sits on the seat, bound turrets automatically follow their view");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_seat_binding.text_5",
        "Every turret bound to that seat turns together");
    this.add(
        "item.create_aeronautics_potato_warfare.boosted_carrot.tooltip.summary",
        "When fired from a Potato Cannon, _locks onto and tracks targets_");
    this.add(
        "item.create_aeronautics_potato_warfare.ember_potato.tooltip.summary",
        "_This snack is so delicious that enemies would explode_");
    this.add("item.create_aeronautics_potato_warfare.hot_roll", "Hot Roll");
    this.add(
        "item.create_aeronautics_potato_warfare.hot_roll.tooltip.summary",
        "When fired from a Potato Cannon, _explodes on impact and ignites nearby blocks_");
    this.add(
        "item.create_aeronautics_potato_warfare.solid_gold_carrot.tooltip.summary",
        "When fired from a Potato Cannon, _flies fast without gravity or drag_");
    this.add("block.create_aeronautics_potato_warfare.potato_turret", "Potato Turret");
    this.add(
        "message.create_aeronautics_potato_warfare.turret.too_far_away", "You are too far away!");
    this.add("message.create_aeronautics_potato_warfare.turret.controlling", "Controlling: %1$s");
    this.add(
        "message.create_aeronautics_potato_warfare.turret.stopped_controlling",
        "Stopped controlling: %1$s");
    this.add(
        "tooltip.create_aeronautics_potato_warfare.turret.aim_bound",
        "Bound to aim source at %1$s, %2$s, %3$s");
    this.add(
        "tooltip.create_aeronautics_potato_warfare.turret.aim_unbind",
        "Right-click in the air to clear the binding");
    this.add(
        "message.create_aeronautics_potato_warfare.turret.aim_bound",
        "Bound to aim source at %1$s, %2$s, %3$s");
    this.add(
        "message.create_aeronautics_potato_warfare.turret.aim_unbound",
        "Aim source binding cleared");
    this.add("create_aeronautics_potato_warfare.turret.limit.max_elevation", "Max Elevation");
    this.add("create_aeronautics_potato_warfare.turret.limit.max_depression", "Max Depression");
    this.add("create_aeronautics_potato_warfare.turret.limit.max_left_yaw", "Max Left Yaw");
    this.add("create_aeronautics_potato_warfare.turret.limit.max_right_yaw", "Max Right Yaw");
    this.add("block.create_aeronautics_potato_warfare.spyglass_scope", "Spyglass Scope");
    this.add(
        "message.create_aeronautics_potato_warfare.scope.too_far_away", "You are too far away!");
    this.add("message.create_aeronautics_potato_warfare.scope.controlling", "Using: %1$s");
    this.add(
        "message.create_aeronautics_potato_warfare.scope.stopped_controlling",
        "Stopped using: %1$s");
    this.add(
        "tooltip.create_aeronautics_potato_warfare.scope.seat_bound",
        "Bound to seat at %1$s, %2$s, %3$s");
    this.add(
        "tooltip.create_aeronautics_potato_warfare.scope.seat_unbind",
        "Right-click in the air to clear the binding");
    this.add(
        "message.create_aeronautics_potato_warfare.scope.seat_bound",
        "Bound to seat at %1$s, %2$s, %3$s");
    this.add(
        "message.create_aeronautics_potato_warfare.scope.seat_unbound", "Seat binding cleared");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_basics.header", "Spyglass Scope");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_basics.text_1",
        "Right-click the scope with an empty hand to look through it");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_basics.text_2",
        "Move your view to rotate the scope freely");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_basics.text_3",
        "Press Shift to leave the scope");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_turret_binding.header",
        "Binding a Potato Turret");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_turret_binding.text_1",
        "Right-click the scope while holding a Potato Turret to bind the turret");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_turret_binding.text_2",
        "A bound turret follows the scope's current aim");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_redstone_control.header",
        "Redstone Control");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_redstone_control.text_1",
        "Bind the scope to a seat so it can be controlled by redstone");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_redstone_control.text_2",
        "A rising redstone signal activates the scope for the player on the seat");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_redstone_control.text_3",
        "If the player is already using this scope, the next rising signal makes them leave");
  }
}
