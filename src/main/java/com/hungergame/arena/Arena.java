package com.hungergame.arena;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Arena {

    private String name;
    private Location arenaMin;
    private Location arenaMax;
    private Location lobbyMin;
    private Location lobbyMax;
    private Location lobbySpawn;
    private List<Location> spawnPoints;
    private ItemStack[] startItems;
    private List<String> regionSnapshot;

    public Arena(String name) {
        this.name = name;
        this.spawnPoints = new ArrayList<>();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Location getArenaMin() { return arenaMin; }
    public void setArenaMin(Location arenaMin) { this.arenaMin = arenaMin; }
    public Location getArenaMax() { return arenaMax; }
    public void setArenaMax(Location arenaMax) { this.arenaMax = arenaMax; }
    public Location getLobbyMin() { return lobbyMin; }
    public void setLobbyMin(Location lobbyMin) { this.lobbyMin = lobbyMin; }
    public Location getLobbyMax() { return lobbyMax; }
    public void setLobbyMax(Location lobbyMax) { this.lobbyMax = lobbyMax; }
    public Location getLobbySpawn() { return lobbySpawn; }
    public void setLobbySpawn(Location lobbySpawn) { this.lobbySpawn = lobbySpawn; }
    public List<Location> getSpawnPoints() { return spawnPoints; }
    public void setSpawnPoints(List<Location> spawnPoints) { this.spawnPoints = spawnPoints; }
    public ItemStack[] getStartItems() { return startItems; }
    public void setStartItems(ItemStack[] startItems) { this.startItems = startItems; }

    public boolean isReady() {
        return arenaMin != null && arenaMax != null
            && lobbyMin != null && lobbyMax != null
            && lobbySpawn != null && spawnPoints.size() >= 2;
    }

    public Location getRegionCenter() {
        if (arenaMin == null || arenaMax == null) return null;
        World w = arenaMin.getWorld();
        return new Location(w,
            (arenaMin.getX() + arenaMax.getX()) / 2,
            (arenaMin.getY() + arenaMax.getY()) / 2,
            (arenaMin.getZ() + arenaMax.getZ()) / 2);
    }

    public double getRegionWidth() {
        if (arenaMin == null || arenaMax == null) return 0;
        return Math.abs(arenaMax.getX() - arenaMin.getX());
    }

    public double getRegionLength() {
        if (arenaMin == null || arenaMax == null) return 0;
        return Math.abs(arenaMax.getZ() - arenaMin.getZ());
    }

    public void saveRegion() {
        if (arenaMin == null || arenaMax == null) return;
        World w = arenaMin.getWorld();
        int minX = Math.min(arenaMin.getBlockX(), arenaMax.getBlockX());
        int minY = Math.min(arenaMin.getBlockY(), arenaMax.getBlockY());
        int minZ = Math.min(arenaMin.getBlockZ(), arenaMax.getBlockZ());
        int maxX = Math.max(arenaMin.getBlockX(), arenaMax.getBlockX());
        int maxY = Math.max(arenaMin.getBlockY(), arenaMax.getBlockY());
        int maxZ = Math.max(arenaMin.getBlockZ(), arenaMax.getBlockZ());
        regionSnapshot = new ArrayList<>();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    Block block = w.getBlockAt(x, y, z);
                    regionSnapshot.add(x + "," + y + "," + z + "|" + block.getBlockData().getAsString());
                }
            }
        }
    }

    public void resetRegion() {
        if (regionSnapshot == null || arenaMin == null) return;
        World w = arenaMin.getWorld();
        for (String entry : regionSnapshot) {
            String[] parts = entry.split("\\|");
            String[] coords = parts[0].split(",");
            int x = Integer.parseInt(coords[0]);
            int y = Integer.parseInt(coords[1]);
            int z = Integer.parseInt(coords[2]);
            BlockData data = Bukkit.createBlockData(parts[1]);
            w.getBlockAt(x, y, z).setBlockData(data);
        }
        regionSnapshot = null;
    }

    public Map<String, Object> serialize() {
        Map<String, Object> map = new LinkedHashMap<>();
        if (arenaMin != null) map.put("arenamin", serializeLocation(arenaMin));
        if (arenaMax != null) map.put("arenamax", serializeLocation(arenaMax));
        if (lobbyMin != null) map.put("lobbymin", serializeLocation(lobbyMin));
        if (lobbyMax != null) map.put("lobbymax", serializeLocation(lobbyMax));
        if (lobbySpawn != null) map.put("lobbyspawn", serializeLocation(lobbySpawn));
        List<Map<String, Object>> spawnList = new ArrayList<>();
        for (Location loc : spawnPoints) spawnList.add(serializeLocation(loc));
        map.put("spawnpoints", spawnList);
        if (startItems != null) {
            List<Map<String, Object>> itemList = new ArrayList<>();
            for (ItemStack item : startItems) {
                if (item != null) itemList.add(item.serialize());
            }
            map.put("startitems", itemList);
        }
        return map;
    }

    @SuppressWarnings("unchecked")
    public static Arena deserialize(String name, ConfigurationSection section) {
        Arena arena = new Arena(name);
        if (section.contains("arenamin")) arena.arenaMin = deserializeLocation(section.getConfigurationSection("arenamin"));
        if (section.contains("arenamax")) arena.arenaMax = deserializeLocation(section.getConfigurationSection("arenamax"));
        if (section.contains("lobbymin")) arena.lobbyMin = deserializeLocation(section.getConfigurationSection("lobbymin"));
        if (section.contains("lobbymax")) arena.lobbyMax = deserializeLocation(section.getConfigurationSection("lobbymax"));
        if (section.contains("lobbyspawn")) arena.lobbySpawn = deserializeLocation(section.getConfigurationSection("lobbyspawn"));
        if (section.contains("spawnpoints")) {
            List<Map<?, ?>> spawnList = section.getMapList("spawnpoints");
            for (Map<?, ?> locMap : spawnList) {
                arena.spawnPoints.add(deserializeLocationFromMap((Map<String, Object>) locMap));
            }
        }
        if (section.contains("startitems")) {
            List<Map<?, ?>> itemList = section.getMapList("startitems");
            arena.startItems = new ItemStack[itemList.size()];
            for (int i = 0; i < itemList.size(); i++) {
                arena.startItems[i] = ItemStack.deserialize((Map<String, Object>) itemList.get(i));
            }
        }
        return arena;
    }

    private static Map<String, Object> serializeLocation(Location loc) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("world", loc.getWorld().getName());
        map.put("x", loc.getX());
        map.put("y", loc.getY());
        map.put("z", loc.getZ());
        return map;
    }

    private static Location deserializeLocation(ConfigurationSection section) {
        if (section == null) return null;
        World world = Bukkit.getWorld(section.getString("world"));
        double x = section.getDouble("x");
        double y = section.getDouble("y");
        double z = section.getDouble("z");
        return new Location(world, x, y, z);
    }

    private static Location deserializeLocationFromMap(Map<String, Object> map) {
        World world = Bukkit.getWorld((String) map.get("world"));
        double x = ((Number) map.get("x")).doubleValue();
        double y = ((Number) map.get("y")).doubleValue();
        double z = ((Number) map.get("z")).doubleValue();
        return new Location(world, x, y, z);
    }
}
