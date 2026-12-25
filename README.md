# TwitchGiveaway (Fabric 1.21.11)

Ein clientseitiges Fabric-Mod-Projekt mit einem violett/dunklen Giveaway-HUD und Einstellungsmenü.

## Enthalten
- HUD-Panel, das während des normalen Spiels eingeblendet bleibt.
- Position des Panels über `config/twitchgiveaway.json` konfigurierbar (`x`, `y`).
- Einstellungsmenü: Taste **O**.
- HUD ein-/ausblenden: **Rechte Shift-Taste**.
- Teilnahmewort und Laufzeit konfigurierbar.
- Giveaway-Zustand, Teilnehmer-Deduplizierung und zufällige Ziehung als Java-Kernlogik.

## Entwicklungsumgebung
- Java 21
- Minecraft 1.21.11
- Fabric Loader 0.18.1
- Fabric API 0.141.7+1.21.11
- Fabric Loom 1.14

## Bauen
Mit installiertem JDK 21:
```bash
./gradlew build
```
Das Mod-JAR liegt anschließend in `build/libs/`.

## Wichtiger Entwicklungsstand
Dies ist ein **Quellcode-Prototyp / Startgerüst**, noch keine fertige Twitch-Integration und kein verifiziert gebautes Release-JAR.

Für den echten Twitch-Chat müssen noch:
1. Eine Twitch-Anwendung registriert und ihre Client-ID in der Mod-Konfiguration hinterlegt werden.
2. OAuth mit PKCE und lokalem Redirect implementiert werden. Tokens dürfen nicht in den Quellcode oder ins Repository geschrieben werden.
3. EventSub WebSocket samt `channel.chat.message`-Subscription implementiert werden.
4. Eingehende Chat-Nachrichten gegen das konfigurierte Teilnahmewort geprüft und an `GiveawayState.addEntrant(...)` übergeben werden.
5. Die Teilnehmerliste im Overlay bzw. einem separaten Live-Menü gerendert werden.

Die offizielle Twitch-Dokumentation verlangt passende Chat-Berechtigungen und eine EventSub-Subscription. Siehe:
- https://dev.twitch.tv/docs/chat/authenticating/
- https://dev.twitch.tv/docs/eventsub/reference/chat
- https://dev.twitch.tv/docs/eventsub/handling-websocket-events/

## Hinweis zum Overlay
Das Panel ist ein frei positionierbares HUD-Element (Bildschirmkoordinaten), kein physisches 3D-Objekt in der Minecraft-Welt. Dadurch bleibt die Spielfigur steuerbar, während das Panel sichtbar ist.

## Automatischer JAR-Build auf GitHub
Das Repository enthaelt einen GitHub-Actions-Workflow unter `.github/workflows/build.yml`.
Sobald diese Dateien auf den Branch `main` hochgeladen/gepusht werden, baut GitHub die Mod mit Java 21 und Gradle 9.2.1. Das Ergebnis findest du danach im Repository unter **Actions** → erfolgreicher Build-Lauf → **Artifacts** → `twitchgiveaway-fabric-1.21.11`.
