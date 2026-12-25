package io.github.hamster5295.potatowarfare.integration.create.arm;

import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes.DepositOnlyArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import io.github.hamster5295.potatowarfare.content.blocks.turret.PotatoTurretContent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registers the Potato Turret as a Create mechanical arm output target. */
public final class PotatoTurretArmIntegration {
  private static final DeferredRegister<ArmInteractionPointType> TYPES =
      DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, PotatoWarfareMod.MODID);

  private static final DeferredHolder<ArmInteractionPointType, ArmInteractionPointType>
      POTATO_TURRET = TYPES.register("potato_turret", PotatoTurretArmInteractionType::new);

  private PotatoTurretArmIntegration() {}

  public static void register(final IEventBus modEventBus) {
    TYPES.register(modEventBus);
  }

  private static final class PotatoTurretArmInteractionType extends ArmInteractionPointType {
    @Override
    public boolean canCreatePoint(final Level level, final BlockPos pos, final BlockState state) {
      return state.is(PotatoTurretContent.BLOCK.get());
    }

    @Override
    public ArmInteractionPoint createPoint(
        final Level level, final BlockPos pos, final BlockState state) {
      return new DepositOnlyArmInteractionPoint(this, level, pos, state);
    }
  }
}
