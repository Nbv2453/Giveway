package de.twitchgiveaway;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class GiveawayConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("twitchgiveaway.json");

    public static boolean overlayVisible = true;
    public static int x = 12;
    public static int y = 28;
    public static int durationSeconds = 120;
    public static String entryWord = "!join";
    public static String twitchChannel = "";

    private GiveawayConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader reader = Files.newBufferedReader(FILE)) {
            Data data = GSON.fromJson(reader, Data.class);
            if (data == null) return;
            overlayVisible = data.overlayVisible;
            x = Math.max(0, data.x);
            y = Math.max(0, data.y);
            durationSeconds = Math.max(10, Math.min(3600, data.durationSeconds));
            entryWord = data.entryWord == null || data.entryWord.isBlank() ? "!join" : data.entryWord;
            twitchChannel = data.twitchChannel == null ? "" : data.twitchChannel;
        } catch (Exception exception) {
            System.err.println("[TwitchGiveaway] Config konnte nicht geladen werden: " + exception.getMessage());
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Data data = new Data();
            data.overlayVisible = overlayVisible;
            data.x = x;
            data.y = y;
            data.durationSeconds = durationSeconds;
            data.entryWord = entryWord;
            data.twitchChannel = twitchChannel;
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(data, writer);
            }
        } catch (Exception exception) {
            System.err.println("[TwitchGiveaway] Config konnte nicht gespeichert werden: " + exception.getMessage());
        }
    }

    private static final class Data {
        boolean overlayVisible = true;
        int x = 12, y = 28, durationSeconds = 120;
        String entryWord = "!join", twitchChannel = "";
    }
}
