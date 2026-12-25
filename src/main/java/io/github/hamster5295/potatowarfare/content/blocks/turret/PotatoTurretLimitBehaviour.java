package io.github.hamster5295.potatowarfare.content.blocks.turret;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

/** Mirrored white-box control for one of the two turret aiming-limit configuration groups. */
final class PotatoTurretLimitBehaviour extends ScrollValueBehaviour {
  private static final int MAX_PITCH = 60;
  private static final int MAX_YAW = 180;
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
    super(labelFor(slot), turret, new PotatoTurretLimitValueBoxTransform(slot));
    this.turret = turret;
    this.slot = slot;
  }

  private static Component labelFor(final PotatoTurretLimitSlot slot) {
    return Component.translatable(
        slot.group() == PotatoTurretLimitSlot.LimitGroup.PITCH
            ? "create_aeronautics_potato_warfare.turret.limit.pitch"
            : "create_aeronautics_potato_warfare.turret.limit.yaw");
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
    final boolean pitch = this.slot.group() == PotatoTurretLimitSlot.LimitGroup.PITCH;
    final int max = pitch ? MAX_PITCH : MAX_YAW;
    final List<Component> rows =
        pitch
            ? ImmutableList.of(
                Component.translatable(
                    "create_aeronautics_potato_warfare.turret.limit.max_elevation"),
                Component.translatable(
                    "create_aeronautics_potato_warfare.turret.limit.max_depression"))
            : ImmutableList.of(
                Component.translatable(
                    "create_aeronautics_potato_warfare.turret.limit.max_left_yaw"),
                Component.translatable(
                    "create_aeronautics_potato_warfare.turret.limit.max_right_yaw"));
    return new ValueSettingsBoard(
        this.label,
        max,
        pitch ? 5 : 15,
        rows,
        new ValueSettingsFormatter(settings -> Component.literal(settings.value() + "°")));
  }

  @Override
  public ValueSettings getValueSettings() {
    final int value =
        this.slot.group() == PotatoTurretLimitSlot.LimitGroup.PITCH
            ? this.turret.getMaxElevation()
            : this.turret.getMaxLeftYaw();
    return new ValueSettings(0, value);
  }

  @Override
  public void setValueSettings(
      final Player player, final ValueSettings valueSetting, final boolean ctrlDown) {
    final boolean changed =
        this.slot.group() == PotatoTurretLimitSlot.LimitGroup.PITCH
            ? this.turret.setPitchLimit(valueSetting.row(), valueSetting.value())
            : this.turret.setYawLimit(valueSetting.row(), valueSetting.value());
    if (changed) {
      this.playFeedbackSound(this);
    }
  }

  @Override
  public String formatValue() {
    if (this.slot.group() == PotatoTurretLimitSlot.LimitGroup.PITCH) {
      return this.turret.getMaxElevation() + "°/" + this.turret.getMaxDepression() + "°";
    }
    return this.turret.getMaxLeftYaw() + "°/" + this.turret.getMaxRightYaw() + "°";
  }
}
