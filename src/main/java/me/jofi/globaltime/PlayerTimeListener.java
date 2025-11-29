package me.jofi.globaltime;

import me.jofi.globaltime.storage.TimeStorage;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerTimeListener implements Listener {

    private final TimeStorage storage;

    public PlayerTimeListener(TimeStorage storage) {
        this.storage = storage;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        storage.startSession(p.getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        storage.endSession(p.getUniqueId());
        // No necesitas llamar a savePlayer manualmente porque endSession YA guarda.
    }
}