package io.github.hamster5295.potatowarfare.content.blocks.turret;

import com.simibubi.create.AllTags;
import com.simibubi.create.content.contraptions.actors.seat.SeatEntity;
import io.github.hamster5295.potatowarfare.integration.sable.SableSeatSpace;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Seat location stored on a turret item and carried into the placed turret. */
public record PotatoTurretSeatBinding(
    @Nullable ResourceKey<Level> dimension,
    @Nullable BlockPos pos,
    @Nullable UUID subLevelId,
    @Nullable BlockPos offset) {
  private static final String SEAT_BINDING_TAG = "SeatBinding";
  private static final String RELATIVE_TAG = "Relative";
  private static final String OFFSET_TAG = "Offset";
  private static final String DIMENSION_TAG = "Dimension";
  private static final String POSITION_TAG = "Position";
  private static final String SUB_LEVEL_TAG = "SubLevel";

  public PotatoTurretSeatBinding {
    if (offset != null) {
      offset = offset.immutable();
      dimension = null;
      pos = null;
      subLevelId = null;
    } else {
      if (dimension == null || pos == null) {
        throw new IllegalArgumentException("Absolute seat binding requires dimension and position");
      }
      pos = pos.immutable();
    }
  }

  public PotatoTurretSeatBinding(
      final ResourceKey<Level> dimension, final BlockPos pos, @Nullable final UUID subLevelId) {
    this(dimension, pos, subLevelId, null);
  }

  public static PotatoTurretSeatBinding relative(final BlockPos offset) {
    return new PotatoTurretSeatBinding(null, null, null, offset);
  }

  public boolean isRelative() {
    return this.offset != null;
  }

  public void writeTo(final CompoundTag parent) {
    final CompoundTag tag = new CompoundTag();
    if (this.isRelative()) {
      tag.putBoolean(RELATIVE_TAG, true);
      tag.putLong(OFFSET_TAG, this.offset.asLong());
    } else {
      tag.putString(DIMENSION_TAG, this.dimension.location().toString());
      tag.putLong(POSITION_TAG, this.pos.asLong());
      if (this.subLevelId != null) {
        tag.putUUID(SUB_LEVEL_TAG, this.subLevelId);
      }
    }
    parent.put(SEAT_BINDING_TAG, tag);
  }

  @Nullable
  public static PotatoTurretSeatBinding readFrom(final CompoundTag parent) {
    if (!parent.contains(SEAT_BINDING_TAG, Tag.TAG_COMPOUND)) {
      return null;
    }
    final CompoundTag tag = parent.getCompound(SEAT_BINDING_TAG);
    if (tag.getBoolean(RELATIVE_TAG) && tag.contains(OFFSET_TAG, Tag.TAG_LONG)) {
      return relative(BlockPos.of(tag.getLong(OFFSET_TAG)));
    }
    if (!tag.contains(DIMENSION_TAG, Tag.TAG_STRING) || !tag.contains(POSITION_TAG, Tag.TAG_LONG)) {
      return null;
    }
    final ResourceLocation dimensionId = ResourceLocation.tryParse(tag.getString(DIMENSION_TAG));
    if (dimensionId == null) {
      return null;
    }
    final ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION, dimensionId);
    final UUID subLevelId = tag.hasUUID(SUB_LEVEL_TAG) ? tag.getUUID(SUB_LEVEL_TAG) : null;
    return new PotatoTurretSeatBinding(
        dimension, BlockPos.of(tag.getLong(POSITION_TAG)), subLevelId);
  }

  public PotatoTurretSeatBinding normalizedFor(final ServerLevel level, final BlockPos turretPos) {
    if (this.isRelative() || this.dimension == null || this.pos == null) {
      return this;
    }
    if (!level.dimension().equals(this.dimension)) {
      return this;
    }
    final UUID turretBody = SableSeatSpace.containingSubLevelId(level, turretPos);
    if (!SableSeatSpace.matches(level, this.pos, turretBody)) {
      return this;
    }
    return relative(this.pos.subtract(turretPos));
  }

  @Nullable
  public ServerPlayer findSeatedPlayer(final ServerLevel level, final BlockPos turretPos) {
    final BlockPos seatPos;
    if (this.isRelative()) {
      final UUID turretBody = SableSeatSpace.containingSubLevelId(level, turretPos);
      seatPos = turretPos.offset(this.offset);
      if (!SableSeatSpace.matches(level, seatPos, turretBody)) {
        return null;
      }
    } else {
      if (this.dimension == null
          || this.pos == null
          || !level.dimension().equals(this.dimension)
          || !SableSeatSpace.matches(level, this.pos, this.subLevelId)) {
        return null;
      }
      seatPos = this.pos;
    }
    if (!level.getBlockState(seatPos).is(AllTags.AllBlockTags.SEATS.tag)) {
      return null;
    }

    for (final SeatEntity seat : level.getEntitiesOfClass(SeatEntity.class, new AABB(seatPos))) {
      for (final Entity passenger : seat.getPassengers()) {
        if (passenger instanceof ServerPlayer player && player.isAlive() && !player.isSpectator()) {
          return player;
        }
      }
    }
    return null;
  }
}
