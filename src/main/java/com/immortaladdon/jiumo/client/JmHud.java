package com.immortaladdon.jiumo.client;

import com.immortaladdon.jiumo.JmBalance;
import com.immortaladdon.jiumo.JmNetwork;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tearhpi.uikit.render.UiPaint;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 左下角「醉酒度」HUD：醉酒条、软上限标记、烛火与吐魂/超醉/心碎状态。 */
@Mod.EventBusSubscriber(modid = "jiumo", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class JmHud {

    private static final int PANEL_W = 140;
    private static final int PANEL_H = 34;
    private static final int MARGIN_X = 6;
    private static final int MARGIN_BOTTOM = 72;

    private static final int WINE = 0xFFC0392B;
    private static final int ROSE = 0xFFE0486E;
    private static final int GOLD = 0xFFE8B84B;
    private static final int DEEP = 0xE00F0810;
    private static final int TEXT = 0xFFF5E9EC;
    private static final int TRACK = 0xFF2A1620;

    private static final ResourceLocation[] CARD_ICONS = {
            new ResourceLocation("jiumo", "textures/gui/cards16/inspect.png"),
            new ResourceLocation("jiumo", "textures/gui/cards16/blessing.png"),
            new ResourceLocation("jiumo", "textures/gui/cards16/clock.png"),
            new ResourceLocation("jiumo", "textures/gui/cards16/cupbreak.png"),
            new ResourceLocation("jiumo", "textures/gui/cards16/kiss.png"),
            new ResourceLocation("jiumo", "textures/gui/cards16/icepick.png")
    };

    private JmHud() {
    }

    @SubscribeEvent
    public static void onRender(RenderGuiOverlayEvent.Post event) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc == null || mc.f_91074_ == null || mc.f_91080_ != null || mc.f_91066_.f_92063_) {
            return;
        }
        if (!JmNetwork.active()) {
            return;
        }
        GuiGraphics g = event.getGuiGraphics();
        Font font = mc.f_91062_;
        int screenH = event.getWindow().m_85446_();
        int x = MARGIN_X;
        int y = screenH - MARGIN_BOTTOM;

        int value = JmNetwork.drunk();
        int max = JmNetwork.max();
        float ratio = Math.max(0.0f, Math.min(1.0f, (float) value / (float) max));
        boolean vomiting = JmNetwork.vomit() > 0;
        int accent = vomiting ? WINE : (JmNetwork.superTicks() > 0 ? 0xFFFF6B1A : GOLD);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            UiPaint.fill(g, x, y, PANEL_W, PANEL_H, 6.0f, DEEP);
            UiPaint.stroke(g, x + 0.5f, y + 0.5f, PANEL_W - 1.0f, PANEL_H - 1.0f, 6.0f, 1.0f, 0x55C0392B);
            UiPaint.fill(g, x + 1, y + 8, 1.5f, PANEL_H - 16, 0.75f, accent);

            UiPaint.flush(g);
            g.m_280056_(font, "醉酒", x + 8, y + 3, TEXT, false);
            String count = value + "/" + max;
            int countW = font.m_92895_(count);
            g.m_280056_(font, count, x + PANEL_W - 8 - countW, y + 3, accent, false);

            int barX = x + 8;
            int barY = y + 15;
            int barW = PANEL_W - 16;
            UiPaint.fill(g, barX, barY, barW, 5.0f, 2.0f, TRACK);
            float filled = barW * ratio;
            if (filled > 0.6f) {
                UiPaint.gradientH(g, barX, barY, filled, 5.0f, 2.0f, 0xFF8C1C3A, accent);
            }
            // 与卡牌分段同步的刻度：25 / 50 / 亲吻门槛（升级 60，否则 75）
            int[] segments = JmNetwork.upgraded()
                    ? new int[]{JmBalance.INSPECT_REQ, JmBalance.CLOCK_REQ, JmBalance.KISS_REQ_UPGRADED}
                    : new int[]{JmBalance.INSPECT_REQ, JmBalance.CLOCK_REQ, JmBalance.KISS_REQ};
            for (int seg : segments) {
                if (seg <= 0 || seg >= max) {
                    continue;
                }
                int tickX = barX + Math.round(barW * (float) seg / (float) max);
                UiPaint.fill(g, tickX, barY - 1, 1.0f, 7.0f, 0.0f, 0x99FFFFFF);
            }

            String state = buildState();
            UiPaint.flush(g);
            g.m_280056_(font, state, x + 8, y + 24, vomiting ? 0xFFFF8080 : ROSE, false);
            String candles = "烛 " + JmNetwork.candles();
            int candleW = font.m_92895_(candles);
            g.m_280056_(font, candles, x + PANEL_W - 8 - candleW, y + 24, GOLD, false);
        } finally {
            UiPaint.flush(g);
            RenderSystem.disableBlend();
        }

        drawCards(g, x, y - 34);
    }

    /** 按醉酒度分段排列的六张酒诡卡：分段标签、可用高亮、冷却压暗、图标下方按键帽。 */
    private static void drawCards(GuiGraphics g, int panelX, int rowY) {
        // ORDER 索引：5=冰锥(0) 0=查验(25) 1=祝福(25) 2=钟(50) 3=破杯(50) 4=亲吻(75/60)
        final int[] orderIndex = {5, 0, 1, 2, 3, 4};
        final int[] offsets = {0, 24, 42, 66, 84, 110};
        final int[] dividers = {21, 63, 105};
        int drunk = JmNetwork.drunk();
        int[] req = cardRequirements();
        Font font = Minecraft.m_91087_().f_91062_;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            // 分段标签（正常字号，避免看不清）
            for (int s = 0; s < dividers.length + 1; s++) {
                int first = s == 0 ? 0 : (s == 1 ? 1 : (s == 2 ? 3 : 5));
                String label = s == 3
                        ? (JmNetwork.upgraded() ? "60" : "75")
                        : String.valueOf(s == 0 ? 0 : (s == 1 ? 25 : 50));
                UiPaint.flush(g);
                g.m_280056_(font, label, panelX + offsets[first], rowY - 10, 0xFFB9AEB4, false);
            }
            // 分段分隔线
            for (int dx : dividers) {
                UiPaint.fill(g, panelX + dx, rowY - 2, 1.0f, 18, 0.0f, 0x553A2A32);
            }
            // 图标
            for (int i = 0; i < orderIndex.length; i++) {
                int order = orderIndex[i];
                int cx = panelX + offsets[i];
                boolean unlocked = drunk >= req[order];
                boolean cooling = JmNetwork.cooldown(order) > 0;
                boolean ready = unlocked && !cooling;
                g.m_280163_(CARD_ICONS[order], cx, rowY, 0.0f, 0.0f, 16, 16, 16, 16);
                if (!unlocked) {
                    UiPaint.fill(g, cx, rowY, 16, 16, 2.0f, 0x99000000);
                } else if (cooling) {
                    UiPaint.fill(g, cx, rowY, 16, 16, 2.0f, 0xAA05050A);
                }
                if (ready) {
                    UiPaint.stroke(g, cx - 1, rowY - 1, 18, 18, 3.0f, 1.0f, 0xFFFFD24A);
                }
                // 冷却秒数（0.7 倍字号）
                if (cooling) {
                    String seconds = String.valueOf((JmNetwork.cooldown(order) + 19) / 20);
                    drawScaledText(g, font, seconds, cx + 8, rowY + 7, 0xFFFFE9A8, 0.7f);
                }
                // 图标下方按键帽：黑底白描边、正常字号
                String key = JmKeys.CARDS[order] == null ? "?" : JmKeys.CARDS[order].m_90863_().getString();
                drawKeyCap(g, font, key, cx, rowY + 17, ready);
            }
        } finally {
            UiPaint.flush(g);
            RenderSystem.disableBlend();
        }
    }

    private static int[] cardRequirements() {
        boolean upgraded = JmNetwork.upgraded();
        return new int[]{JmBalance.INSPECT_REQ, JmBalance.BLESS_REQ, JmBalance.CLOCK_REQ,
                JmBalance.CUPBREAK_REQ, upgraded ? JmBalance.KISS_REQ_UPGRADED : JmBalance.KISS_REQ,
                JmBalance.ICE_REQ};
    }

    private static void drawScaledText(GuiGraphics g, Font font, String text, int centerX, int y,
                                       int color, float scale) {
        UiPaint.flush(g);
        int width = font.m_92895_(text);
        var pose = g.m_280168_();
        pose.m_85836_();
        pose.m_85841_(scale, scale, 1.0f);
        g.m_280056_(font, text, (int) ((centerX / scale) - width / 2.0f), (int) (y / scale), color, false);
        pose.m_85849_();
    }

    /** 图标下方的按键帽：黑底、白描边、白色按键字，长按键自动缩小到 16px 内。 */
    private static void drawKeyCap(GuiGraphics g, Font font, String text, int iconX, int topY, boolean ready) {
        String label = text == null || text.isEmpty() ? "?" : text;
        int textW = font.m_92895_(label);
        float scale = Math.min(1.0f, 14.0f / Math.max(1, textW));
        int inner = Math.max(6, Math.round(textW * scale));
        int w = Math.min(16, inner + 4);
        int h = 10;
        int x = iconX + (16 - w) / 2;
        UiPaint.flush(g);
        UiPaint.fill(g, x, topY, w, h, 1.5f, 0xF2000000);
        UiPaint.stroke(g, x + 0.5f, topY + 0.5f, w - 1.0f, h - 1.0f, 1.5f, 1.0f,
                ready ? 0xFFFFFFFF : 0xFF8E878B);
        var pose = g.m_280168_();
        pose.m_85836_();
        pose.m_85841_(scale, scale, 1.0f);
        int tx = (int) ((x + (w - inner) / 2.0f) / scale);
        int ty = (int) ((topY + 1) / scale);
        g.m_280056_(font, label, tx, ty, ready ? 0xFFFFFFFF : 0xFFCFC7CB, false);
        pose.m_85849_();
    }

    private static String buildState() {
        StringBuilder sb = new StringBuilder();
        if (JmNetwork.vomit() > 0) {
            sb.append("吐魂 ").append(String.format("%.1f", JmNetwork.vomit() / 20.0)).append("s");
        }
        if (JmNetwork.superTicks() > 0) {
            if (sb.length() > 0) {
                sb.append("  ");
            }
            sb.append("超醉");
        }
        if (JmNetwork.embraceTicks() > 0) {
            if (sb.length() > 0) {
                sb.append("  ");
            }
            sb.append("她的怀抱");
        }
        if (JmNetwork.heartbreak()) {
            if (sb.length() > 0) {
                sb.append("  ");
            }
            sb.append("心碎");
        }
        if (JmNetwork.beloved()) {
            if (sb.length() > 0) {
                sb.append("  ");
            }
            sb.append("挚爱");
        }
        return sb.length() == 0 ? "清醒" : sb.toString();
    }
}
