package io.github.hamster5295.potatowarfare.content.blocks.turret;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

/** White-box control for a single independently adjustable turret aiming limit. */
final class PotatoTurretLimitBehaviour extends ScrollValueBehaviour {
  private static final BehaviourType<PotatoTurretLimitBehaviour> PITCH_FRONT_TYPE =
      new BehaviourType<>();
  private static final BehaviourType<PotatoTurretLimitBehaviour> PITCH_BACK_TYPE =
      new BehaviourType<>();
  private static final BehaviourType<PotatoTurretLimitBehaviour> YAW_LEFT_TYPE =
      new BehaviourType<>();
  private static final BehaviourType<PotatoTurretLimitBehaviour> YAW_RIGHT_TYPE =
      new BehaviourType<>();

  private final PotatoTurretBlockEntity turret;
  private final PotatoTurretLimitSlot slot;

  PotatoTurretLimitBehaviour(
      final PotatoTurretBlockEntity turret, final PotatoTurretLimitSlot slot) {
    super(
        Component.translatable(slot.labelKey()),
        turret,
        new PotatoTurretLimitValueBoxTransform(slot));
    this.turret = turret;
    this.slot = slot;
  }

  @Override
  public BehaviourType<?> getType() {
    return switch (this.slot) {
      case PITCH_FRONT -> PITCH_FRONT_TYPE;
      case PITCH_BACK -> PITCH_BACK_TYPE;
      case YAW_LEFT -> YAW_LEFT_TYPE;
      case YAW_RIGHT -> YAW_RIGHT_TYPE;
    };
  }

  @Override
  public int netId() {
    return this.slot.ordinal();
  }

  @Override
  public boolean isSafeNBT() {
    return true;
  }

  @Override
  public void write(
      final CompoundTag nbt, final HolderLookup.Provider registries, final boolean clientPacket) {
    // Limit values are stored directly on the turret block entity.
  }

  @Override
  public void read(
      final CompoundTag nbt, final HolderLookup.Provider registries, final boolean clientPacket) {
    // Limit values are stored directly on the turret block entity.
  }

  @Override
  public ValueSettingsBoard createBoard(final Player player, final BlockHitResult hitResult) {
    return new ValueSettingsBoard(
        this.label,
        this.slot.maxValue(),
        this.slot.isPitch() ? 5 : 15,
        ImmutableList.of(Component.translatable(this.slot.labelKey())),
        new ValueSettingsFormatter(settings -> Component.literal(settings.value() + "°")));
  }

  @Override
  public ValueSettings getValueSettings() {
    return new ValueSettings(0, this.turret.getLimitValue(this.slot));
  }

  @Override
  public void setValueSettings(
      final Player player, final ValueSettings valueSetting, final boolean ctrlDown) {
    if (this.turret.setLimitValue(this.slot, valueSetting.value())) {
      this.playFeedbackSound(this);
    }
  }

  @Override
  public String formatValue() {
    return this.turret.getLimitValue(this.slot) + "°";
  }
}
