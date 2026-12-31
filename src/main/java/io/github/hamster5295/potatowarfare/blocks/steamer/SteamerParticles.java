package io.github.hamster5295.potatowarfare.blocks.steamer;

import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class SteamerParticles {
  public static final DeferredRegister<ParticleType<?>> PARTICLES =
      DeferredRegister.create(Registries.PARTICLE_TYPE, PotatoWarfareMod.MODID);

  public static final DeferredHolder<ParticleType<?>, SimpleParticleType> HONEY_SMOKE =
      PARTICLES.register("honey_smoke", () -> new SimpleParticleType(false));

  public static final DeferredHolder<ParticleType<?>, SimpleParticleType> HONEY_PARTICLE =
      PARTICLES.register("honey_particle", () -> new SimpleParticleType(false));

  public static void register(final IEventBus modEventBus) {
    PARTICLES.register(modEventBus);
  }

  private SteamerParticles() {}
}
