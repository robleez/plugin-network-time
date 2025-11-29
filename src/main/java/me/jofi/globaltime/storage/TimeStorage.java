package me.jofi.globaltime.storage;

import me.jofi.globaltime.GlobalTime;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * TimeStorage: maneja sesiones en memoria y persistencia por jugador en archivos YAML
 */
public class TimeStorage {

    // Tiempos acumulados (en milisegundos)
    private final Map<UUID, Long> totalTime = new HashMap<>();
    // Timestamp de inicio de sesión (ms)
    private final Map<UUID, Long> sessionStart = new HashMap<>();

    private final File playersFolder;
    private final FileConfiguration config; // para config.yml si lo necesitas

    public TimeStorage() {
        // carpeta raíz del plugin
        File dataFolder = GlobalTime.getInstance().getDataFolder();
        this.playersFolder = new File(dataFolder, "players");
        if (!playersFolder.exists()) playersFolder.mkdirs();

        // config principal (opcional)
        this.config = GlobalTime.getInstance().getConfig();
    }

    /**
     * Cargar datos de todos los archivos player/*.yml (si existen).
     */
    public void load() {
        if (!playersFolder.exists()) return;

        File[] files = playersFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;

        for (File f : files) {
            try {
                YamlConfiguration yc = YamlConfiguration.loadConfiguration(f);
                String name = f.getName().replace(".yml", "");
                try {
                    UUID uuid = UUID.fromString(name);
                    long seconds = yc.getLong("playtime.seconds", 0L);
                    totalTime.put(uuid, seconds * 1000L);
                } catch (IllegalArgumentException ignored) {}
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Guardar todos los jugadores cargados en memoria.
     */
    public void saveAll() {
        for (Map.Entry<UUID, Long> e : totalTime.entrySet()) {
            savePlayer(e.getKey(), e.getValue() / 1000L);
        }
    }

    /**
     * Inicia sesión en memoria (cuando entra el jugador).
     */
    public void startSession(UUID uuid) {
        sessionStart.put(uuid, System.currentTimeMillis());
    }

    /**
     * Termina sesión: añade tiempo jugado y guarda archivo.
     */
    public void endSession(UUID uuid) {
        if (!sessionStart.containsKey(uuid)) return;

        long started = sessionStart.remove(uuid);
        long sessionMs = System.currentTimeMillis() - started;

        long prev = totalTime.getOrDefault(uuid, 0L);
        long updated = prev + sessionMs;
        totalTime.put(uuid, updated);

        savePlayer(uuid, updated / 1000L);
    }

    /**
     * Obtiene tiempo total (incluye sesión activa).
     */
    public long getTotal(UUID uuid) {
        long base = totalTime.getOrDefault(uuid, 0L);
        if (sessionStart.containsKey(uuid)) {
            long session = System.currentTimeMillis() - sessionStart.get(uuid);
            return base + session;
        }
        return base;
    }

    /**
     * Guarda el tiempo de un jugador en su archivo.
     */
    public void savePlayer(UUID uuid, long seconds) {
        if (!playersFolder.exists()) playersFolder.mkdirs();
        File file = new File(playersFolder, uuid.toString() + ".yml");
        YamlConfiguration data = YamlConfiguration.loadConfiguration(file);

        data.set("playtime.seconds", seconds);
        data.set("playtime.formatted", formatTimeSeconds(seconds));

        try {
            data.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Formatea segundos a: "5 días, 02 horas, 35 minutos, 2 segundos"
     */
    public String formatTimeSeconds(long totalSeconds) {
        long seconds = totalSeconds % 60;
        long minutes = (totalSeconds / 60) % 60;
        long hours = (totalSeconds / 3600) % 24;
        long days = totalSeconds / 86400;

        return String.format("%d días, %02d horas, %02d minutos, %d segundos",
                days, hours, minutes, seconds);
    }

    /**
     * Formatea desde milisegundos.
     */
    public String formatTime(long ms) {
        long seconds = ms / 1000L;
        return formatTimeSeconds(seconds);
    }

    // ------------------------------------------------------------
    // ✔️ MÉTODOS QUE TE FALTABAN (YA INCRUSTADOS)
    // ------------------------------------------------------------

    /** Wrapper para comandos */
    public long getTotalTime(UUID uuid) {
        return getTotal(uuid);
    }

    /** Wrapper para onDisable() */
    public void save() {
        saveAll();
    }
}
