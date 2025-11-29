package me.jofi.globaltime;

import me.jofi.globaltime.storage.TimeStorage;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

public class TimeCommand implements CommandExecutor {

    private final TimeStorage storage;

    public TimeCommand(TimeStorage storage) {
        this.storage = storage;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        if (args.length == 0) {
            sender.sendMessage("§e/globaltime list");
            sender.sendMessage("§e/globaltime <player>");
            return true;
        }

        // /globaltime list
        if (args[0].equalsIgnoreCase("list")) {

            sender.sendMessage("§aTiempo de todos los jugadores:");

            for (Player p : Bukkit.getOnlinePlayers()) {
                long time = storage.getTotal(p.getUniqueId());
                sender.sendMessage("§e" + p.getName() + "§7: §b" + TimeFormatter.format(time));
            }
            return true;
        }

        // /globaltime <jugador>
        Player target = Bukkit.getPlayer(args[0]);

        if (target == null) {
            sender.sendMessage("§cJugador no encontrado.");
            return true;
        }

// Tiempo de un jugador específico
        long time = storage.getTotal(target.getUniqueId());
        sender.sendMessage("§aTiempo de " + target.getName() + ": §e" + TimeFormatter.format(time));

        return true;
    }
}