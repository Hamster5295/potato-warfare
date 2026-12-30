package io.github.hamster5295.potatowarfare.common.binding;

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
import net.minecraft.world.level.Level;

/** Reusable block reference supporting absolute and Sable sub-level relative bindings. */
public record SableBlockBinding(
    @Nullable ResourceKey<Level> dimension,
    @Nullable BlockPos pos,
    @Nullable UUID subLevelId,
    @Nullable BlockPos offset) {
  private static final String RELATIVE_TAG = "Relative";
  private static final String OFFSET_TAG = "Offset";
  private static final String DIMENSION_TAG = "Dimension";
  private static final String POSITION_TAG = "Position";
  private static final String SUB_LEVEL_TAG = "SubLevel";

  public SableBlockBinding {
    if (offset != null) {
      offset = offset.immutable();
      dimension = null;
      pos = null;
      subLevelId = null;
    } else {
      if (dimension == null || pos == null) {
        throw new IllegalArgumentException(
            "Absolute block binding requires dimension and position");
      }
      pos = pos.immutable();
    }
  }

  public SableBlockBinding(
      final ResourceKey<Level> dimension, final BlockPos pos, @Nullable final UUID subLevelId) {
    this(dimension, pos, subLevelId, null);
  }

  public static SableBlockBinding relative(final BlockPos offset) {
    return new SableBlockBinding(null, null, null, offset);
  }

  public boolean isRelative() {
    return this.offset != null;
  }

  public void writeTo(
      final CompoundTag parent, final String bindingTag, @Nullable final String legacyTag) {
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
    if (legacyTag != null && !legacyTag.equals(bindingTag)) {
      parent.remove(legacyTag);
    }
    parent.put(bindingTag, tag);
  }

  @Nullable
  public static SableBlockBinding readFrom(
      final CompoundTag parent, final String bindingTag, @Nullable final String legacyTag) {
    final String actualTag;
    if (parent.contains(bindingTag, Tag.TAG_COMPOUND)) {
      actualTag = bindingTag;
    } else if (legacyTag != null && parent.contains(legacyTag, Tag.TAG_COMPOUND)) {
      actualTag = legacyTag;
    } else {
      return null;
    }
    final CompoundTag tag = parent.getCompound(actualTag);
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
    return new SableBlockBinding(dimension, BlockPos.of(tag.getLong(POSITION_TAG)), subLevelId);
  }

  public SableBlockBinding normalizedFor(final ServerLevel level, final BlockPos anchorPos) {
    if (this.isRelative() || this.dimension == null || this.pos == null) {
      return this;
    }
    if (!level.dimension().equals(this.dimension)) {
      return this;
    }
    final UUID anchorBody = SableSeatSpace.containingSubLevelId(level, anchorPos);
    if (!SableSeatSpace.matches(level, this.pos, anchorBody)) {
      return this;
    }
    return relative(this.pos.subtract(anchorPos));
  }

  @Nullable
  public BlockPos resolveTargetPos(final ServerLevel level, final BlockPos anchorPos) {
    if (this.isRelative()) {
      final UUID anchorBody = SableSeatSpace.containingSubLevelId(level, anchorPos);
      final BlockPos targetPos = anchorPos.offset(this.offset);
      if (!SableSeatSpace.matches(level, targetPos, anchorBody)) {
        return null;
      }
      return targetPos;
    }
    if (this.dimension == null
        || this.pos == null
        || !level.dimension().equals(this.dimension)
        || !SableSeatSpace.matches(level, this.pos, this.subLevelId)) {
      return null;
    }
    return this.pos;
  }
}
