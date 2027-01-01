package com.vexora;

import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class Modules {
    public static boolean triggerBot, anchorTap, killAura, elytraTarget;
    public static boolean fullBright, autoSprint, targetHud, arrayList = true;
    public static boolean premium = false, orbit = false;
    public static double range = 3.0;

    private static BlockPos anchor;
    private static int anchorStep, anchorWait;
    private static LivingEntity target;
    private static boolean hadBright;

    static void anchorPlaced(BlockPos pos) {
        if (!anchorTap) return;
        anchor = pos;
        anchorStep = 0;
        anchorWait = 2;
    }

    static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        var p = mc.player;

        if (premium && fullBright) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false));
            hadBright = true;
        } else if (hadBright) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            hadBright = false;
        }
        if (autoSprint && mc.options.forwardKey.isPressed()) p.setSprinting(true);

        target = null;
        // Savas modulleri sadece tek oyunculu / kendi actigin LAN dunyasinda calisir.
        if (!mc.isIntegratedServerRunning() || mc.currentScreen != null) return;

        if (anchorTap) anchor(mc);

        if (triggerBot && mc.crosshairTarget instanceof EntityHitResult hit && valid(mc, hit.getEntity())) {
            attack(mc, hit.getEntity());
        }

        boolean flying = elytraTarget && p.isGliding();
        if (!killAura && !flying) return;

        double search = flying ? 20 : (orbit ? 6 : range);
        double best = search * search;
        for (Entity e : mc.world.getEntities()) {
            if (valid(mc, e) && p.squaredDistanceTo(e) < best) {
                best = p.squaredDistanceTo(e);
                target = (LivingEntity) e;
            }
        }
        if (target == null) return;

        look(mc, target);
        if (flying) circle(mc, 2.5, 0.8, true);
        else if (orbit) circle(mc, 2.5, 0.28, false);
        if (p.distanceTo(target) <= (flying ? 3.5 : range)) attack(mc, target);
    }

    private static boolean valid(MinecraftClient mc, Entity e) {
        return e != mc.player && e instanceof LivingEntity l && l.isAlive() && !(e instanceof ArmorStandEntity);
    }

    private static void attack(MinecraftClient mc, Entity e) {
        if (mc.player.getAttackCooldownProgress(0.5f) < 0.93f) return;
        mc.interactionManager.attackEntity(mc.player, e);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private static void look(MinecraftClient mc, LivingEntity t) {
        Vec3d d = t.getEyePos().subtract(mc.player.getEyePos());
        double flat = Math.sqrt(d.x * d.x + d.z * d.z);
        mc.player.setYaw((float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90f);
        mc.player.setPitch((float) -Math.toDegrees(Math.atan2(d.y, flat)));
    }

    // Hedefin etrafinda donme
    private static void circle(MinecraftClient mc, double radius, double speed, boolean vertical) {
        var p = mc.player;
        double a = Math.atan2(p.getZ() - target.getZ(), p.getX() - target.getX()) + speed / radius;
        double dx = target.getX() + Math.cos(a) * radius - p.getX();
        double dz = target.getZ() + Math.sin(a) * radius - p.getZ();
        double len = Math.max(Math.sqrt(dx * dx + dz * dz), 0.001);
        double s = Math.min(len, speed);
        double vy = vertical ? Math.max(-0.5, Math.min(0.5, (target.getY() + 1 - p.getY()) * 0.3)) : p.getVelocity().y;
        p.setVelocity(dx / len * s, vy, dz / len * s);
    }

    private static void anchor(MinecraftClient mc) {
        if (anchor == null || --anchorWait > 0) return;
        if (!mc.world.getBlockState(anchor).isOf(Blocks.RESPAWN_ANCHOR)) { anchor = null; return; }
        var inv = mc.player.getInventory();
        int slot = -1;
        for (int i = 0; i < 9; i++) {
            boolean glow = inv.getStack(i).isOf(Items.GLOWSTONE);
            if (anchorStep == 0 ? glow : !glow) { slot = i; break; }
        }
        if (slot < 0) { anchor = null; return; }
        inv.setSelectedSlot(slot);
        var hit = new BlockHitResult(Vec3d.ofCenter(anchor), Direction.UP, anchor, false);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
        if (++anchorStep > 1) anchor = null;
        anchorWait = 2;
    }

    static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Ui.title(ctx, "VexoraClient", ctx.getScaledWindowWidth() / 2, 4, 1.5f, Ui.PURPLE);
        if (arrayList) {
            String[] names = {"TriggerBot", "AnchorTap", "KillAura", "ElytraTarget", "FullBright", "AutoSprint"};
            boolean[] on = {triggerBot, anchorTap, killAura, elytraTarget, fullBright && premium, autoSprint};
            int y = 4;
            for (int i = 0; i < names.length; i++) {
                if (!on[i]) continue;
                ctx.drawTextWithShadow(mc.textRenderer, names[i], 4, y, Ui.PURPLE);
                y += 10;
            }
        }
        if (premium && targetHud && target != null) {
            int x = ctx.getScaledWindowWidth() / 2 + 20, y = ctx.getScaledWindowHeight() / 2 + 20;
            ctx.fill(x, y, x + 110, y + 28, 0xA0000000);
            ctx.drawTextWithShadow(mc.textRenderer, target.getName(), x + 5, y + 5, 0xFFFFFFFF);
            ctx.drawTextWithShadow(mc.textRenderer, "Can: " + (int) target.getHealth(), x + 5, y + 16, 0xFFFF5555);
        }
    }
}
