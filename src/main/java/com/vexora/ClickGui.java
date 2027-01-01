package com.vexora;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ClickGui extends Screen {
    private boolean settings;

    public ClickGui() { super(Text.literal("VexoraClient")); }

    @Override public boolean shouldPause() { return false; }
    @Override public void renderBackground(DrawContext c, int x, int y, float d) {}

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x90000000);
        int l = width / 2 - 165, r = width / 2 + 55;
        Ui.title(ctx, "VexorACl", width / 2, height / 2 - 12, 4f, 0x50B066FF);
        Ui.title(ctx, "VexoraClient", width / 2, 12, 2f, Ui.PURPLE);
        ctx.drawTextWithShadow(textRenderer, "Ho hO!", width - 45, 8, 0xFFFF5555);

        ctx.drawTextWithShadow(textRenderer, "COMBAT", l, 45, Ui.PURPLE);
        Ui.button(ctx, "TriggerBot", l, 58, 110, mx, my, Modules.triggerBot);
        Ui.button(ctx, "AnchorTap", l, 80, 110, mx, my, Modules.anchorTap);
        Ui.button(ctx, "KillAura", l, 102, 110, mx, my, Modules.killAura);
        Ui.button(ctx, "ElytraTarget", l, 124, 110, mx, my, Modules.elytraTarget);
        if (settings) {
            Ui.button(ctx, "Mod: " + (Modules.orbit ? "Etrafinda don" : "Normal"), l, 150, 110, mx, my, false);
            Ui.button(ctx, "Mesafe: " + Modules.range, l, 172, 110, mx, my, false);
        }

        ctx.drawTextWithShadow(textRenderer, "VISUALS", r, 45, Ui.PURPLE);
        if (!Modules.premium) {
            ctx.drawTextWithShadow(textRenderer, "Kilitli - Ho hO! tikla", r, 62, 0xFFAAAAAA);
        } else {
            Ui.button(ctx, "FullBright", r, 58, 110, mx, my, Modules.fullBright);
            Ui.button(ctx, "TargetHUD", r, 80, 110, mx, my, Modules.targetHud);
            Ui.button(ctx, "ArrayList", r, 102, 110, mx, my, Modules.arrayList);
            Ui.button(ctx, "AutoSprint", r, 124, 110, mx, my, Modules.autoSprint);
        }
        Ui.santaHat(ctx, mx, my);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double x = click.x(), y = click.y();
        int l = width / 2 - 165, r = width / 2 + 55;
        if (Ui.inside(x, y, width - 48, 4, 44, 16)) Modules.premium = true;

        if (Ui.inside(x, y, l, 58, 110, 18)) Modules.triggerBot = !Modules.triggerBot;
        if (Ui.inside(x, y, l, 80, 110, 18)) Modules.anchorTap = !Modules.anchorTap;
        if (Ui.inside(x, y, l, 102, 110, 18)) {
            if (click.button() == 1) settings = !settings;
            else Modules.killAura = !Modules.killAura;
        }
        if (Ui.inside(x, y, l, 124, 110, 18)) Modules.elytraTarget = !Modules.elytraTarget;
        if (settings && Ui.inside(x, y, l, 150, 110, 18)) Modules.orbit = !Modules.orbit;
        if (settings && Ui.inside(x, y, l, 172, 110, 18)) Modules.range = Modules.range >= 4.5 ? 3.0 : Modules.range + 0.5;

        if (Modules.premium) {
            if (Ui.inside(x, y, r, 58, 110, 18)) Modules.fullBright = !Modules.fullBright;
            if (Ui.inside(x, y, r, 80, 110, 18)) Modules.targetHud = !Modules.targetHud;
            if (Ui.inside(x, y, r, 102, 110, 18)) Modules.arrayList = !Modules.arrayList;
            if (Ui.inside(x, y, r, 124, 110, 18)) Modules.autoSprint = !Modules.autoSprint;
        }
        return true;
    }
}
