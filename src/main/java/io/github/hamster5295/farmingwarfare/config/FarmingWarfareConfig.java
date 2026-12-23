package io.github.hamster5295.farmingwarfare.config;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Server gameplay configuration. File: {@code farming-warfare-server.toml}. */
public final class FarmingWarfareConfig {
  public static final String FILE_NAME = "farming-warfare-server.toml";

  private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
  private static final ModConfigSpec SPEC;

  static {
    ProtectionConfig.define(BUILDER);
    SteamerConfig.define(BUILDER);
    SPEC = BUILDER.build();
  }

  private FarmingWarfareConfig() {}

  public static void register(final ModContainer modContainer) {
    modContainer.registerConfig(ModConfig.Type.SERVER, SPEC, FILE_NAME);
  }
}
