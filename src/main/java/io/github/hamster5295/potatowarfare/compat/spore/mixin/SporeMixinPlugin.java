package io.github.hamster5295.potatowarfare.compat.spore.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Applies the Spore compatibility mixins only when Spore is present. */
public final class SporeMixinPlugin implements IMixinConfigPlugin {
  private static final String SPORE_MOD_ID = "spore";

  @Override
  public void onLoad(final String mixinPackage) {}

  @Override
  public String getRefMapperConfig() {
    return null;
  }

  @Override
  public boolean shouldApplyMixin(final String targetClassName, final String mixinClassName) {
    final LoadingModList modList = LoadingModList.get();
    return modList != null && modList.getModFileById(SPORE_MOD_ID) != null;
  }

  @Override
  public void acceptTargets(final Set<String> myTargets, final Set<String> otherTargets) {}

  @Override
  public List<String> getMixins() {
    return null;
  }

  @Override
  public void preApply(
      final String targetClassName,
      final ClassNode targetClass,
      final String mixinClassName,
      final IMixinInfo mixinInfo) {}

  @Override
  public void postApply(
      final String targetClassName,
      final ClassNode targetClass,
      final String mixinClassName,
      final IMixinInfo mixinInfo) {}
}
