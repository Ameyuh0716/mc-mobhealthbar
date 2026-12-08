package com.ameyuh.mobhealthbar.proxy;

import com.ameyuh.mobhealthbar.CommandSethbar;
import com.ameyuh.mobhealthbar.HealthBarOverlay;
import com.ameyuh.mobhealthbar.KeyBinds;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;

public class ClientProxy extends CommonProxy {
    @Override
    public void init() {
        KeyBinds.register();
        MinecraftForge.EVENT_BUS.register(new KeyBinds());
        MinecraftForge.EVENT_BUS.register(new HealthBarOverlay());
        // 客户端指令：单人 / 服务器都能用，指令在客户端执行，不会发到服务器
        ClientCommandHandler.instance.registerCommand(new CommandSethbar());
    }
}
