package com.hungergame.arena;

import com.hungergame.HungerGame;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ArenaManager {

    private final HungerGame plugin;
    private final Map<String, Arena> arenas = new HashMap<>();
    private final Map<UUID, String> editingPlayers = new HashMap<>();

    public ArenaManager(HungerGame plugin) {
        this.plugin = plugin;
    }

    public void loadArenas() {
        arenas.clear();
        File dir = new File(plugin.getDataFolder(), "arenas");
        if (!dir.exists()) {
            dir.mkdirs();
            return;
        }
        File[] files = dir.listFiles((d, n) -> n.endsWith(".yml"));
        if (files == null) {
            return;
        }
        for (File file : files) {
            String name = file.getName().replace(".yml", "");
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
            arenas.put(name, Arena.deserialize(name, yaml));
        }
    }

    public void saveArena(Arena arena) {
        File dir = new File(plugin.getDataFolder(), "arenas");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File file = new File(dir, arena.getName() + ".yml");
        YamlConfiguration yaml = new YamlConfiguration();
        Map<String, Object> serialized = arena.serialize();
        for (Map.Entry<String, Object> entry : serialized.entrySet()) {
            yaml.set(entry.getKey(), entry.getValue());
        }
        try {
            yaml.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save arena " + arena.getName() + ": " + e.getMessage());
        }
    }

    public Arena getArena(String name) {
        return arenas.get(name);
    }

    public Arena createArena(String name) {
        Arena arena = new Arena(name);
        arenas.put(name, arena);
        saveArena(arena);
        return arena;
    }

    public void deleteArena(String name) {
        arenas.remove(name);
    }

    public Collection<Arena> getArenas() {
        return arenas.values();
    }

    public void setEditing(Player p, String arenaName) {
        editingPlayers.put(p.getUniqueId(), arenaName);
    }

    public String getEditingArena(Player p) {
        return editingPlayers.get(p.getUniqueId());
    }

    public void removeEditing(Player p) {
        editingPlayers.remove(p.getUniqueId());
    }
}
