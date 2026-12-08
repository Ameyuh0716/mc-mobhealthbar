package com.ameyuh.mobhealthbar;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 扫描附近生物，在屏幕正上方用原版 Boss 血条贴图画血条。
 *
 * 贴图是原版的 textures/gui/bars.png：每种颜色占 10 像素高，
 * 上面 5 像素是空槽、下面 5 像素是填充，整条 182x5，和凋零/Ender Dragon 的
 * 血条完全同一套资源，只是这里选了红色那一行。
 */
public class HealthBarOverlay extends Gui {

    private static final ResourceLocation BARS = new ResourceLocation("textures/gui/bars.png");
    private static final int BAR_WIDTH = 182;
    private static final int BAR_HEIGHT = 5;
    private static final int LINE_HEIGHT = 20;
    /** 血量低于这个比例时数字变红 */
    private static final float LOW_HP = 0.3F;

    /** 每个被追踪生物的状态：上次血量 + 本次伤害 */
    private static final class Track {
        float lastHealth;
        float damage;
        int damageTicks;
    }

    private final List<EntityLivingBase> targets = new ArrayList<EntityLivingBase>();
    /** 实体 id -> 当前显示的血条比例（平滑过渡用） */
    private final Map<Integer, Float> shownPercent = new HashMap<Integer, Float>();
    /** 实体 id -> 血量 / 伤害追踪 */
    private final Map<Integer, Track> tracks = new HashMap<Integer, Track>();

    /* ------------------------------------------------------------------ 扫描 */

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        tick();
    }

    /**
     * 每 tick 更新一次：重扫目标、记录掉血。
     * 客户端拿不到服务器下发的伤害包，只能用「上一次血量 - 这一次血量」算出这刀打了多少。
     */
    private void tick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (!HealthBarConfig.enabled || mc.player == null || mc.world == null) {
            targets.clear();
            tracks.clear();
            return;
        }

        final EntityPlayer player = mc.player;
        double r = HealthBarConfig.radius;
        AxisAlignedBB box = new AxisAlignedBB(
                player.posX - r, player.posY - r, player.posZ - r,
                player.posX + r, player.posY + r, player.posZ + r);

        targets.clear();
        List<EntityLivingBase> found = mc.world.getEntitiesWithinAABB(EntityLivingBase.class, box);
        for (EntityLivingBase e : found) {
            if (isCandidate(e, player, r)) {
                targets.add(e);
            }
        }
        targets.sort(new Comparator<EntityLivingBase>() {
            @Override
            public int compare(EntityLivingBase a, EntityLivingBase b) {
                return Float.compare(player.getDistance(a), player.getDistance(b));
            }
        });

        int max = HealthBarConfig.maxBars;
        while (targets.size() > max) {
            targets.remove(targets.size() - 1);
        }

        updateTracks();
    }

    private void updateTracks() {
        for (EntityLivingBase e : targets) {
            int id = e.getEntityId();
            float hp = e.getHealth();
            Track t = tracks.get(id);
            if (t == null) {
                t = new Track();
                t.lastHealth = hp;
                tracks.put(id, t);
                continue;
            }
            if (hp < t.lastHealth - 0.01F) {
                t.damage = t.lastHealth - hp;
                t.damageTicks = HealthBarConfig.damageShowTicks;
            } else if (hp > t.lastHealth + 0.01F) {
                // 回血时清掉旧伤害，避免挂着误导人的数字
                t.damage = 0.0F;
                t.damageTicks = 0;
            }
            t.lastHealth = hp;
            if (t.damageTicks > 0) {
                t.damageTicks--;
            }
        }

        // 只保留当前还在列表里的生物：目标离开半径 / 死亡后重新进来时，
        // 不会把「上次血量」的差值误算成一次大伤害
        if (tracks.size() > targets.size()) {
            Iterator<Map.Entry<Integer, Track>> it = tracks.entrySet().iterator();
            while (it.hasNext()) {
                if (!containsId(it.next().getKey())) {
                    it.remove();
                }
            }
        }
        if (shownPercent.size() > targets.size() + 4) {
            Iterator<Integer> it = shownPercent.keySet().iterator();
            while (it.hasNext()) {
                if (!containsId(it.next())) {
                    it.remove();
                }
            }
        }
    }

    private boolean containsId(int id) {
        for (EntityLivingBase e : targets) {
            if (e.getEntityId() == id) {
                return true;
            }
        }
        return false;
    }

    private static boolean isCandidate(EntityLivingBase e, EntityPlayer player, double r) {
        if (e == player || e.isDead || !e.isEntityAlive()) {
            return false;
        }
        if (e instanceof EntityPlayer || e instanceof EntityArmorStand) {
            return false;
        }
        if (e.getMaxHealth() <= 0.0F || e.isInvisible()) {
            return false;
        }
        if (HealthBarConfig.hostileOnly && !(e instanceof IMob)) {
            return false;
        }
        return player.getDistance(e) <= r;
    }

    /* ------------------------------------------------------------------ 渲染 */

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        if (!HealthBarConfig.enabled) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) {
            return;
        }
        if (mc.gameSettings.hideGUI || mc.currentScreen != null) {
            return;
        }
        if (targets.isEmpty()) {
            return;
        }

        ScaledResolution res = event.getResolution();
        int screenWidth = res.getScaledWidth();
        int x = (screenWidth - BAR_WIDTH) / 2;
        int y = HealthBarConfig.offsetY;

        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

        int drawn = 0;
        for (EntityLivingBase e : targets) {
            if (drawn >= HealthBarConfig.maxBars) {
                break;
            }
            if (!isCandidate(e, mc.player, HealthBarConfig.radius)) {
                continue;
            }

            float percent = clamp(e.getHealth() / e.getMaxHealth());
            float display = smoothPercent(e, percent);

            drawBar(mc, x, y, display);
            drawLabel(mc, e, screenWidth, y, percent);

            y += LINE_HEIGHT;
            drawn++;
        }

        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** 原版血条：先画 182x5 的空槽，再按比例覆盖填充部分 */
    private void drawBar(Minecraft mc, int x, int y, float percent) {
        mc.getTextureManager().bindTexture(BARS);
        int v = HealthBarConfig.colorRow;
        drawTexturedModalRect(x, y, 0, v, BAR_WIDTH, BAR_HEIGHT);

        int filled = Math.round(percent * BAR_WIDTH);
        if (filled > 0) {
            drawTexturedModalRect(x, y, 0, v + BAR_HEIGHT, filled, BAR_HEIGHT);
        }
    }

    /**
     * 血条上方的文字，整行居中：怪物名  当前 / 最大  (百分比)  -本次伤害
     */
    private void drawLabel(Minecraft mc, EntityLivingBase e, int screenWidth, int y, float percent) {
        FontRenderer fr = mc.fontRenderer;

        String name = e.getDisplayName().getUnformattedText();
        String hp = fmt(e.getHealth()) + " / " + fmt(e.getMaxHealth());
        if (HealthBarConfig.showDistance) {
            hp = hp + "  " + fmt1(mc.player.getDistance(e)) + "m";
        }
        String pct = HealthBarConfig.showPercent
                ? "(" + Math.round(percent * 100.0F) + "%)" : null;

        float damage = 0.0F;
        if (HealthBarConfig.showDamage) {
            Track t = tracks.get(e.getEntityId());
            if (t != null && t.damageTicks > 0) {
                damage = t.damage;
            }
        }
        String dmg = damage > 0.0F ? "-" + fmt(damage) : null;

        int gap = 8;
        int smallGap = 6;
        int nameWidth = fr.getStringWidth(name);
        int total = nameWidth + gap + fr.getStringWidth(hp);
        if (pct != null) {
            total += smallGap + fr.getStringWidth(pct);
        }
        if (dmg != null) {
            total += smallGap + fr.getStringWidth(dmg);
        }

        int textX = screenWidth / 2 - total / 2;
        int textY = y - 9;

        int hpColor = percent <= LOW_HP ? 0xFF5555 : 0xFFFFFF;
        fr.drawStringWithShadow(name, textX, textY, 0xFFFFFF);
        textX += nameWidth + gap;

        fr.drawStringWithShadow(hp, textX, textY, hpColor);
        textX += fr.getStringWidth(hp);

        if (pct != null) {
            textX += smallGap;
            fr.drawStringWithShadow(pct, textX, textY, 0xAAAAAA);
            textX += fr.getStringWidth(pct);
        }
        if (dmg != null) {
            textX += smallGap;
            fr.drawStringWithShadow(dmg, textX, textY, 0xFFFF55);
        }
    }

    /* ------------------------------------------------------------------ 平滑 */

    private float smoothPercent(EntityLivingBase e, float target) {
        int id = e.getEntityId();
        Float old = shownPercent.get(id);
        if (old == null || !HealthBarConfig.smooth) {
            shownPercent.put(id, target);
            return target;
        }
        float next = old + (target - old) * 0.35F;
        if (Math.abs(next - target) < 0.004F) {
            next = target;
        }
        shownPercent.put(id, next);
        return next;
    }

    /* ------------------------------------------------------------------ 小工具 */

    private static float clamp(float v) {
        if (v < 0.0F) {
            return 0.0F;
        }
        return v > 1.0F ? 1.0F : v;
    }

    /** 整数血量不带小数点，半颗心这种带一位小数 */
    private static String fmt(float v) {
        long rounded = Math.round(v);
        if (Math.abs(v - rounded) < 0.001F) {
            return Long.toString(rounded);
        }
        return String.format(Locale.ROOT, "%.1f", v);
    }

    private static String fmt1(float v) {
        return String.format(Locale.ROOT, "%.1f", v);
    }
}
