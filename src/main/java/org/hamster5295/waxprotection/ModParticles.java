package org.hamster5295.waxprotection;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModParticles {
  public static final DeferredRegister<ParticleType<?>> PARTICLES =
      DeferredRegister.create(Registries.PARTICLE_TYPE, CreateAeronauticsWaxProtection.MODID);

  public static final DeferredHolder<ParticleType<?>, SimpleParticleType> HONEY_SMOKE =
      PARTICLES.register("honey_smoke", () -> new SimpleParticleType(false));

  public static final DeferredHolder<ParticleType<?>, SimpleParticleType> HONEY_PARTICLE =
      PARTICLES.register("honey_particle", () -> new SimpleParticleType(false));

  private ModParticles() {}
}
