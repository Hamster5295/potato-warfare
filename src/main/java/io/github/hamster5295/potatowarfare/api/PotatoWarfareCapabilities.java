package io.github.hamster5295.potatowarfare.api;

import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.capabilities.BlockCapability;
import org.jetbrains.annotations.Nullable;

/** Public NeoForge capabilities exposed by this mod. */
public final class PotatoWarfareCapabilities {
  /**
   * Capability for blocks or block entities that can provide an aim direction to a bound turret.
   * Register providers through {@code RegisterCapabilitiesEvent}.
   */
  public static final BlockCapability<AimDirectionProvider, @Nullable Void> AIM_DIRECTION =
      BlockCapability.createVoid(
          ResourceLocation.fromNamespaceAndPath(PotatoWarfareMod.MODID, "aim_direction"),
          AimDirectionProvider.class);

  private PotatoWarfareCapabilities() {}
}
