package me.jofi.globaltime;

import me.jofi.globaltime.placeholders.GlobalTimeExpansion;
import me.jofi.globaltime.storage.TimeStorage;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class GlobalTime extends JavaPlugin {

    private static GlobalTime instance;
    private TimeStorage storage;

    @Override
    public void onEnable() {
        instance = this;

        // Archivo de tiempos
        storage = new TimeStorage();
        storage.load();

        // Crear carpeta /players si no existe
        File playersFolder = new File(getDataFolder(), "players");
        if (!playersFolder.exists()) {
            playersFolder.mkdirs();
        }

        // Eventos
        getServer().getPluginManager().registerEvents(new PlayerTimeListener(storage), this);

        // Comandos
        getCommand("globaltime").setExecutor(new TimeCommand(storage));

        // PlaceholderAPI expansion
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new GlobalTimeExpansion(storage).register();
            getLogger().info("PlaceholderAPI detectado. Placeholders activados!");
        }

        getLogger().info("GlobalTime Activado.");
    }

    @Override
    public void onDisable() {
        storage.save();
        getLogger().info("GlobalTime Desactivado.");
    }

    public static GlobalTime getInstance() {
        return instance;
    }
}