package org.hamster5295.waxprotection.config;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Server gameplay configuration. File: {@code wax-protection-server.toml}. */
public final class WaxProtectionConfig {
  public static final String FILE_NAME = "wax-protection-server.toml";

  private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
  private static final ModConfigSpec SPEC;

  static {
    ProtectionConfig.define(BUILDER);
    SteamerConfig.define(BUILDER);
    SPEC = BUILDER.build();
  }

  private WaxProtectionConfig() {}

  public static void register(final ModContainer modContainer) {
    modContainer.registerConfig(ModConfig.Type.SERVER, SPEC, FILE_NAME);
  }
}
