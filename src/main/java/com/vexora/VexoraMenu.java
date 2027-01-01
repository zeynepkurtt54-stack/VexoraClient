package com.vexora;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

public class VexoraMenu extends Screen {
    private static final String[] ITEMS = {"Play", "Multiplayer", "Ayarlar", "Cikis"};

    public VexoraMenu() { super(Text.literal("VexoraCl")); }

    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public void renderBackground(DrawContext c, int x, int y, float d) {}

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xFF1A0830, 0xFF05010A);
        Ui.title(ctx, "VexoraCl", width / 2, height / 4 - 20, 5f, Ui.PURPLE);
        for (int i = 0; i < ITEMS.length; i++) {
            Ui.button(ctx, ITEMS[i], width / 2 - 100, height / 4 + 40 + i * 24, 200, mx, my, false);
        }
        Ui.santaHat(ctx, mx, my);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (int i = 0; i < ITEMS.length; i++) {
            if (!Ui.inside(click.x(), click.y(), width / 2 - 100, height / 4 + 40 + i * 24, 200, 18)) continue;
            switch (i) {
                case 0 -> client.setScreen(new SelectWorldScreen(this));
                case 1 -> client.setScreen(new MultiplayerScreen(this));
                case 2 -> client.setScreen(new OptionsScreen(this, client.options));
                default -> client.scheduleStop();
            }
        }
        return true;
    }
}
