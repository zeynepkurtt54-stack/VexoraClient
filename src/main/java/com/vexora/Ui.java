package com.vexora;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class Ui {
    public static final int PURPLE = 0xFFB066FF;

    static void title(DrawContext ctx, String text, int x, int y, float scale, int color) {
        var m = ctx.getMatrices();
        m.pushMatrix();
        m.translate(x, y);
        m.scale(scale, scale);
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, text, 0, 0, color);
        m.popMatrix();
    }

    static void button(DrawContext ctx, String text, int x, int y, int w, int mx, int my, boolean on) {
        int bg = on ? 0xD07B2FD6 : inside(mx, my, x, y, w, 18) ? 0xD0443355 : 0xC0202028;
        ctx.fill(x, y, x + w, y + 18, bg);
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, text, x + w / 2, y + 5, 0xFFFFFFFF);
    }

    static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // Imlecte dusuk opaklikta Noel Baba sapkasi
    static void santaHat(DrawContext ctx, int x, int y) {
        for (int i = 0; i < 9; i++) ctx.fill(x + 4 + i, y - 12 + i, x + 6 + i * 2, y - 11 + i, 0x70E02020);
        ctx.fill(x + 2, y - 3, x + 24, y + 1, 0x70FFFFFF);
        ctx.fill(x + 1, y - 14, x + 6, y - 10, 0x70FFFFFF);
    }
}
