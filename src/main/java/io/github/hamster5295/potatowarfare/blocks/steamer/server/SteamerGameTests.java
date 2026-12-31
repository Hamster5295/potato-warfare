package io.github.hamster5295.potatowarfare.blocks.steamer.server;

import io.github.hamster5295.potatowarfare.api.ProtectionOutcome;
import io.github.hamster5295.potatowarfare.api.ProtectionResult;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.multiblock.MultiblockManager;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.multiblock.SteamerTier;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionBody;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionParticipant;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionParticipantRegistry;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionService;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.ProtectionTargetResolver;
import io.github.hamster5295.potatowarfare.blocks.steamer.server.protection.SteamerParticipantProvider;
import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.joml.Vector3d;

/** Server-side smoke tests for steamer multiblocks and protection settlement. */
@GameTestHolder(PotatoWarfareMod.MODID)
@PrefixGameTestTemplate(false)
public final class SteamerGameTests {
  private static final String TEMPLATE = "platform";

  private SteamerGameTests() {}

  @GameTest(template = TEMPLATE, timeoutTicks = 100)
  public static void multiblockSharesCapacityAndProtectsAsOne(final GameTestHelper helper) {
    final BlockPos origin = new BlockPos(1, 1, 1);
    for (int dx = 0; dx < 2; dx++) {
      for (int dy = 0; dy < 2; dy++) {
        for (int dz = 0; dz < 2; dz++) {
          helper.setBlock(origin.offset(dx, dy, dz), SteamerContent.BLOCK.get());
        }
      }
    }

    final ServerLevel level = helper.getLevel();
    final BlockPos absoluteOrigin = helper.absolutePos(origin);
    MultiblockManager.tryForm(level, absoluteOrigin);

    final SteamerBlockEntity controller = helper.getBlockEntity(origin);
    final SteamerBlockEntity member = helper.getBlockEntity(origin.offset(1, 0, 0));
    helper.assertTrue(
        controller.isController(), "Expected the minimum corner to become controller");
    helper.assertValueEqual(controller.getTier(), SteamerTier.MEDIUM, "multiblock tier");
    helper.assertTrue(member.isMember(), "Expected other blocks to become members");

    controller.setCapacity(100);
    helper.assertValueEqual(controller.getCapacity(), 100, "controller capacity");
    helper.assertValueEqual(member.getCapacity(), 100, "member delegates capacity");

    final ProtectionParticipantRegistry registry = new ProtectionParticipantRegistry();
    registry.register(new SteamerParticipantProvider());
    final List<ProtectionParticipant> participants =
        registry.resolve(level, List.of(controller, member));
    helper.assertValueEqual(participants.size(), 1, "multiblock participant count");
    helper.assertTrue(participants.getFirst() == controller, "Only the controller participates");

    final ProtectionBody body =
        pos -> new Vector3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    final ProtectionTargetResolver resolver =
        new ProtectionTargetResolver() {
          @Override
          public ProtectionBody findBody(final Level queriedLevel, final BlockPos pos) {
            return body;
          }

          @Override
          public List<ProtectionParticipant> findParticipants(
              final ServerLevel queriedLevel, final ProtectionBody queriedBody) {
            return registry.resolve(queriedLevel, List.of(controller));
          }
        };
    final ProtectionService protectionService = new ProtectionService(resolver, () -> 20);

    controller.setCapacity(25);
    final ProtectionResult protectedResult =
        protectionService.tryProtect(level, absoluteOrigin, 1.0F);
    helper.assertValueEqual(
        protectedResult.outcome(), ProtectionOutcome.PROTECTED, "protected outcome");
    helper.assertValueEqual(controller.getCapacity(), 5, "capacity after protection");

    final ProtectionResult insufficientResult =
        protectionService.tryProtect(level, absoluteOrigin, 1.0F);
    helper.assertValueEqual(
        insufficientResult.outcome(), ProtectionOutcome.INSUFFICIENT, "insufficient outcome");
    helper.assertValueEqual(controller.getCapacity(), 5, "failed protection keeps capacity");
    helper.succeed();
  }

  @GameTest(template = TEMPLATE, timeoutTicks = 40)
  public static void standaloneSteamerLightsWhenFueled(final GameTestHelper helper) {
    final BlockPos pos = new BlockPos(1, 1, 1);
    helper.setBlock(pos, SteamerContent.BLOCK.get());
    final SteamerBlockEntity steamer = helper.getBlockEntity(pos);
    steamer
        .getInventory()
        .setStackInSlot(SteamerInventory.INPUT_SLOT, new ItemStack(Items.HONEYCOMB, 1));
    steamer.getInventory().setStackInSlot(SteamerInventory.FUEL_SLOT, new ItemStack(Items.COAL, 1));

    helper.runAfterDelay(
        2,
        () -> {
          helper.assertTrue(steamer.isLit(), "Expected a fueled steamer to light");
          helper.assertValueEqual(steamer.getCapacity(), 0, "Capacity before smelting finishes");
          helper.succeed();
        });
  }
}
