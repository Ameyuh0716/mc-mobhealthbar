package com.ameyuh.mobhealthbar;

import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 客户端指令：/sethbar show | /sethbar hide
 *
 * 注册在 Forge 的 ClientCommandHandler 上，所以单人、服务器都能用，
 * 而且指令在客户端就被吃掉，不会发到服务器（服务器看不到也不会报 Unknown command）。
 * 开关状态会写进 config/mobhealthbar.cfg，重启客户端后依然保持。
 */
public class CommandSethbar extends CommandBase {

    @Override
    public String getName() {
        return "sethbar";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/sethbar <show|hide>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        // 客户端指令，服务器这边是 null，永远放行
        return true;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length < 1) {
            reply(TextFormatting.RED + "用法：/sethbar show  显示血量条   /sethbar hide  隐藏血量条");
            return;
        }

        String arg = args[0].toLowerCase(Locale.ROOT);
        if ("show".equals(arg) || "on".equals(arg) || "true".equals(arg)) {
            HealthBarConfig.setEnabled(true);
            reply(TextFormatting.GREEN + "怪物血量条：已永久显示");
        } else if ("hide".equals(arg) || "off".equals(arg) || "false".equals(arg)) {
            HealthBarConfig.setEnabled(false);
            reply(TextFormatting.YELLOW + "怪物血量条：已永久隐藏");
        } else {
            reply(TextFormatting.RED + "参数只能是 show 或 hide");
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender,
                                          String[] args, BlockPos targetPos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "show", "hide");
        }
        return Collections.emptyList();
    }

    @Override
    public boolean isUsernameIndex(String[] args, int index) {
        return false;
    }

    /** 直接打到聊天栏，客户端指令不会经过服务器 */
    private static void reply(String text) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.ingameGUI != null) {
            mc.ingameGUI.getChatGUI().printChatMessage(new TextComponentString(text));
        }
    }
}
