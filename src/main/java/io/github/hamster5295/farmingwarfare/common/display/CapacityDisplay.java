package io.github.hamster5295.farmingwarfare.common.display;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Shared text formatting for capacity displays and tooltips. */
public final class CapacityDisplay {
  public static final int TOOLTIP_BAR_WIDTH = 10;
  public static final int DISPLAY_LINK_MAX_BAR_WIDTH = 20;

  private CapacityDisplay() {}

  public static MutableComponent numeric(final int current, final int limit) {
    return Component.literal(current + " / " + limit).withStyle(ChatFormatting.GOLD);
  }

  private static int filledSegments(final int current, final int limit, final int width) {
    final int clampedWidth = Math.max(0, width);
    final int clampedCurrent = Math.max(0, Math.min(limit, current));
    if (clampedWidth == 0 || limit <= 0 || clampedCurrent <= 0) {
      return 0;
    }
    return (int)
        Math.min(
            clampedWidth,
            Math.max(
                1, Math.ceil((double) clampedCurrent * (double) clampedWidth / (double) limit)));
  }

  /** Builds a colored character progress bar such as {@code [||||||....]}. */
  public static MutableComponent bar(final int current, final int limit, final int width) {
    final int clampedWidth = Math.max(0, width);
    final int filled = filledSegments(current, limit, clampedWidth);

    final MutableComponent result = Component.literal("[").withStyle(ChatFormatting.GRAY);
    if (filled > 0) {
      result.append(Component.literal("|".repeat(filled)).withStyle(ChatFormatting.GREEN));
    }
    if (filled < clampedWidth) {
      result.append(
          Component.literal("|".repeat(clampedWidth - filled)).withStyle(ChatFormatting.DARK_RED));
    }
    result.append(Component.literal("]").withStyle(ChatFormatting.GRAY));
    return result;
  }

  /** Builds a bar with spaces for empty segments, such as {@code [||| ]}. */
  public static MutableComponent volumeBar(final int current, final int limit, final int width) {
    final int clampedWidth = Math.max(0, width);
    final int filled = filledSegments(current, limit, clampedWidth);

    final MutableComponent result = Component.literal("[").withStyle(ChatFormatting.GRAY);
    if (filled > 0) {
      result.append(Component.literal("|".repeat(filled)).withStyle(ChatFormatting.GREEN));
    }
    if (filled < clampedWidth) {
      result.append(Component.literal(" ".repeat(clampedWidth - filled)));
    }
    result.append(Component.literal("]").withStyle(ChatFormatting.GRAY));
    return result;
  }

  /** Progress bar followed by the exact {@code current / limit} value. */
  public static MutableComponent line(final int current, final int limit, final int width) {
    if (width <= 0) {
      return numeric(current, limit);
    }
    return bar(current, limit, width)
        .append(Component.literal(" ").withStyle(ChatFormatting.GRAY))
        .append(numeric(current, limit));
  }

  /** Capacity line indented for the first level of a Create goggle tooltip. */
  public static MutableComponent goggleLine(final int current, final int limit) {
    return Component.literal("    ").append(line(current, limit, TOOLTIP_BAR_WIDTH));
  }
}
