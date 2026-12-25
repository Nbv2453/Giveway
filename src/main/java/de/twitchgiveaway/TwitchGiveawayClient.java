package de.twitchgiveaway;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class TwitchGiveawayClient implements ClientModInitializer {
    private static KeyBinding toggleOverlay;
    private static KeyBinding openSettings;

    @Override
    public void onInitializeClient() {
        GiveawayConfig.load();

        toggleOverlay = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.twitchgiveaway.toggle_overlay",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC
        ));
        openSettings = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.twitchgiveaway.open_settings",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                KeyBinding.Category.MISC
        ));

        HudElementRegistry.addLast(Identifier.of("twitchgiveaway", "floating_panel"),
                TwitchGiveawayClient::renderOverlay);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleOverlay.wasPressed()) {
                GiveawayConfig.overlayVisible = !GiveawayConfig.overlayVisible;
                GiveawayConfig.save();
            }
            while (openSettings.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new GiveawayScreen());
                }
            }
        });
    }

    private static void renderOverlay(DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
        if (!GiveawayConfig.overlayVisible) return;

        int x = GiveawayConfig.x;
        int y = GiveawayConfig.y;
        int width = 174;
        int height = GiveawayState.isRunning() ? 94 : 66;

        context.fill(x, y, x + width, y + height, 0xE91A1428);
        context.fill(x, y, x + width, y + 2, 0xFF9B5CFF);
        context.drawTextWithShadow(net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                Text.literal("✦ TWITCH GIVEAWAY"), x + 8, y + 8, 0xFFE9D7FF);

        String status = GiveawayState.isRunning() ? "● LIVE" : "○ Bereit";
        context.drawTextWithShadow(net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                Text.literal(status), x + 8, y + 24,
                GiveawayState.isRunning() ? 0xFF72F0B0 : 0xFFB7AFC5);

        context.drawTextWithShadow(net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                Text.literal("Wort: " + GiveawayConfig.entryWord), x + 8, y + 39, 0xFFFFFFFF);

        if (GiveawayState.isRunning()) {
            context.drawTextWithShadow(net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                    Text.literal("Teilnehmer: " + GiveawayState.participantCount()), x + 8, y + 54, 0xFFFFFFFF);
            context.drawTextWithShadow(net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                    Text.literal("Restzeit: " + GiveawayState.remainingSeconds() + "s"), x + 8, y + 69, 0xFFD8C5FF);
        } else {
            context.drawTextWithShadow(net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                    Text.literal("O = Einstellungen"), x + 8, y + 49, 0xFFB7AFC5);
        }
    }
}
