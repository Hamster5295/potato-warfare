package org.hamster5295.waxprotection.common.particles;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.hamster5295.waxprotection.bootstrap.WaxProtectionMod;

public final class ModParticles {
  public static final DeferredRegister<ParticleType<?>> PARTICLES =
      DeferredRegister.create(Registries.PARTICLE_TYPE, WaxProtectionMod.MODID);

  public static final DeferredHolder<ParticleType<?>, SimpleParticleType> HONEY_SMOKE =
      PARTICLES.register("honey_smoke", () -> new SimpleParticleType(false));

  public static final DeferredHolder<ParticleType<?>, SimpleParticleType> HONEY_PARTICLE =
      PARTICLES.register("honey_particle", () -> new SimpleParticleType(false));

  public static void register(final IEventBus modEventBus) {
    PARTICLES.register(modEventBus);
  }

  private ModParticles() {}
}
