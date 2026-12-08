package com.ameyuh.mobhealthbar;

import com.ameyuh.mobhealthbar.proxy.CommonProxy;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/**
 * Mob Health Bar —— 纯客户端 Mod。
 * 在屏幕正上方用原版 Boss 血条（同凋零血条）的样式，显示附近怪物的血量。
 */
@Mod(modid = MobHealthBar.MODID, name = MobHealthBar.NAME, version = MobHealthBar.VERSION,
        acceptedMinecraftVersions = "[1.12.2]", clientSideOnly = true)
public class MobHealthBar {
    public static final String MODID = "mobhealthbar";
    public static final String NAME = "Mob Health Bar";
    public static final String VERSION = "1.1.0";

    @Mod.Instance(MODID)
    public static MobHealthBar instance;

    @SidedProxy(clientSide = "com.ameyuh.mobhealthbar.proxy.ClientProxy",
                serverSide = "com.ameyuh.mobhealthbar.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        HealthBarConfig.init(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init();
    }
}
