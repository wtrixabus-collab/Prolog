package ru.valkris.prolog.core;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Удобный и безопасный способ работать с локациями из конфига.
 * Решает проблему "точно зависит от координат".
 */
public class ConfigLocation {

    private final JavaPlugin plugin;
    private final String configPath;
    private final boolean required;

    public ConfigLocation(JavaPlugin plugin, String configPath) {
        this(plugin, configPath, true);
    }

    public ConfigLocation(JavaPlugin plugin, String configPath, boolean required) {
        this.plugin = plugin;
        this.configPath = configPath;
        this.required = required;
    }

    public Location get() {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection(configPath);
        if (section == null) {
            if (required) {
                plugin.getLogger().warning("[ConfigLocation] Секция не найдена: " + configPath);
            }
            return null;
        }

        String worldName = section.getString("world", "world");
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            plugin.getLogger().warning("[ConfigLocation] Мир не найден: " + worldName + " для " + configPath);
            return null;
        }

        double x = section.getDouble("x");
        double y = section.getDouble("y");
        double z = section.getDouble("z");
        float yaw = (float) section.getDouble("yaw", 0);
        float pitch = (float) section.getDouble("pitch", 0);

        return new Location(world, x, y, z, yaw, pitch);
    }

    public Location getBlockCenter() {
        Location loc = get();
        if (loc == null) return null;
        return new Location(loc.getWorld(),
                loc.getBlockX() + 0.5,
                loc.getBlockY(),
                loc.getBlockZ() + 0.5,
                loc.getYaw(), loc.getPitch());
    }

    public void set(Location loc) {
        plugin.getConfig().set(configPath + ".world", loc.getWorld().getName());
        plugin.getConfig().set(configPath + ".x", loc.getX());
        plugin.getConfig().set(configPath + ".y", loc.getY());
        plugin.getConfig().set(configPath + ".z", loc.getZ());
        plugin.getConfig().set(configPath + ".yaw", loc.getYaw());
        plugin.getConfig().set(configPath + ".pitch", loc.getPitch());
        plugin.saveConfig();
    }

    public boolean isSet() {
        return plugin.getConfig().contains(configPath + ".x");
    }
}
