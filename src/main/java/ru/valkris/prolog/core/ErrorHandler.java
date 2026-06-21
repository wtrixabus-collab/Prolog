package ru.valkris.prolog.core;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Простая централизованная обработка ошибок.
 * Позволяет логировать и сообщать игроку без краша.
 */
public class ErrorHandler {

    private final JavaPlugin plugin;

    public ErrorHandler(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void handle(Player player, String context, Exception e) {
        plugin.getLogger().warning("[Error] " + context + " for " + (player != null ? player.getName() : "null"));
        plugin.getLogger().warning(e.getMessage());
        e.printStackTrace();

        if (player != null && player.isOnline()) {
            player.sendMessage("§cПроизошла ошибка в прологе. Сообщите администратору.");
        }
    }

    public void handle(String context, Exception e) {
        handle(null, context, e);
    }
}
