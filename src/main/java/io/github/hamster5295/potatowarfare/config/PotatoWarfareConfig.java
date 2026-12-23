package io.github.hamster5295.potatowarfare.config;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Server gameplay configuration. File: {@code potato-warfare-server.toml}. */
public final class PotatoWarfareConfig {
  public static final String FILE_NAME = "potato-warfare-server.toml";

  private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
  private static final ModConfigSpec SPEC;

  static {
    ProtectionConfig.define(BUILDER);
    SteamerConfig.define(BUILDER);
    SPEC = BUILDER.build();
  }

  private PotatoWarfareConfig() {}

  public static void register(final ModContainer modContainer) {
    modContainer.registerConfig(ModConfig.Type.SERVER, SPEC, FILE_NAME);
  }
}
