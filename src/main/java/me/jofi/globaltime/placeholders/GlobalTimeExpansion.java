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
        return "1.0";
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {

        if (params.equalsIgnoreCase("me")) {
            return TimeFormatter.format(storage.getTotalTime(player.getUniqueId()));
        }

        if (params.startsWith("player_")) {
            String name = params.substring(7);
            OfflinePlayer target = org.bukkit.Bukkit.getOfflinePlayer(name);

            return TimeFormatter.format(storage.getTotalTime(target.getUniqueId()));
        }

        return null;
    }
}