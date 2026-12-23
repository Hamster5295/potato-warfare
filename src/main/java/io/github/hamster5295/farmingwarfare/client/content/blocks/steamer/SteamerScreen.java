package io.github.hamster5295.farmingwarfare.client.content.blocks.steamer;

import io.github.hamster5295.farmingwarfare.bootstrap.FarmingWarfareMod;
import io.github.hamster5295.farmingwarfare.common.display.CapacityDisplay;
import io.github.hamster5295.farmingwarfare.content.blocks.steamer.menu.SteamerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class SteamerScreen extends AbstractContainerScreen<SteamerMenu> {
  private static final ResourceLocation TEXTURE =
      ResourceLocation.fromNamespaceAndPath(
          FarmingWarfareMod.MODID, "textures/gui/honeycomb_steamer.png");

  private static final ResourceLocation LIT_PROGRESS_SPRITE =
      ResourceLocation.withDefaultNamespace("container/furnace/lit_progress");
  private static final ResourceLocation BURN_PROGRESS_SPRITE =
      ResourceLocation.withDefaultNamespace("container/furnace/burn_progress");

  private static final int FLAME_X = 56;
  private static final int FLAME_Y = 36;
  private static final int FLAME_SPRITE_SIZE = 14;

  private static final int ARROW_X = 79;
  private static final int ARROW_Y = 34;
  private static final int ARROW_SPRITE_WIDTH = 24;
  private static final int ARROW_SPRITE_HEIGHT = 16;

  // Frame area in the GUI texture; the dark inner area is filled dynamically.
  private static final int GAUGE_X = 108;
  private static final int GAUGE_Y = 16;
  private static final int GAUGE_WIDTH = 22;
  private static final int GAUGE_HEIGHT = 58;
  private static final int CAPACITY_LABEL_Y = 75;
  private static final int CAPACITY_LABEL_COLOR = 0xB77A12;

  private static final int GAUGE_INNER_X = 111;
  private static final int GAUGE_INNER_Y = 19;
  private static final int GAUGE_INNER_WIDTH = 16;
  private static final int GAUGE_INNER_HEIGHT = 52;

  private static final int CAPACITY_COLOR = 0xFFE0A526;
  private static final int CAPACITY_HIGHLIGHT = 0xFFFFD76A;
  private static final int CAPACITY_SHADOW = 0xFFB77A12;

  public SteamerScreen(final SteamerMenu menu, final Inventory inventory, final Component title) {
    super(menu, inventory, title);
    this.imageWidth = 176;
    this.imageHeight = 166;
  }

  @Override
  protected void renderBg(
      final GuiGraphics graphics, final float partialTick, final int mouseX, final int mouseY) {
    final int x = this.leftPos;
    final int y = this.topPos;
    graphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

    if (this.menu.isLit()) {
      final int flameHeight = Mth.ceil(this.menu.getBurnProgress() * 13.0F) + 1;
      graphics.blitSprite(
          LIT_PROGRESS_SPRITE,
          FLAME_SPRITE_SIZE,
          FLAME_SPRITE_SIZE,
          0,
          FLAME_SPRITE_SIZE - flameHeight,
          x + FLAME_X,
          y + FLAME_Y + FLAME_SPRITE_SIZE - flameHeight,
          FLAME_SPRITE_SIZE,
          flameHeight);
    }

    final int arrowWidth = Mth.ceil(this.menu.getCookProgress() * (float) ARROW_SPRITE_WIDTH);
    if (arrowWidth > 0) {
      graphics.blitSprite(
          BURN_PROGRESS_SPRITE,
          ARROW_SPRITE_WIDTH,
          ARROW_SPRITE_HEIGHT,
          0,
          0,
          x + ARROW_X,
          y + ARROW_Y,
          arrowWidth,
          ARROW_SPRITE_HEIGHT);
    }

    final int fillHeight = this.menu.getCapacityFillHeight(GAUGE_INNER_HEIGHT);
    if (fillHeight > 0) {
      final int left = x + GAUGE_INNER_X;
      final int right = left + GAUGE_INNER_WIDTH;
      final int top = y + GAUGE_INNER_Y + GAUGE_INNER_HEIGHT - fillHeight;
      final int bottom = top + fillHeight;

      graphics.fill(left, top, right, bottom, CAPACITY_COLOR);
      graphics.fill(left, top, left + 2, bottom, CAPACITY_HIGHLIGHT);
      graphics.fill(right - 2, top, right, bottom, CAPACITY_SHADOW);
    }
  }

  @Override
  protected void renderLabels(final GuiGraphics graphics, final int mouseX, final int mouseY) {
    graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);
    graphics.drawString(
        this.font,
        this.playerInventoryTitle,
        this.inventoryLabelX,
        this.inventoryLabelY,
        0x404040,
        false);

    final String capacityText = this.menu.getCapacity() + " / " + this.menu.getCapacityMax();
    final int capacityTextX = GAUGE_X + GAUGE_WIDTH / 2 - this.font.width(capacityText) / 2;
    graphics.drawString(
        this.font, capacityText, capacityTextX, CAPACITY_LABEL_Y, CAPACITY_LABEL_COLOR, false);
  }

  @Override
  protected void renderTooltip(final GuiGraphics graphics, final int mouseX, final int mouseY) {
    super.renderTooltip(graphics, mouseX, mouseY);

    if (this.isHovering(GAUGE_X, GAUGE_Y, GAUGE_WIDTH, GAUGE_HEIGHT, mouseX, mouseY)) {
      graphics.renderTooltip(
          this.font,
          CapacityDisplay.line(
              this.menu.getCapacity(),
              this.menu.getCapacityMax(),
              CapacityDisplay.TOOLTIP_BAR_WIDTH),
          mouseX,
          mouseY);
    }
  }
}
