package com.vexora;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

public class VexoraClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.vexora.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("vexora", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.currentScreen instanceof TitleScreen) mc.setScreen(new VexoraMenu());
            while (menu.wasPressed()) mc.setScreen(new ClickGui());
            Modules.tick(mc);
        });

        // Anchor'u SEN koyunca yakalar, kendisi koymaz.
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient() && player.getStackInHand(hand).isOf(Items.RESPAWN_ANCHOR)) {
                BlockPos pos = world.getBlockState(hit.getBlockPos()).isReplaceable()
                        ? hit.getBlockPos() : hit.getBlockPos().offset(hit.getSide());
                Modules.anchorPlaced(pos);
            }
            return ActionResult.PASS;
        });

        HudElementRegistry.addLast(Identifier.of("vexora", "hud"), (ctx, tick) -> Modules.hud(ctx));
    }
}
