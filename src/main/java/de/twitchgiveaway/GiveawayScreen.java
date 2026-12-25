package de.twitchgiveaway;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public final class GiveawayScreen extends Screen {
    private TextFieldWidget wordField;
    private TextFieldWidget durationField;
    private TextFieldWidget channelField;

    public GiveawayScreen() { super(Text.literal("TwitchGiveaway")); }

    @Override
    protected void init() {
        int center = width / 2;
        int top = height / 2 - 92;

        wordField = new TextFieldWidget(textRenderer, center - 100, top + 24, 200, 20, Text.literal("Pflichtwort im Twitch-Chat"));
        wordField.setMaxLength(32);
        wordField.setText(GiveawayConfig.entryWord);
        addDrawableChild(wordField);

        durationField = new TextFieldWidget(textRenderer, center - 100, top + 67, 200, 20, Text.literal("Dauer"));
        durationField.setMaxLength(5);
        durationField.setText(Integer.toString(GiveawayConfig.durationSeconds));
        addDrawableChild(durationField);

        channelField = new TextFieldWidget(textRenderer, center - 100, top + 110, 200, 20, Text.literal("Twitch-Kanal"));
        channelField.setMaxLength(64);
        channelField.setText(GiveawayConfig.twitchChannel);
        addDrawableChild(channelField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Speichern"), button -> save())
                .dimensions(center - 100, top + 143, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Start"), button -> {
            save();
            GiveawayState.start();
            if (client != null) client.player.sendMessage(Text.literal("[Giveaway] Gewinnspiel gestartet."), false);
        }).dimensions(center + 4, top + 143, 96, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Beenden"), button -> GiveawayState.stop())
                .dimensions(center - 100, top + 168, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Gewinner ziehen"), button -> {
            String winner = GiveawayState.drawWinner();
            if (client != null) client.player.sendMessage(
                    Text.literal(winner.isBlank() ? "[Giveaway] Keine Teilnehmer." : "[Giveaway] Gewinner: " + winner), false);
        }).dimensions(center + 4, top + 168, 96, 20).build());
    }

    private void save() {
        GiveawayConfig.entryWord = wordField.getText().trim();
        if (GiveawayConfig.entryWord.isBlank()) GiveawayConfig.entryWord = "!join";
        try {
            GiveawayConfig.durationSeconds = Math.max(10, Math.min(3600, Integer.parseInt(durationField.getText())));
        } catch (NumberFormatException ignored) {
            GiveawayConfig.durationSeconds = 120;
        }
        GiveawayConfig.twitchChannel = channelField.getText().trim().replace("@", "");
        GiveawayConfig.save();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int center = width / 2;
        int top = height / 2 - 110;
        context.fill(center - 116, top, center + 116, top + 216, 0xF01A1428);
        context.fill(center - 116, top, center + 116, top + 3, 0xFF9B5CFF);
        context.drawCenteredTextWithShadow(textRenderer, "✦ TWITCH GIVEAWAY", center, top + 10, 0xFFE9D7FF);
        context.drawTextWithShadow(textRenderer, "Pflichtwort im Twitch-Chat", center - 100, top + 31, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "Beispiel: !join  |  Teilnehmer muessen dieses Wort senden", center - 100, top + 52, 0xFFB7AFC5);
        context.drawTextWithShadow(textRenderer, "Dauer in Sekunden (10–3600)", center - 100, top + 74, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "Twitch-Kanal", center - 100, top + 117, 0xFFFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
