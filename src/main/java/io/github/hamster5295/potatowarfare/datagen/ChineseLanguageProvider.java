package io.github.hamster5295.potatowarfare.datagen;

import io.github.hamster5295.potatowarfare.bootstrap.PotatoWarfareMod;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/** zh_cn translations generated from the mod language keys. */
public final class ChineseLanguageProvider extends LanguageProvider {
  public ChineseLanguageProvider(final PackOutput output) {
    super(output, PotatoWarfareMod.MODID, "zh_cn");
  }

  @Override
  protected void addTranslations() {
    this.add("create_aeronautics_potato_warfare.gunsmith.standard", "标准型");
    this.add("create_aeronautics_potato_warfare.gunsmith.long", "长管型");
    this.add("create_aeronautics_potato_warfare.gunsmith.rapid", "速射型");
    this.add("create_aeronautics_potato_warfare.gunsmith.scatter", "霰射型");
    this.add("create_aeronautics_potato_warfare.gunsmith.loader", " + 快速装填器");
    this.add("create_aeronautics_potato_warfare.gunsmith.hint", "副手放望远镜、红石中继器、漏斗或活塞，潜行右击改装。剪刀重置。");

    this.add("block.create_aeronautics_potato_warfare.honeycomb_steamer", "蜜脾蒸炉");
    this.add("create_aeronautics_potato_warfare.display_source.honeycomb_steamer", "当前容量");
    this.add("create_aeronautics_potato_warfare.display_source.volume_bar", "容量计");
    this.add(
        "create_aeronautics_potato_warfare.configuration.cbcDirectHitSeverity",
        "CBC 直接命中破坏度（0.0–1.0）");
    this.add("create_aeronautics_potato_warfare.configuration.honeycombSmeltTime", "蜜脾烧炼耗时（tick）");
    this.add("create_aeronautics_potato_warfare.configuration.pointsPerHoneycomb", "每个蜜脾获得的点数");
    this.add(
        "create_aeronautics_potato_warfare.configuration.protectionCostPerBlock", "完全破坏一个方块的保护开销");
    this.add("create_aeronautics_potato_warfare.configuration.smallSteamerCapacity", "小蒸炉容量上限");
    this.add("create_aeronautics_potato_warfare.configuration.mediumSteamerCapacity", "中等蒸炉容量上限");
    this.add("create_aeronautics_potato_warfare.configuration.largeSteamerCapacity", "大蒸炉容量上限");
    this.add("create_aeronautics_potato_warfare.ponder.honeycomb_steamer_basics.header", "蜜脾蒸炉");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiblock.header", "多方块蒸炉");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_protection.header", "保护与自动化");
    this.add("create_aeronautics_potato_warfare.ponder.mod_name", "航空学: 土豆战争");
    this.add("itemGroup.create_aeronautics_potato_warfare", "航空学: 土豆战争");
    this.add("item.create_aeronautics_potato_warfare.boosted_carrot", "加力萝卜");
    this.add("item.create_aeronautics_potato_warfare.ember_potato", "余烬马铃薯");
    this.add("item.create_aeronautics_potato_warfare.solid_gold_carrot", "足金胡萝卜");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_basics.text_1",
        "蜜脾蒸炉可以保护物理结构上的方块");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_basics.text_2",
        "未放在物理结构上的蒸炉无法使用");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_basics.text_3",
        "蜜脾蒸炉必须放在物理结构上，它只能在物理结构上工作！");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_basics.text_4", "右键蒸炉打开界面");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_basics.text_5",
        "放入蜜脾作为原料，并加入任意熔炉燃料");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_basics.text_6",
        "烧炼蜜脾时，蒸炉会为所在物理结构积累保护能力");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiblock.text_1",
        "完整的 2×2×2 立方体组成中型蒸炉，有更强的保护能力");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiblock.text_2",
        "右键任意方块可打开蒸炉界面");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiblock.text_3",
        "蒸炉最大可堆叠到 3×3×3");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiblock.text_4",
        "构建更大蒸炉时，原本的小蒸炉内物品将掉出，且原有保护能力丢失");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiblock.text_5",
        "破坏任意成员会解散结构，剩余方块变为独立蒸炉");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiple_steamers.header",
        "多个蒸炉");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiple_steamers.text_1",
        "在物理结构上放置多个独立的蒸炉是不明智的……");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiple_steamers.text_2",
        "防御时，两个蒸炉均会被消耗");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_multiple_steamers.text_3",
        "任意一个蒸炉防御失效都会导致结构被炸毁");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_protection.text_1",
        "当物理结构即将被破坏时……");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_protection.text_2",
        "……蒸炉将保护方块");
    this.add(
        "create_aeronautics_potato_warfare.ponder.honeycomb_steamer_protection.text_3",
        "比较器和显示链接器可以展示蒸炉的状态");
    this.add("create_aeronautics_potato_warfare.ponder.potato_turret_basics.header", "土豆炮塔");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_basics.text_1", "土豆炮塔需要旋转动力才能工作");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_basics.text_2", "用安山漏斗和传送带把炮弹送进炮塔");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_basics.text_3",
        "通入红石信号后，炮塔会自动连续开火");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_basics.text_4",
        "只要还有弹药和动力，它就会持续发射");
    this.add("create_aeronautics_potato_warfare.ponder.potato_turret_manual_aiming.header", "手动瞄准");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_manual_aiming.text_1",
        "空手右键炮塔底座，即可开始手动控制");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_manual_aiming.text_2",
        "炮塔会跟随你的视线方向瞄准");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_manual_aiming.text_3",
        "再次右键即可停止控制");
    this.add("create_aeronautics_potato_warfare.ponder.potato_turret_seat_binding.header", "坐垫绑定");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_seat_binding.text_1",
        "拿着土豆炮塔右键坐垫，即可把炮塔绑定到坐垫");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_seat_binding.text_2",
        "绑定后的炮塔会记住这个坐垫");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_seat_binding.text_3",
        "多个炮塔可以绑定同一个坐垫");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_seat_binding.text_4",
        "当玩家坐上坐垫时，炮塔会自动跟随玩家视线瞄准");
    this.add(
        "create_aeronautics_potato_warfare.ponder.potato_turret_seat_binding.text_5",
        "所有绑定这个坐垫的炮塔会一起转动");
    this.add(
        "item.create_aeronautics_potato_warfare.boosted_carrot.tooltip.summary",
        "被加农炮发射时，_锁定目标并追踪_");
    this.add("item.create_aeronautics_potato_warfare.ember_potato.tooltip.summary", "_让敌人好吃到爆！_");
    this.add("item.create_aeronautics_potato_warfare.hot_roll", "烫烫卷");
    this.add(
        "item.create_aeronautics_potato_warfare.hot_roll.tooltip.summary", "被加农炮发射时，_命中爆炸且点燃周围方块_");
    this.add(
        "item.create_aeronautics_potato_warfare.solid_gold_carrot.tooltip.summary",
        "被加农炮发射时，_高速飞行且不受重力与阻力影响_");
    this.add("block.create_aeronautics_potato_warfare.potato_turret", "土豆炮塔");
    this.add("message.create_aeronautics_potato_warfare.turret.too_far_away", "距离过远！");
    this.add("message.create_aeronautics_potato_warfare.turret.controlling", "正在控制：%1$s");
    this.add("message.create_aeronautics_potato_warfare.turret.stopped_controlling", "停止控制：%1$s");
    this.add(
        "tooltip.create_aeronautics_potato_warfare.turret.aim_bound", "已绑定方向源：%1$s, %2$s, %3$s");
    this.add("tooltip.create_aeronautics_potato_warfare.turret.aim_unbind", "对空气右键可解除绑定");
    this.add(
        "message.create_aeronautics_potato_warfare.turret.aim_bound", "已绑定方向源：%1$s, %2$s, %3$s");
    this.add("message.create_aeronautics_potato_warfare.turret.aim_unbound", "已解除方向源绑定");
    this.add("create_aeronautics_potato_warfare.turret.limit.max_elevation", "最大仰角");
    this.add("create_aeronautics_potato_warfare.turret.limit.max_depression", "最大俯角");
    this.add("create_aeronautics_potato_warfare.turret.limit.max_left_yaw", "最大左偏航");
    this.add("create_aeronautics_potato_warfare.turret.limit.max_right_yaw", "最大右偏航");
    this.add("block.create_aeronautics_potato_warfare.spyglass_scope", "瞄准镜");
    this.add("message.create_aeronautics_potato_warfare.scope.too_far_away", "距离过远！");
    this.add("message.create_aeronautics_potato_warfare.scope.controlling", "正在使用：%1$s");
    this.add("message.create_aeronautics_potato_warfare.scope.stopped_controlling", "已离开：%1$s");
    this.add(
        "tooltip.create_aeronautics_potato_warfare.scope.seat_bound", "已绑定坐垫：%1$s, %2$s, %3$s");
    this.add("tooltip.create_aeronautics_potato_warfare.scope.seat_unbind", "对空气右键可解除绑定");
    this.add(
        "message.create_aeronautics_potato_warfare.scope.seat_bound", "已绑定坐垫：%1$s, %2$s, %3$s");
    this.add("message.create_aeronautics_potato_warfare.scope.seat_unbound", "已解除坐垫绑定");
    this.add("create_aeronautics_potato_warfare.ponder.spyglass_scope_basics.header", "瞄准镜");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_basics.text_1", "空手右键瞄准镜，进入瞄准镜视角");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_basics.text_2", "移动视角即可自由转动瞄准镜");
    this.add("create_aeronautics_potato_warfare.ponder.spyglass_scope_basics.text_3", "按潜行键退出瞄准镜");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_turret_binding.header", "绑定土豆炮塔");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_turret_binding.text_1",
        "拿着土豆炮塔右键瞄准镜，即可将炮塔绑定");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_turret_binding.text_2",
        "绑定后的炮塔会跟随瞄准镜当前方向瞄准");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_redstone_control.header", "红石控制");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_redstone_control.text_1",
        "将瞄准镜绑定到坐垫，即可通过红石控制");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_redstone_control.text_2",
        "红石信号从低变高时，坐垫上的玩家会进入瞄准镜视角");
    this.add(
        "create_aeronautics_potato_warfare.ponder.spyglass_scope_redstone_control.text_3",
        "若玩家已经使用该瞄准镜，下一次红石上升沿会让玩家退出");
  }
}
