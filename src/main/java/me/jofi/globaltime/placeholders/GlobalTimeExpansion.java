package me.jofi.globaltime.placeholders;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.jofi.globaltime.TimeFormatter;
import me.jofi.globaltime.storage.TimeStorage;
import org.bukkit.OfflinePlayer;

public class GlobalTimeExpansion extends PlaceholderExpansion {

    private final TimeStorage storage;

    public GlobalTimeExpansion(TimeStorage storage) {
        this.storage = storage;
    }

    @Override
    public String getIdentifier() {
        return "globaltime";
    }

    @Override
    public String getAuthor() {
        return "Jofi";
    }

    @Override
    public String getVersion() {
        return "1.2";
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {

        // ----------------------------
        // 1️⃣ Placeholders resumidos
        // ----------------------------
        if (params.equalsIgnoreCase("me")) {
            return TimeFormatter.format(storage.getTotalTime(player.getUniqueId()));
        }

        if (params.startsWith("player_") &&
                !params.endsWith("_days") && !params.endsWith("_hours") &&
                !params.endsWith("_minutes") && !params.endsWith("_seconds")) {

            String name = params.substring(7);
            OfflinePlayer target = org.bukkit.Bukkit.getOfflinePlayer(name);
            return TimeFormatter.format(storage.getTotalTime(target.getUniqueId()));
        }

        long totalSeconds = storage.getTotalTime(player.getUniqueId()) / 1000;

        // ----------------------------
        // 2️⃣ Placeholders separados por unidad (jugador actual)
        // ----------------------------
        if (params.equalsIgnoreCase("me_days")) return String.valueOf(totalSeconds / 86400);
        if (params.equalsIgnoreCase("me_hours")) return String.valueOf((totalSeconds % 86400) / 3600);
        if (params.equalsIgnoreCase("me_minutes")) return String.valueOf((totalSeconds % 3600) / 60);
        if (params.equalsIgnoreCase("me_seconds")) return String.valueOf(totalSeconds % 60);

        // ----------------------------
        // 3️⃣ Placeholders separados por unidad (otro jugador)
        // ----------------------------
        if (params.startsWith("player_")) {
            String[] split = params.split("_"); // player_Robleez_days → ["player", "Robleez", "days"]
            if (split.length >= 3) {
                String name = split[1];
                String unit = split[2].toLowerCase();

                OfflinePlayer target = org.bukkit.Bukkit.getOfflinePlayer(name);
                long targetSeconds = storage.getTotalTime(target.getUniqueId()) / 1000;

                switch (unit) {
                    case "days": return String.valueOf(targetSeconds / 86400);
                    case "hours": return String.valueOf((targetSeconds % 86400) / 3600);
                    case "minutes": return String.valueOf((targetSeconds % 3600) / 60);
                    case "seconds": return String.valueOf(targetSeconds % 60);
                }
            }
        }

        return null;
    }
}
