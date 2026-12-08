package com.ameyuh.mobhealthbar;

import net.minecraft.world.BossInfo;
import net.minecraftforge.common.config.Configuration;

import java.io.File;

/**
 * 配置读写：config/mobhealthbar.cfg。
 */
public class HealthBarConfig {
    private static Configuration config;
    private static final String CAT = "general";

    /** 是否显示血量条（游戏内按 V 也可以切换） */
    public static boolean enabled = true;
    /** 扫描半径（格） */
    public static double radius = 16.0D;
    /** 屏幕上方最多同时显示几条 */
    public static int maxBars = 3;
    /** 第一条距屏幕顶部的像素 */
    public static int offsetY = 12;
    /** 只显示敌对生物 */
    public static boolean hostileOnly = true;
    /** 血量后面附加距离 */
    public static boolean showDistance = false;
    /** 血量旁边显示百分比 */
    public static boolean showPercent = true;
    /** 血量旁边显示本次攻击伤害 */
    public static boolean showDamage = true;
    /** 伤害数字显示多少个 tick（20 tick = 1 秒） */
    public static int damageShowTicks = 60;
    /** 血条数值平滑过渡 */
    public static boolean smooth = true;
    /** 血条颜色（BossInfo.Color 的名字） */
    public static String barColor = "RED";
    /** 贴图里对应颜色的纵向偏移（每种颜色 10 像素：上面 5 像素空槽、下面 5 像素填充） */
    public static int colorRow = 20;

    public static void init(File file) {
        config = new Configuration(file);
        load();
    }

    public static void load() {
        if (config == null) {
            return;
        }
        config.load();
        config.setCategoryComment(CAT, "Mob Health Bar / 怪物血量条");

        enabled = config.getBoolean("enabled", CAT, enabled,
                "是否显示血量条（游戏内按 V 键也可以切换）");
        radius = config.getFloat("radius", CAT, (float) radius, 1.0F, 64.0F,
                "显示多少格范围内的怪物（格）");
        maxBars = config.getInt("maxBars", CAT, maxBars, 1, 10,
                "屏幕正上方最多同时显示几条血量条（超出部分按距离取最近的）");
        offsetY = config.getInt("offsetY", CAT, offsetY, 0, 200,
                "第一条血量条距屏幕顶部的像素，被其他 HUD 挡住时可以调大");
        hostileOnly = config.getBoolean("hostileOnly", CAT, hostileOnly,
                "只显示敌对生物（true）；改成 false 则所有非玩家生物都显示");
        showDistance = config.getBoolean("showDistance", CAT, showDistance,
                "在血量后面附加与怪物的距离");
        showPercent = config.getBoolean("showPercent", CAT, showPercent,
                "在血量后面显示当前血量占总血量的百分比");
        showDamage = config.getBoolean("showDamage", CAT, showDamage,
                "显示怪物最近一次掉血的数值（客户端按血量差计算）");
        damageShowTicks = config.getInt("damageShowTicks", CAT, damageShowTicks, 10, 600,
                "伤害数字显示多少 tick（20 tick = 1 秒）");
        smooth = config.getBoolean("smooth", CAT, smooth,
                "血条数值平滑过渡（关闭则立刻跳到真实血量）");
        barColor = config.getString("barColor", CAT, barColor,
                "血条颜色：RED / PINK / BLUE / GREEN / YELLOW / PURPLE / WHITE");
        colorRow = parseColor(barColor) * 10;

        if (config.hasChanged()) {
            config.save();
        }
    }

    /** 切换显示开关，并写回配置文件，重启后保持 */
    public static void setEnabled(boolean value) {
        enabled = value;
        if (config != null) {
            config.get(CAT, "enabled", true).set(value);
            config.save();
        }
    }

    private static int parseColor(String name) {
        if (name != null) {
            try {
                return BossInfo.Color.valueOf(name.trim().toUpperCase()).ordinal();
            } catch (IllegalArgumentException ignored) {
                // 写错了就退回红色
            }
        }
        return BossInfo.Color.RED.ordinal();
    }
}
