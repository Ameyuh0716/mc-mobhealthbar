package com.ameyuh.mobhealthbar;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

/**
 * 按键：V = 开 / 关血量条。
 */
public class KeyBinds {

    public static KeyBinding toggle;

    public static void register() {
        toggle = new KeyBinding("key.mobhealthbar.toggle", Keyboard.KEY_V,
                "key.categories.mobhealthbar");
        ClientRegistry.registerKeyBinding(toggle);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (toggle == null || !toggle.isPressed()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null) {
            return;
        }
        HealthBarConfig.setEnabled(!HealthBarConfig.enabled);
        String key = HealthBarConfig.enabled ? "mobhealthbar.toggle.on" : "mobhealthbar.toggle.off";
        mc.ingameGUI.setOverlayMessage(new TextComponentString(I18n.format(key)), false);
    }
}
