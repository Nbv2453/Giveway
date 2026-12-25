package de.twitchgiveaway;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public final class GiveawayState {
    private static final Map<String, String> ENTRANTS = new LinkedHashMap<>();
    private static long endAtMillis = 0;
    private static boolean running = false;
    private static String winner = "";

    private GiveawayState() {}

    public static synchronized void start() {
        ENTRANTS.clear();
        winner = "";
        endAtMillis = System.currentTimeMillis() + GiveawayConfig.durationSeconds * 1000L;
        running = true;
    }

    public static synchronized void stop() { running = false; }

    public static synchronized boolean addEntrant(String twitchUserId, String displayName) {
        if (!running || System.currentTimeMillis() >= endAtMillis) {
            running = false;
            return false;
        }
        if (twitchUserId == null || twitchUserId.isBlank()) return false;
        ENTRANTS.putIfAbsent(twitchUserId, displayName);
        return true;
    }

    public static synchronized String drawWinner() {
        running = false;
        if (ENTRANTS.isEmpty()) return winner = "";
        int index = ThreadLocalRandom.current().nextInt(ENTRANTS.size());
        return winner = ENTRANTS.values().stream().skip(index).findFirst().orElse("");
    }

    public static synchronized boolean isRunning() {
        if (running && System.currentTimeMillis() >= endAtMillis) running = false;
        return running;
    }

    public static synchronized int participantCount() { return ENTRANTS.size(); }
    public static synchronized long remainingSeconds() {
        return Math.max(0, (endAtMillis - System.currentTimeMillis()) / 1000L);
    }
    public static synchronized Map<String, String> entrantsSnapshot() { return Map.copyOf(ENTRANTS); }
    public static synchronized String winner() { return winner; }
}
