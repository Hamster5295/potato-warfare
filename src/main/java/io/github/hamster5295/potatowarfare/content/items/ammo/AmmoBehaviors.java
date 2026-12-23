package io.github.hamster5295.potatowarfare.content.items.ammo;

import io.github.hamster5295.potatowarfare.common.tags.ModTags;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Resolves ammo behavior from an item component first, then registered item-tag rules. */
public final class AmmoBehaviors {
  private static final List<Rule> RULES = new ArrayList<>();

  static {
    register(ModTags.SEED_AMMO, new AmmoBehavior(3, 3, false, 64.0, 0.15F, 0.1));
  }

  private AmmoBehaviors() {}

  public static void register(final TagKey<Item> tag, final AmmoBehavior behavior) {
    RULES.add(new Rule(tag, behavior));
  }

  public static boolean isSeedAmmo(final Item item) {
    return item.builtInRegistryHolder().is(ModTags.SEED_AMMO);
  }

  public static AmmoBehavior resolve(final ItemStack stack) {
    final AmmoBehavior component = stack.get(AmmoComponents.AMMO_BEHAVIOR.get());
    if (component != null) {
      return component;
    }
    for (final Rule rule : RULES) {
      if (stack.is(rule.tag)) {
        return rule.behavior;
      }
    }
    return AmmoBehavior.DEFAULT;
  }

  private record Rule(TagKey<Item> tag, AmmoBehavior behavior) {}
}
